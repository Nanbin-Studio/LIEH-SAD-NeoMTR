package cn.zbx1425.mtrsteamloco.render.rail;

import cn.zbx1425.mtrsteamloco.data.RailModelProperties;
import cn.zbx1425.mtrsteamloco.data.RailModelRegistry;
import cn.zbx1425.sowcer.batch.BatchType;
import cn.zbx1425.sowcer.math.Matrix4f;
import cn.zbx1425.sowcer.model.Model;
import cn.zbx1425.sowcer.model.VertArrays;
import cn.zbx1425.sowcerext.model.RawMesh;
import cn.zbx1425.sowcerext.model.RawModel;
import cn.zbx1425.sowcerext.model.Vertex;
import net.minecraft.util.LightCoordsUtil;

/**
 * Builds the rail sample shown in the rail style selection screen: a few pieces of the style's model
 * laid out with the very same rules as real rails, centred on the origin so that it can be drawn
 * from any angle.
 */
public class RailStylePreviewModel {

    /** Target length of the sample in blocks; the piece count follows from the style's interval. */
    private static final float PREVIEW_LENGTH = 2.5f;
    /** Samples are drawn full-bright, like interior faces, so that they stay legible anywhere. */
    public static final int PREVIEW_LIGHT = LightCoordsUtil.pack(15, 15);

    /** A built sample: the model plus its largest dimension, for fitting it into a preview box. */
    public static final class Sample {

        private final String styleKey;
        private final RawModel rawModel;
        private final float extent;

        private Model uploadedModel;
        private VertArrays vertArrays;

        private Sample(String styleKey, RawModel rawModel, float extent) {
            this.styleKey = styleKey;
            this.rawModel = rawModel;
            this.extent = extent;
        }

        public String styleKey() {
            return styleKey;
        }

        /** Units of model length that should be visible, used to scale the sample to its box. */
        public float fitScale(int boxPixels) {
            return 0.8f * boxPixels / Math.max(extent, 0.01f);
        }

        /** Uploads the sample on first use; returns false when there is nothing to draw. */
        public boolean ensureUploaded() {
            if (vertArrays == null) {
                uploadedModel = rawModel.upload(BatchType.REGULAR);
                vertArrays = VertArrays.createAll(uploadedModel, BatchType.REGULAR, null);
            }
            return !vertArrays.meshList.isEmpty();
        }

        public VertArrays vertArrays() {
            return vertArrays;
        }

        /**
         * @return whether the sample has any geometry to draw (independent of whether it has been
         * uploaded as GPU buffers)
         */
        public boolean hasGeometry() {
            return rawModel != null && !rawModel.meshList.isEmpty();
        }

        /**
         * The un-uploaded model, used when the geometry is submitted through the renderer's submit
         * node collector (MC 26.3 GUI) instead of being drawn through the batched path.
         */
        public RawModel rawModel() {
            return rawModel;
        }

        void close() {
            if (vertArrays != null) {
                vertArrays.close();
                vertArrays = null;
            }
            if (uploadedModel != null) {
                uploadedModel.close();
                uploadedModel = null;
            }
        }
    }

    private static volatile Sample cached = null;

    private RailStylePreviewModel() {
    }

    /** The sample for the given style, built and reused as needed, or null when it has no model. */
    public static Sample getSample(String styleKey) {
        if (styleKey == null || styleKey.isEmpty()) return null;

        final Sample current = cached;
        if (current != null && styleKey.equals(current.styleKey())) return current;

        final Sample built = build(styleKey);
        cached = built;
        return built;
    }

    /** Drops the built sample so that it gets rebuilt, for instance after a resource reload. */
    public static void reset() {
        final Sample current = cached;
        cached = null;
        if (current != null) current.close();
    }

    private static Sample build(String styleKey) {
        final RailModelProperties props = RailModelRegistry.getProperty(styleKey);
        if (props.getModelCount() == 0) return null;

        final float spacing = props.repeatInterval > 0.01f ? props.repeatInterval : 0.5f;
        final int pieceCount = Math.max(2, Math.min(8, Math.round(PREVIEW_LENGTH / spacing)));
        final float centerOffset = (pieceCount - 1) / 2f;

        final RawModel sample = new RawModel();
        for (int i = 0; i < pieceCount; i++) {
            final float x = (i - centerOffset) * spacing;
            final Matrix4f pieceMat = BakedRail.getLookAtMat(x, props.yOffset, 0, x + 1, props.yOffset, 0, false);
            sample.appendTransformed(props.rawModels.get(i % props.getModelCount()), pieceMat, 0xFFFFFFFF, PREVIEW_LIGHT);
        }
        if (sample.meshList.isEmpty()) return null;
        // The submit-node path writes triangles one by one, and the OBJ loader may hand us quads.
        sample.triangulate();

        return new Sample(styleKey, sample, measureExtent(sample));    }

    private static float measureExtent(RawModel model) {
        float minX = 0f, maxX = 0f, minY = 0f, maxY = 0f, minZ = 0f, maxZ = 0f;
        for (RawMesh mesh : model.meshList.values()) {
            for (Vertex vertex : mesh.vertices) {
                minX = Math.min(minX, vertex.position.x());
                maxX = Math.max(maxX, vertex.position.x());
                minY = Math.min(minY, vertex.position.y());
                maxY = Math.max(maxY, vertex.position.y());
                minZ = Math.min(minZ, vertex.position.z());
                maxZ = Math.max(maxZ, vertex.position.z());
            }
        }
        return Math.max(Math.max(maxX - minX, maxY - minY), Math.max(maxZ - minZ, 0.01f));
    }
}
