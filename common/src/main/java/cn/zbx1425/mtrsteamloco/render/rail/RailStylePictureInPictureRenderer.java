package cn.zbx1425.mtrsteamloco.render.rail;

import mtr.util.UtilitiesClient;

import cn.zbx1425.mtrsteamloco.MainClient;
import cn.zbx1425.sowcer.batch.EnqueueProp;
import cn.zbx1425.sowcer.batch.MaterialProp;
import cn.zbx1425.sowcer.batch.ShaderProp;
import cn.zbx1425.sowcer.math.Matrix4f;
import cn.zbx1425.sowcer.util.DrawContext;
import cn.zbx1425.sowcer.util.GlStateTracker;
import cn.zbx1425.sowcerext.model.RawMesh;
import cn.zbx1425.sowcerext.model.RawModel;
import cn.zbx1425.sowcerext.model.integration.FaceList;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
#if MC_VERSION >= "260200"
import mtr.util.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
#else
import net.minecraft.client.renderer.MultiBufferSource;
#endif

/**
 * Draws the rail sample of the style selection screen. The game renders 3D content inside a GUI
 * through its picture-in-picture pass, so this renderer runs the sample through the regular model
 * rendering path and the result is blitted into the GUI.
 */
public class RailStylePictureInPictureRenderer extends PictureInPictureRenderer<RailStylePreviewState> {

    private static final long SPIN_PERIOD_MILLIS = 8000L;

#if MC_VERSION >= "260200"
    public RailStylePictureInPictureRenderer() {
        super();
    }
#else
    public RailStylePictureInPictureRenderer(MultiBufferSource.BufferSource bufferSource) {
        super(bufferSource);
    }
#endif

    @Override
    public Class<RailStylePreviewState> getRenderStateClass() {
        return RailStylePreviewState.class;
    }

    @Override
    protected String getTextureLabel() {
        return "NTE rail style preview";
    }

    @Override
    protected float getTranslateY(int height, int guiScale) {
        // The sample is centred on its origin rather than standing on the bottom edge.
        return height / 2f;
    }

#if MC_VERSION >= "260200"
    @Override
    protected void renderToTexture(RailStylePreviewState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
        // MC 26.3 draws the GUI, and the 3D content in it, from submit nodes. The sample is therefore
        // submitted as custom geometry with the render types its materials use, which also means it
        // goes through whatever backend and shader pipeline the game picked (OpenGL or Vulkan).
        final RailStylePreviewModel.Sample sample = RailStylePreviewModel.getSample(state.styleKey());
        if (sample == null || !sample.hasGeometry()) return;

        applyPreviewRotation(poseStack);
        submitSample(sample.rawModel(), poseStack, submitNodeCollector);
    }

    private static void submitSample(RawModel model, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
        final DrawContext drawContext = new DrawContext();
        for (RawMesh mesh : model.meshList.values()) {
            final MaterialProp material = mesh.materialProp;
            final RenderType renderType = material.getBlazeRenderType();
            final int color = material.hackGlState.color != null ? material.hackGlState.color : 0xFFFFFFFF;
            final int light = material.hackGlState.lightmap != null ? material.hackGlState.lightmap : RailStylePreviewModel.PREVIEW_LIGHT;
            submitNodeCollector.submitCustomGeometry(poseStack, renderType, (pose, vertexConsumer) -> {
                final FaceList faces = new FaceList(renderType, material.translucent);
                // The pose handed to the submit node already carries the GUI and preview transforms,
                // so the vertices stay in model space.
                mesh.writeBlazeBuffer(faces, Matrix4f.IDENTITY, color, light, drawContext);
                faces.commit(vertexConsumer);
            });
        }
    }
#else
    @Override
    protected void renderToTexture(RailStylePreviewState state, PoseStack poseStack) {
        final RailStylePreviewModel.Sample sample = RailStylePreviewModel.getSample(state.styleKey());
        if (sample == null || !sample.ensureUploaded()) return;

        applyPreviewRotation(poseStack);

        GlStateTracker.capture();
        MainClient.drawScheduler.batchManager.enqueue(sample.vertArrays(), EnqueueProp.DEFAULT,
                new ShaderProp().setViewMatrix(new Matrix4f(poseStack.last().pose())));
        MainClient.drawScheduler.commitRaw(MainClient.drawContext);
        GlStateTracker.restore();
    }
#endif

    /**
     * The sample is laid out in world space (Y up), while the GUI's 3D pass has Y pointing down, so it
     * would show up upside down. Rotating it half a turn inside the screen plane puts it upright
     * without mirroring the geometry, which would invert the winding of its faces.
     */
    private static void applyPreviewRotation(PoseStack poseStack) {
        UtilitiesClient.rotate(poseStack, Axis.ZP.rotationDegrees(180f));

        // The sample spins at a fixed rate; keeping it out of the render state keeps that state
        // constant between frames.
        final float spinDegrees = (System.currentTimeMillis() % SPIN_PERIOD_MILLIS) * 360f / SPIN_PERIOD_MILLIS;
        UtilitiesClient.rotate(poseStack, Axis.YP.rotationDegrees(spinDegrees));
        UtilitiesClient.rotate(poseStack, Axis.XP.rotationDegrees(-18f));
    }
}
