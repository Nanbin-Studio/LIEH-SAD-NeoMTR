package mtr.mixin;

import mtr.MTRClient;
import mtr.render.RenderTrains;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {

#if MC_VERSION >= "260200"
	// MC 26.3 split the frame into GameRenderer.update / extract / render, so the per frame work now
	// happens before the update step (the extract step that follows reads the simulated train state).
	@Inject(method = "renderFrame", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;update(Lnet/minecraft/client/DeltaTracker;)V"))
	void renderFramePre(CallbackInfo ci) {
		MTRClient.onNewRenderFrame();
		RenderTrains.simulate();
	}
#else
	@Inject(method = "renderFrame", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;render(Lnet/minecraft/client/DeltaTracker;Z)V"))
	void renderFramePre(CallbackInfo ci) {
		MTRClient.onNewRenderFrame();
		RenderTrains.simulate();
	}
#endif
}
