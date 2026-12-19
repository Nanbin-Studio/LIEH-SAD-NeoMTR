package mtr.util;

#if MC_VERSION >= "260200"
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Replacement for the {@code net.minecraft.client.renderer.MultiBufferSource} that Minecraft 26.2
 * dropped in favour of the submit-node architecture.
 * <p>
 * Minecraft 26.2 removed immediate mode geometry submission entirely: geometry now has to be handed
 * to a {@link SubmitNodeCollector} together with the pose it lives in, and the renderer decides when
 * (and on which backend, OpenGL or Vulkan) to actually draw it. Every mod that used to grab a
 * {@link VertexConsumer} from a buffer source - this one included, in a good 60 files - would have to
 * be rewritten around callbacks for that.
 * <p>
 * This class keeps the old immediate-mode shape of the API while producing the new submit nodes:
 * {@link #getBuffer(RenderType)} hands out a {@link VertexConsumer} that records vertices, and
 * {@link #endBatch()} / {@link #flush()} replays each recorded batch into the collector as one
 * {@code submitCustomGeometry} node. The recorded vertices are written back out unchanged, so the
 * result is identical to what the caller would have produced by hand.
 */
public class MultiBufferSource {

	/** Used when nothing has been pushed: drawing is dropped instead of piling up in memory. */
	private static final MultiBufferSource DISCARDING = new MultiBufferSource(null, true);

	private static final ThreadLocal<MultiBufferSource> CURRENT = new ThreadLocal<>();

	private final SubmitNodeCollector collector;
	private final boolean discarding;
	private final Map<RenderType, Geometry> pending = new LinkedHashMap<>();
	private MultiBufferSource previous;

	public MultiBufferSource(SubmitNodeCollector collector) {
		this(collector, false);
	}

	private MultiBufferSource(SubmitNodeCollector collector, boolean discarding) {
		this.collector = collector;
		this.discarding = discarding;
	}

	public static MultiBufferSource of(SubmitNodeCollector collector) {
		return new MultiBufferSource(collector);
	}

	/**
	 * Makes {@code collector} the submission target for the rest of the frame and returns the single
	 * buffer source shared by everything drawn during it, so one {@link #flush()} submits the lot.
	 * The previous entry is restored by {@link #pop()}.
	 */
	public static MultiBufferSource push(SubmitNodeCollector collector) {
		final MultiBufferSource buffers = new MultiBufferSource(collector);
		buffers.previous = CURRENT.get();
		CURRENT.set(buffers);
		return buffers;
	}

	public static void pop() {
		final MultiBufferSource buffers = CURRENT.get();
		if (buffers == null) {
			return;
		}
		if (buffers.previous == null) {
			CURRENT.remove();
		} else {
			CURRENT.set(buffers.previous);
		}
	}

	public static MultiBufferSource current() {
		final MultiBufferSource buffers = CURRENT.get();
		return buffers == null ? DISCARDING : buffers;
	}

	public static MultiBufferSource.BufferSource currentBufferSource() {
		return current().bufferSource();
	}

	public BufferSource bufferSource() {
		return new BufferSource(this);
	}

	public VertexConsumer getBuffer(RenderType renderType) {
		if (discarding) {
			return DiscardingVertexConsumer.INSTANCE;
		}
		return pending.computeIfAbsent(renderType, Geometry::new).consumer;
	}

	public boolean isEmpty() {
		return pending.isEmpty();
	}

	/**
	 * Submits everything recorded so far, mirroring {@code MultiBufferSource.BufferSource#endBatch()}.
	 */
	public void endBatch() {
		flush();
	}

	public void flush() {
		if (discarding || pending.isEmpty()) {
			pending.clear();
			return;
		}

		final List<Geometry> geometries = new ArrayList<>(pending.values());
		pending.clear();

		if (collector == null) {
			return;
		}
		for (final Geometry geometry : geometries) {
			geometry.submit(collector);
		}
	}

	public static class BufferSource extends MultiBufferSource {

		private final MultiBufferSource parent;

		public BufferSource(MultiBufferSource parent) {
			super(parent.collector);
			this.parent = parent;
		}

		@Override
		public VertexConsumer getBuffer(RenderType renderType) {
			return parent.getBuffer(renderType);
		}

		@Override
		public BufferSource bufferSource() {
			return this;
		}

		@Override
		public boolean isEmpty() {
			return parent.isEmpty();
		}

		@Override
		public void endBatch() {
			parent.flush();
		}

		@Override
		public void flush() {
			parent.flush();
		}
	}

	/**
	 * The vertex data recorded for one render type. Vertices are stored in the same order they were
	 * handed to the {@link VertexConsumer}, so replaying them reproduces the original draw call.
	 */
	static final class Geometry {
		private static final int STRIDE = 19;
		private static final int OFF_POSITION = 0;
		private static final int OFF_COLOR = 3;
		private static final int OFF_UV = 7;
		private static final int OFF_UV1 = 9;
		private static final int OFF_UV2 = 11;
		private static final int OFF_UV3 = 13;
		private static final int OFF_NORMAL = 15;
		private static final int OFF_LINE_WIDTH = 18;

		final RenderType renderType;
		final VertexConsumer consumer = new Recorder(this);

		private float[] data = new float[STRIDE * 256];
		private int vertexCount;

		Geometry(RenderType renderType) {
			this.renderType = renderType;
		}

		void submit(SubmitNodeCollector collector) {
			final Geometry self = this;
			collector.submitCustomGeometry(new PoseStack(), renderType, (pose, vertexConsumer) -> self.replay(vertexConsumer));
		}

		private int currentVertex() {
			// Setters can be called before the first vertex is started; those writes land in the first
			// slot, which startVertex() clears again before it is used.
			return vertexCount == 0 ? 0 : (vertexCount - 1) * STRIDE;
		}

		private int startVertex() {
			if ((vertexCount + 1) * STRIDE > data.length) {
				final float[] grown = new float[data.length * 2];
				System.arraycopy(data, 0, grown, 0, data.length);
				data = grown;
			}
			final int offset = vertexCount * STRIDE;
			for (int i = 0; i < STRIDE; i++) {
				data[offset + i] = 0.0f;
			}
			vertexCount++;
			return offset;
		}

		private void replay(VertexConsumer vertexConsumer) {
			for (int index = 0; index < vertexCount; index++) {
				final int offset = index * STRIDE;
				vertexConsumer.addVertex(data[offset + OFF_POSITION], data[offset + OFF_POSITION + 1], data[offset + OFF_POSITION + 2]);
				vertexConsumer.setColor(
						(int) data[offset + OFF_COLOR],
						(int) data[offset + OFF_COLOR + 1],
						(int) data[offset + OFF_COLOR + 2],
						(int) data[offset + OFF_COLOR + 3]);
				vertexConsumer.setUv(data[offset + OFF_UV], data[offset + OFF_UV + 1]);
				vertexConsumer.setUv1((int) data[offset + OFF_UV1], (int) data[offset + OFF_UV1 + 1]);
				vertexConsumer.setUv2((int) data[offset + OFF_UV2], (int) data[offset + OFF_UV2 + 1]);
				vertexConsumer.setUv3(data[offset + OFF_UV3], data[offset + OFF_UV3 + 1]);
				vertexConsumer.setNormal(data[offset + OFF_NORMAL], data[offset + OFF_NORMAL + 1], data[offset + OFF_NORMAL + 2]);
				vertexConsumer.setLineWidth(data[offset + OFF_LINE_WIDTH]);
			}
		}

		private static final class Recorder implements VertexConsumer {

			private final Geometry geometry;

			Recorder(Geometry geometry) {
				this.geometry = geometry;
			}

			@Override
			public VertexConsumer addVertex(float x, float y, float z) {
				final int offset = geometry.startVertex();
				geometry.data[offset + OFF_POSITION] = x;
				geometry.data[offset + OFF_POSITION + 1] = y;
				geometry.data[offset + OFF_POSITION + 2] = z;
				return this;
			}

			@Override
			public VertexConsumer setColor(int red, int green, int blue, int alpha) {
				final int offset = geometry.currentVertex();
				geometry.data[offset + OFF_COLOR] = red;
				geometry.data[offset + OFF_COLOR + 1] = green;
				geometry.data[offset + OFF_COLOR + 2] = blue;
				geometry.data[offset + OFF_COLOR + 3] = alpha;
				return this;
			}

			@Override
			public VertexConsumer setColor(int packedColor) {
				return setColor(packedColor >> 16 & 0xFF, packedColor >> 8 & 0xFF, packedColor & 0xFF, packedColor >>> 24);
			}

			@Override
			public VertexConsumer setUv(float u, float v) {
				final int offset = geometry.currentVertex();
				geometry.data[offset + OFF_UV] = u;
				geometry.data[offset + OFF_UV + 1] = v;
				return this;
			}

			@Override
			public VertexConsumer setUv1(int u, int v) {
				final int offset = geometry.currentVertex();
				geometry.data[offset + OFF_UV1] = u;
				geometry.data[offset + OFF_UV1 + 1] = v;
				return this;
			}

			@Override
			public VertexConsumer setUv2(int u, int v) {
				final int offset = geometry.currentVertex();
				geometry.data[offset + OFF_UV2] = u;
				geometry.data[offset + OFF_UV2 + 1] = v;
				return this;
			}

			@Override
			public VertexConsumer setUv3(float u, float v) {
				final int offset = geometry.currentVertex();
				geometry.data[offset + OFF_UV3] = u;
				geometry.data[offset + OFF_UV3 + 1] = v;
				return this;
			}

			@Override
			public VertexConsumer setNormal(float x, float y, float z) {
				final int offset = geometry.currentVertex();
				geometry.data[offset + OFF_NORMAL] = x;
				geometry.data[offset + OFF_NORMAL + 1] = y;
				geometry.data[offset + OFF_NORMAL + 2] = z;
				return this;
			}

			@Override
			public VertexConsumer setLineWidth(float width) {
				geometry.data[geometry.currentVertex() + OFF_LINE_WIDTH] = width;
				return this;
			}
		}
	}

	/**
	 * Swallows vertex data when there is no collector to submit to, so the drawing helpers keep working
	 * without either failing or recording into a buffer that never gets flushed.
	 */
	static final class DiscardingVertexConsumer implements VertexConsumer {

		static final DiscardingVertexConsumer INSTANCE = new DiscardingVertexConsumer();

		@Override
		public VertexConsumer addVertex(float x, float y, float z) {
			return this;
		}

		@Override
		public VertexConsumer setColor(int red, int green, int blue, int alpha) {
			return this;
		}

		@Override
		public VertexConsumer setColor(int packedColor) {
			return this;
		}

		@Override
		public VertexConsumer setUv(float u, float v) {
			return this;
		}

		@Override
		public VertexConsumer setUv1(int u, int v) {
			return this;
		}

		@Override
		public VertexConsumer setUv2(int u, int v) {
			return this;
		}

		@Override
		public VertexConsumer setUv3(float u, float v) {
			return this;
		}

		@Override
		public VertexConsumer setNormal(float x, float y, float z) {
			return this;
		}

		@Override
		public VertexConsumer setLineWidth(float width) {
			return this;
		}
	}
}
#endif
