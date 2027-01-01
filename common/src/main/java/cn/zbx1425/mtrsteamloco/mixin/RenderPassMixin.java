package cn.zbx1425.mtrsteamloco.mixin;

#if MC_VERSION >= "260200"
import cn.zbx1425.sowcer.util.RenderPassTracker;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.frontend.FrontendRenderPass;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Feeds every renderpearl pass into {@link RenderPassTracker}, so the mod can draw into the pass the
 * engine already has open instead of trying to open a second one (which MC 26.2+ rejects).
 */
@Mixin(FrontendRenderPass.class)
public class RenderPassMixin {

	@Inject(method = "<init>", at = @At("RETURN"))
	private void onPassOpened(CallbackInfo ci) {
		RenderPassTracker.onPassOpened((RenderPass) (Object) this);
	}

	@Inject(method = "close", at = @At("HEAD"))
	private void onPassClosed(CallbackInfo ci) {
		RenderPassTracker.onPassClosed((RenderPass) (Object) this);
	}
}
#else
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Minecraft.class)
public class RenderPassMixin {
}
#endif
