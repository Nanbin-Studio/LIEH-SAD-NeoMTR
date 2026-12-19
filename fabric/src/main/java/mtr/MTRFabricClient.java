package mtr;

import mtr.util.UtilitiesClient;

import cn.zbx1425.mtrsteamloco.Main;
import cn.zbx1425.mtrsteamloco.MainClient;
import cn.zbx1425.mtrsteamloco.NTEClientCommand;
import cn.zbx1425.mtrsteamloco.gui.DebugHud;
import cn.zbx1425.mtrsteamloco.gui.ScriptDebugOverlay;
import cn.zbx1425.mtrsteamloco.render.train.SteamSmokeParticle;
import cn.zbx1425.sowcerext.model.integration.BufferSourceProxy;
import com.mojang.blaze3d.vertex.PoseStack;
import mtr.client.CustomResources;
import mtr.client.ICustomResources;
import mtr.render.RenderDrivingOverlay;
import mtr.render.RenderTrains;
import mtr.screen.ResourcePackCreatorScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.world.phys.Vec3;

public class MTRFabricClient implements ClientModInitializer, ICustomResources {

	@Override
	public void onInitializeClient() {
		MTRClient.init();
		MainClient.init();
		com.lx862.jcm.mod.JCMClient.initializeClient();
		top.mcmtr.mod.InitClient.init();
		top.mcmtr.mod.packet.MSDNetworking.setupPacketClient();
		MTRFabric.PACKET_REGISTRY.commitClient();
		MTRFabric.PACKET_REGISTRY.commitClient();

#if MC_VERSION >= "260200"
		// MC 26.3 collects every submit before it opens the main render pass, so this is the only point
		// in the frame where the mod may load textures, upload models and bake glyphs; it also runs
		// before the engine submits entities and block entities, which is why the buffer source pushed
		// here stays current for the rest of the frame. The batched custom shader draws cannot run
		// yet (no pass is open) and are issued later from AFTER_SOLID_FEATURES.
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
			// Same contract as 26.1.2: the frame's model view matrix carries the camera rotation only,
			// so the mod has to draw camera relative geometry (that is also how vanilla submits
			// entities: their position is given relative to the camera).
			final PoseStack matrices = context.poseStack();
			matrices.pushPose();
			final Vec3 cameraPos = UtilitiesClient.getMainCamera(Minecraft.getInstance().gameRenderer).position();
			matrices.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);
			final mtr.util.MultiBufferSource vertexConsumers = mtr.util.MultiBufferSource.push(context.submitNodeCollector());
			RenderTrains.render(0, matrices, vertexConsumers);
			vertexConsumers.flush();
			matrices.popPose();
		});
		LevelRenderEvents.AFTER_SOLID_FEATURES.register(context ->
				MainClient.drawScheduler.batchManager.drawDeferred());#else
		LevelRenderEvents.AFTER_SOLID_FEATURES.register(context -> {
			final PoseStack matrices = context.poseStack();
			matrices.pushPose();
			final Vec3 cameraPos = UtilitiesClient.getMainCamera(Minecraft.getInstance().gameRenderer).position();
			matrices.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);
			RenderTrains.render(0, matrices, context.bufferSource());
			matrices.popPose();
		});
#endif
		LevelRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, blockOutlineRenderState) -> {
			Profiler.get().popPush("NTEBlockEntities");
			BufferSourceProxy vertexConsumersProxy = new BufferSourceProxy(UtilitiesClient.getBufferSource());
			MainClient.drawScheduler.commit(vertexConsumersProxy, MainClient.drawContext);
			vertexConsumersProxy.commit();
#if MC_VERSION >= "260200"
			mtr.util.MultiBufferSource.current().flush();
#endif
            return true;
        });
		LevelRenderEvents.END_MAIN.register(event -> {
			ResourcePackCreatorScreen.render(event.poseStack());
			MainClient.drawContext.resetFrameProfiler();
#if MC_VERSION >= "260200"
			// The frame's submit phase is over, so stop handing the drained collector out.
			mtr.util.MultiBufferSource.pop();
#endif
		});
		HudElementRegistry.addFirst(MTR.id("driving_hud"), (guiGraphics, tickDelta) -> RenderDrivingOverlay.render(guiGraphics));
		HudElementRegistry.addFirst(MTR.id("rail_preview_hud"), (guiGraphics, tickDelta) -> cn.zbx1425.mtrsteamloco.gui.RailPreviewOverlay.render(guiGraphics));
		ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new CustomResourcesWrapper());
		MTRFabric.PACKET_REGISTRY.commitClient();

		DebugScreenEntries.register(Main.id("renderer_info"), new DebugHud());

		ParticleProviderRegistry.getInstance().register(Main.PARTICLE_STEAM_SMOKE, SteamSmokeParticle.Provider::new);
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
			NTEClientCommand.register(dispatcher, ClientCommands::literal);
		});
		HudElementRegistry.addLast(MTR.id("js_debug_hud"), (guiGraphics, tickDelta) -> ScriptDebugOverlay.render(guiGraphics));

		MTRClient.onClientSetup();
		MainClient.onClientSetup();
	}

	private static class CustomResourcesWrapper implements SimpleSynchronousResourceReloadListener {

		@Override
		public Identifier getFabricId() {
			return MTR.id(CUSTOM_RESOURCES_ID);
		}

		@Override
		public void onResourceManagerReload(ResourceManager resourceManager) {
			CustomResources.reload(resourceManager);
		}
	}
}
