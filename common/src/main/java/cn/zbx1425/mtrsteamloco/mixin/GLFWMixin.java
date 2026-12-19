package cn.zbx1425.mtrsteamloco.mixin;

#if MC_VERSION >= "260200"
import net.minecraft.client.Minecraft;
#else
import cn.zbx1425.sowcer.ContextCapability;
import org.lwjgl.glfw.GLFW;
#endif
import org.spongepowered.asm.mixin.Mixin;
#if MC_VERSION < "260200"
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
#endif

#if MC_VERSION >= "260200"
/**
 * MC 26.2+ creates its window through SDL and renders through the renderpearl RHI, so no GLFW
 * context version promotion is required (and lwjgl-glfw is no longer bundled).
 */
@Mixin(Minecraft.class)
public class GLFWMixin {
}
#else
@Mixin(GLFW.class)
public class GLFWMixin {

    // Promote to a higher OpenGL version, as glVertexAttribDivisor is only available in OpenGL 3.3+

    @Inject(method = "glfwCreateWindow(IILjava/lang/CharSequence;JJ)J", at = @At("HEAD"), cancellable = true, remap = false)
    private static void glfwCreateWindow(int width, int height, CharSequence title, long monitor, long share, CallbackInfoReturnable<Long> cir) {
        cir.setReturnValue(ContextCapability.createWindow(width, height, title, monitor, share));
    }

}
#endif