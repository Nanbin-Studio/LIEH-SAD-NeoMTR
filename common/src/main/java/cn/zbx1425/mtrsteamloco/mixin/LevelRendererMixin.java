package cn.zbx1425.mtrsteamloco.mixin;

#if MC_VERSION < "260200"
import cn.zbx1425.mtrsteamloco.MainClient;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
#else
import net.minecraft.client.Minecraft;
#endif
import org.spongepowered.asm.mixin.Mixin;

#if MC_VERSION >= "260200"
/**
 * MC 26.3 moved the section dirty tracking off the level renderer, so the light update hook lives in
 * {@link ClientChunkCacheMixin} instead.
 */
@Mixin(Minecraft.class)
public class LevelRendererMixin {
}
#else
@Mixin(value = LevelRenderer.class, priority = 100)
public class LevelRendererMixin {

    // Sodium applies @Overwrite to them so have to inject them all, rather than just setSectionDirty(IIIZ)
    // TODO Will it include unnecessary updates?

    @Inject(method = "setSectionDirtyWithNeighbors", at = @At("HEAD"))
    private void setSectionDirtyWithNeighbors(int sectionX, int sectionY, int sectionZ, CallbackInfo ci) {
        for (int i = sectionZ - 1; i <= sectionZ + 1; ++i) {
            for (int j = sectionX - 1; j <= sectionX + 1; ++j) {
                MainClient.railRenderDispatcher.registerLightUpdate(j, sectionY - 1, sectionY + 1, i);
            }
        }
    }

    @Inject(method = "setSectionDirty(IIIZ)V", at = @At("HEAD"))
    private void setSectionDirty(int sectionX, int sectionY, int sectionZ, boolean reRenderOnMainThread, CallbackInfo ci) {
        MainClient.railRenderDispatcher.registerLightUpdate(sectionX, sectionY, sectionY, sectionZ);
    }

    @Inject(method = "setSectionDirty(III)V", at = @At("HEAD"))
    private void setSectionDirty(int sectionX, int sectionY, int sectionZ, CallbackInfo ci) {
        MainClient.railRenderDispatcher.registerLightUpdate(sectionX, sectionY, sectionY, sectionZ);
    }

}
#endif
