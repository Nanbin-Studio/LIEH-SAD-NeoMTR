package cn.zbx1425.mtrsteamloco.mixin;

#if MC_VERSION >= "260200"
import cn.zbx1425.mtrsteamloco.MainClient;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LightLayer;
#else
import net.minecraft.client.Minecraft;
#endif
import org.spongepowered.asm.mixin.Mixin;
#if MC_VERSION >= "260200"
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
#endif

#if MC_VERSION >= "260200"
/**
 * MC 26.3 moved the chunk section dirty tracking onto the client chunk cache, so the rail lighting
 * is refreshed from the light update hook here instead of {@code LevelRendererMixin}.
 */
@Mixin(ClientChunkCache.class)
public class ClientChunkCacheMixin {

	@Inject(method = "onLightUpdate", at = @At("HEAD"))
	private void railLightUpdate(LightLayer layer, SectionPos sectionPos, CallbackInfo ci) {
		MainClient.railRenderDispatcher.registerLightUpdate(sectionPos.x(), sectionPos.y(), sectionPos.y(), sectionPos.z());
	}
}
#else
@Mixin(Minecraft.class)
public class ClientChunkCacheMixin {
}
#endif
