package cn.zbx1425.sowcer.util;

#if MC_VERSION >= "260200"
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.GpuQueryPool;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.pipeline.IndexType;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import org.lwjgl.PointerBuffer;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.function.Supplier;

/**
 * Keeps track of the render pass renderpearl currently has open.
 * <p>
 * MC 26.2+ refuses to open a render pass while another one is still open
 * ("Close the existing render pass before creating a new one!"), and the level renderer holds its
 * main pass open for the whole frame. The mod's batched model drawing therefore cannot open a pass of
 * its own any more: it has to reuse the pass that is already open, which is what this tracker hands
 * out.
 * <p>
 * The passes handed out here are wrappers whose {@link RenderPass#close()} does nothing, so that the
 * mod's {@code try (RenderPass ...)} blocks never close a pass owned by the engine.
 */
public class RenderPassTracker {

	private static final ThreadLocal<Deque<Entry>> ACTIVE = new ThreadLocal<>();

	public static void onPassOpened(RenderPass pass) {
		Deque<Entry> stack = ACTIVE.get();
		if (stack == null) {
			stack = new ArrayDeque<>();
			ACTIVE.set(stack);
		}
		stack.push(new Entry(pass, new SharedRenderPass(pass)));
	}

	public static void onPassClosed(RenderPass pass) {
		final Deque<Entry> stack = ACTIVE.get();
		if (stack == null) {
			return;
		}
		if (!stack.isEmpty() && stack.peek().original == pass) {
			stack.pop();
		} else {
			// Closing order was not nested (or the pass was never tracked); drop it wherever it is so
			// that a stale entry cannot leak into the next frame.
			stack.removeIf(entry -> entry.original == pass);
		}
		if (stack.isEmpty()) {
			ACTIVE.remove();
		}
	}

	/**
	 * @return the pass that is currently open, or {@code null} when the engine is outside a pass.
	 */
	public static RenderPass current() {
		final Deque<Entry> stack = ACTIVE.get();
		return stack == null || stack.isEmpty() ? null : stack.peek().shared;
	}

	private record Entry(RenderPass original, RenderPass shared) {
	}

	private static final class SharedRenderPass implements RenderPass {

		private final RenderPass delegate;

		SharedRenderPass(RenderPass delegate) {
			this.delegate = delegate;
		}

		@Override
		public void pushDebugGroup(Supplier<String> name) {
			delegate.pushDebugGroup(name);
		}

		@Override
		public void popDebugGroup() {
			delegate.popDebugGroup();
		}

		@Override
		public void writeTimestamp(GpuQueryPool pool, int index) {
			delegate.writeTimestamp(pool, index);
		}

		@Override
		public void setPipeline(CompiledRenderPipeline pipeline) {
			delegate.setPipeline(pipeline);
		}

		@Override
		public void setUniform(String name, GpuTextureView texture, GpuSampler sampler) {
			delegate.setUniform(name, texture, sampler);
		}

		@Override
		public void setUniform(String name, GpuBuffer buffer) {
			delegate.setUniform(name, buffer);
		}

		@Override
		public void setUniform(String name, GpuBufferSlice slice) {
			delegate.setUniform(name, slice);
		}

		@Override
		public void pushConstants(ByteBuffer data) {
			delegate.pushConstants(data);
		}

		@Override
		public void enableScissor(int x, int y, int width, int height) {
			delegate.enableScissor(x, y, width, height);
		}

		@Override
		public void disableScissor() {
			delegate.disableScissor();
		}

		@Override
		public void setVertexBuffer(int index, GpuBufferSlice buffer) {
			delegate.setVertexBuffer(index, buffer);
		}

		@Override
		public void setIndexBuffer(GpuBuffer buffer, IndexType indexType) {
			delegate.setIndexBuffer(buffer, indexType);
		}

		@Override
		public void drawIndexed(int indexCount, int instanceCount, int firstIndex, int baseVertex, int firstInstance) {
			delegate.drawIndexed(indexCount, instanceCount, firstIndex, baseVertex, firstInstance);
		}

		@Override
		public void multiDrawIndexed(IntBuffer firstIndices, int indexCount, int baseVertex, int instanceCount) {
			delegate.multiDrawIndexed(firstIndices, indexCount, baseVertex, instanceCount);
		}

		@Override
		public void multiDrawIndexed(PointerBuffer firstIndices, IntBuffer indexCounts, IntBuffer baseVertices, int instanceCount) {
			delegate.multiDrawIndexed(firstIndices, indexCounts, baseVertices, instanceCount);
		}

		@Override
		public void drawIndexedIndirect(GpuBufferSlice buffer, int drawCount) {
			delegate.drawIndexedIndirect(buffer, drawCount);
		}

		@Override
		public <T> void drawMultipleIndexed(Collection<RenderPass.Draw<T>> draws, GpuBuffer defaultIndexBuffer, IndexType defaultIndexType, Collection<String> defaultUniforms, T uniformUploader) {
			delegate.drawMultipleIndexed(draws, defaultIndexBuffer, defaultIndexType, defaultUniforms, uniformUploader);
		}

		@Override
		public void draw(int vertexCount, int instanceCount, int firstVertex, int firstInstance) {
			delegate.draw(vertexCount, instanceCount, firstVertex, firstInstance);
		}

		@Override
		public void multiDraw(IntBuffer firstVertices, int vertexCount, int instanceCount, int firstInstance) {
			delegate.multiDraw(firstVertices, vertexCount, instanceCount, firstInstance);
		}

		@Override
		public void multiDraw(IntBuffer firstVertices, IntBuffer vertexCounts, int instanceCount) {
			delegate.multiDraw(firstVertices, vertexCounts, instanceCount);
		}

		@Override
		public void drawIndirect(GpuBufferSlice buffer, int drawCount) {
			delegate.drawIndirect(buffer, drawCount);
		}

		@Override
		public void close() {
			// Owned by the engine, not by whoever borrowed it.
		}
	}
}
#endif
