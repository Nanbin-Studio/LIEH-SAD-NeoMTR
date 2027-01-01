package cn.zbx1425.mtrsteamloco.mixin;

import cn.zbx1425.mtrsteamloco.render.rail.RailStylePictureInPictureRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.GameRenderer;
#if MC_VERSION >= "260200"
import mtr.util.MultiBufferSource;
#else
import net.minecraft.client.renderer.MultiBufferSource;
#endif
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.ArrayList;
import java.util.List;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @Shadow @Final Minecraft minecraft;
    @Unique private Boolean hideGuiOptionCache = null;

    /**
     * Registers the rail style preview with the GUI renderer, which is created here, so that the GUI
     * knows how to draw the preview of the rail style selection screen.
     */
#if MC_VERSION >= "260200"
    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer;<init>(Lnet/minecraft/client/renderer/state/gui/GuiRenderState;Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher;Ljava/util/List;)V"), index = 2)
    private static List<PictureInPictureRenderer<?>> mtrnte$addRailStylePreview(List<PictureInPictureRenderer<?>> renderers) {
        // NeoForge hands its own registration objects over here; it is served by NeoForge's
        // RegisterPictureInPictureRenderersEvent instead.
        if (renderers.isEmpty() || !(renderers.get(0) instanceof PictureInPictureRenderer<?>)) return renderers;

        // MC 26.3 no longer passes a shared buffer source to the picture-in-picture renderers.
        final List<PictureInPictureRenderer<?>> withRailStylePreview = new ArrayList<>(renderers);
        withRailStylePreview.add(new RailStylePictureInPictureRenderer());
        return withRailStylePreview;
    }
#else
    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer;<init>(Lnet/minecraft/client/renderer/state/gui/GuiRenderState;Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher;Ljava/util/List;)V"), index = 4)
    private static List<PictureInPictureRenderer<?>> mtrnte$addRailStylePreview(List<PictureInPictureRenderer<?>> renderers) {
        // NeoForge hands its own registration objects over here; it is served by NeoForge's
        // RegisterPictureInPictureRenderersEvent instead.
        if (renderers.isEmpty() || !(renderers.get(0) instanceof PictureInPictureRenderer<?>)) return renderers;

        final MultiBufferSource.BufferSource bufferSource =
                ((PictureInPictureRendererAccessor) renderers.get(0)).mtrnte$getBufferSource();
        final List<PictureInPictureRenderer<?>> withRailStylePreview = new ArrayList<>(renderers);
        withRailStylePreview.add(new RailStylePictureInPictureRenderer(bufferSource));
        return withRailStylePreview;
    }
#endif
//
//    @Inject(method = "getProjectionMatrix", at = @At("TAIL"), cancellable = true)
//    void getProjectionMatrixTail(double fov, CallbackInfoReturnable<org.joml.Matrix4f> cir) {
//        if (RailRenderDispatcher.isPreviewingModel) {
//            org.joml.Matrix4f result = new org.joml.Matrix4f();
//            result.translation(0.5f, 0f, 0f);
//            result.scale(0.8f, 0.8f, 1f);
//            result.mul(cir.getReturnValue());
//
//            cir.setReturnValue(result);
//        }
//        if (RailRenderDispatcher.isPreviewingModel && hideGuiOptionCache == null) {
//            hideGuiOptionCache = minecraft.options.hideGui;
//            minecraft.options.hideGui = true;
//        } else if (!RailRenderDispatcher.isPreviewingModel && hideGuiOptionCache != null) {
//            minecraft.options.hideGui = hideGuiOptionCache;
//            hideGuiOptionCache = null;
//        }
//    }
}
