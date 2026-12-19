package cn.zbx1425.mtrsteamloco.mixin;

#if MC_VERSION < "260200"
import cn.zbx1425.sowcer.vertex.HackGlState;
#endif
import org.spongepowered.asm.mixin.Mixin;
#if MC_VERSION < "260200"
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
#endif

#if MC_VERSION >= "260200"
/**
 * On MC 26.2+ all drawing goes through the backend-neutral renderpearl RenderPass API (used by
 * both the OpenGL and the Vulkan backend), so there is no OpenGL vertex-array state to patch.
 * The class is kept so the mixin configuration stays identical across supported versions.
 */
@Mixin(targets = { "com.mojang.renderpearl.backend.opengl.GlCommandEncoder" })
public class GlCommandEncoderMixin {
}
#else
@Mixin(targets = { "com.mojang.blaze3d.opengl.GlCommandEncoder" })
public class GlCommandEncoderMixin {

    @Inject(method = "drawFromBuffers", at = @At(
        value = "INVOKE",
        target = "Lcom/mojang/blaze3d/opengl/VertexArrayCache;bindVertexArray(Lcom/mojang/blaze3d/vertex/VertexFormat;Lcom/mojang/blaze3d/opengl/GlBuffer;)V",
        shift = At.Shift.AFTER
    ))
    public void drawFromBuffers(CallbackInfo ci) {
        HackGlState.applyPendingState();
    }
}
#endif
