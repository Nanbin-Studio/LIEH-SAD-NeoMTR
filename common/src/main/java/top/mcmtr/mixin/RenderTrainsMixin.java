package top.mcmtr.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import mtr.client.IDrawing;
import mtr.render.RenderTrains;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
#if MC_VERSION >= "260200"
import mtr.util.MultiBufferSource;
#else
import net.minecraft.client.renderer.MultiBufferSource;
#endif
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.LightLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.mcmtr.Constants;
import top.mcmtr.core.data.RigidCatenary;
import top.mcmtr.mod.client.MSDMinecraftClientData;

@Mixin(RenderTrains.class)
public abstract class RenderTrainsMixin {

	@Unique
	private static final Identifier CATENARY_TEXTURE = Constants.id("textures/block/overhead_line.png");

	@Unique
	private static final Identifier RIGID_CATENARY_TEXTURE = Constants.id("textures/block/rigid_overhead_line.png");

	@Inject(method = "render", at = @At(value = "HEAD"), remap = false)
	private static void renderCatenary(float tickDelta, PoseStack poseStack, MultiBufferSource vertexConsumers, CallbackInfo ci) {
		final ClientLevel clientLevel = Minecraft.getInstance().level;
		if (clientLevel == null) {
			return;
		}

		final MSDMinecraftClientData clientData = MSDMinecraftClientData.getInstance();
		clientData.catenaryWrapperList.values().forEach(catenaryWrapper -> {
			final top.mcmtr.core.data.Catenary catenary = catenaryWrapper.getCatenary();
			switch (catenary.getCatenaryType()) {
				case CATENARY:
					renderCatenaryStandard(clientLevel, catenary);
					break;
				case ELECTRIC:
					catenary.catenaryMath.render((x1, y1, z1, x2, y2, z2, count, i, base, sinX, sinZ, increment) -> IDrawing.drawLine((renderType, callback) -> callback.accept(poseStack.last(), vertexConsumers.getBuffer(renderType)), (float) x1, (float) (y1 + 0.5F), (float) z1, (float) x2, (float) (y2 + 0.5F), (float) z2, 0, 0, 0));
					break;
				case RIGID_SOFT_CATENARY:
					renderRigidSoftCatenaryStandard(clientLevel, catenary);
					break;
				default:
					break;
			}
		});

		clientData.rigidCatenaryWrapperList.values().forEach(rigidCatenaryWrapper -> renderRigidCatenaryStandard(clientLevel, rigidCatenaryWrapper.getRigidCatenary()));
	}

	@Unique
	private static void renderCatenaryStandard(ClientLevel clientLevel, top.mcmtr.core.data.Catenary catenary) {
		catenary.catenaryMath.render((x1, y1, z1, x2, y2, z2, count, i, base, sinX, sinZ, increment) -> {
			final BlockPos blockPos = new BlockPos((int) Math.floor(x1), (int) Math.floor(y1), (int) Math.floor(z1));
			final int light = LightCoordsUtil.pack(clientLevel.getBrightness(LightLayer.BLOCK, blockPos), clientLevel.getBrightness(LightLayer.SKY, blockPos));
			RenderTrains.scheduleRender(CATENARY_TEXTURE, false, RenderTrains.QueuedRenderLayer.EXTERIOR, (matrices, vertexConsumer) -> {
				if (count < 8) {
					drawTexture(matrices, vertexConsumer, x1, y1 + 0.65F + base, z1, x2, y2 + 0.65F + base, z2, x2, y2, z2, x1, y1, z1, 0.0F, 0.0F, 1.0F, 1.0F, light);
					drawTexture(matrices, vertexConsumer, x2, y2 + 0.65F + base, z2, x1, y1 + 0.65F + base, z1, x1, y1, z1, x2, y2, z2, 0.0F, 1.0F, 1.0F, 0.0F, light);
				} else if (i < (count / 2 - increment)) {
					drawTexture(matrices, vertexConsumer, x1, y1 + 0.65F + base, z1, x2, y2 + 0.65F + (base * 0.5), z2, x2, y2, z2, x1, y1, z1, 0.0F, 0.0F, 1.0F, 1.0F, light);
					drawTexture(matrices, vertexConsumer, x2, y2 + 0.65F + (base * 0.5), z2, x1, y1 + 0.65F + base, z1, x1, y1, z1, x2, y2, z2, 0.0F, 1.0F, 1.0F, 0.0F, light);
				} else if (i >= (count / 2)) {
					drawTexture(matrices, vertexConsumer, x1, y1 + 0.65F + base, z1, x2, y2 + 0.65F + (base / 0.5), z2, x2, y2, z2, x1, y1, z1, 0.0F, 0.0F, 1.0F, 1.0F, light);
					drawTexture(matrices, vertexConsumer, x2, y2 + 0.65F + (base / 0.5), z2, x1, y1 + 0.65F + base, z1, x1, y1, z1, x2, y2, z2, 0.0F, 1.0F, 1.0F, 0.0F, light);
				} else {
					drawTexture(matrices, vertexConsumer, x1, y1 + 0.65F + base, z1, x2, y2 + 0.65F + base, z2, x2, y2, z2, x1, y1, z1, 0.0F, 0.0F, 1.0F, 1.0F, light);
					drawTexture(matrices, vertexConsumer, x2, y2 + 0.65F + base, z2, x1, y1 + 0.65F + base, z1, x1, y1, z1, x2, y2, z2, 0.0F, 1.0F, 1.0F, 0.0F, light);
				}
				drawTexture(matrices, vertexConsumer, x1 - sinX, y1, z1 + sinZ, x2 - sinX, y2, z2 + sinZ, x2 + sinX, y2, z2 - sinZ, x1 + sinX, y1, z1 - sinZ, 0.0F, 0.0F, 1.0F, 0.03125F, light);
				drawTexture(matrices, vertexConsumer, x2 - sinX, y2, z2 + sinZ, x1 - sinX, y1, z1 + sinZ, x1 + sinX, y1, z1 - sinZ, x2 + sinX, y2, z2 - sinZ, 0.0F, 0.03125F, 1.0F, 0.0F, light);
			});
		});
	}

	@Unique
	private static void renderRigidCatenaryStandard(ClientLevel clientLevel, RigidCatenary rigidCatenary) {
		rigidCatenary.rigidCatenaryMath.render((x1, z1, x2, z2, x3, z3, x4, z4, x5, z5, x6, z6, x7, z7, x8, z8, y1, y2) -> {
			final BlockPos blockPos = new BlockPos((int) Math.floor(x1), (int) Math.floor(y1), (int) Math.floor(z1));
			final int light = LightCoordsUtil.pack(clientLevel.getBrightness(LightLayer.BLOCK, blockPos), clientLevel.getBrightness(LightLayer.SKY, blockPos));
			RenderTrains.scheduleRender(RIGID_CATENARY_TEXTURE, false, RenderTrains.QueuedRenderLayer.EXTERIOR, (matrices, vertexConsumer) -> {
				drawTexture(matrices, vertexConsumer, x1, y1, z1, x2, y1, z2, x3, y2, z3, x4, y2, z4, 0.0F, 0.0F, 1.0F, 0.03125F, light);
				drawTexture(matrices, vertexConsumer, x3, y2, z3, x2, y1, z2, x1, y1, z1, x4, y2, z4, 0.0F, 0.03125F, 1.0F, 0.0F, light);
				drawTexture(matrices, vertexConsumer, x1, y1, z1, x5, y1 + 0.125F, z5, x8, y2 + 0.125F, z8, x4, y2, z4, 0.0F, 0.5F, 1.0F, 1.0F, light);
				drawTexture(matrices, vertexConsumer, x8, y2 + 0.125F, z8, x5, y1 + 0.125F, z5, x1, y1, z1, x4, y2, z4, 0.0F, 1.0F, 1.0F, 0.5F, light);
				drawTexture(matrices, vertexConsumer, x2, y1, z2, x6, y1 + 0.125F, z6, x7, y2 + 0.125F, z7, x3, y2, z3, 0.0F, 0.5F, 1.0F, 1.0F, light);
				drawTexture(matrices, vertexConsumer, x7, y2 + 0.125F, z7, x6, y1 + 0.125F, z6, x2, y1, z2, x3, y2, z3, 0.0F, 1.0F, 1.0F, 0.5F, light);
				drawTexture(matrices, vertexConsumer, x5, y1 + 0.125F, z5, x6, y1 + 0.125F, z6, x7, y2 + 0.125F, z7, x8, y2 + 0.125F, z8, 0.0F, 0.5F, 1.0F, 1.0F, light);
				drawTexture(matrices, vertexConsumer, x7, y2 + 0.125F, z7, x6, y1 + 0.125F, z6, x5, y1 + 0.125F, z5, x8, y2 + 0.125F, z8, 0.0F, 1.0F, 1.0F, 0.5F, light);
			});
		});
	}

	@Unique
	private static void renderRigidSoftCatenaryStandard(ClientLevel clientLevel, top.mcmtr.core.data.Catenary catenary) {
		catenary.catenaryMath.render((x1, y1, z1, x2, y2, z2, count, i, base, sinX, sinZ, increment) -> {
			final BlockPos blockPos = new BlockPos((int) Math.floor(x1), (int) Math.floor(y1), (int) Math.floor(z1));
			final int light = LightCoordsUtil.pack(clientLevel.getBrightness(LightLayer.BLOCK, blockPos), clientLevel.getBrightness(LightLayer.SKY, blockPos));
			RenderTrains.scheduleRender(CATENARY_TEXTURE, false, RenderTrains.QueuedRenderLayer.EXTERIOR, (matrices, vertexConsumer) -> {
				drawTexture(matrices, vertexConsumer, x1 - sinX, y1, z1 + sinZ, x2 - sinX, y2, z2 + sinZ, x2 + sinX, y2, z2 - sinZ, x1 + sinX, y1, z1 - sinZ, 0.0F, 0.0F, 1.0F, 0.03125F, light);
				drawTexture(matrices, vertexConsumer, x2 - sinX, y2, z2 + sinZ, x1 - sinX, y1, z1 + sinZ, x1 + sinX, y1, z1 - sinZ, x2 + sinX, y2, z2 - sinZ, 0.0F, 0.03125F, 1.0F, 0.0F, light);
				drawTexture(matrices, vertexConsumer, x1, y1 + 0.03125F, z1, x2, y2 + 0.03125F, z2, x2, y2, z2, x1, y1, z1, 0.0F, 0.0F, 1.0F, 0.03125F, light);
				drawTexture(matrices, vertexConsumer, x2, y2 + 0.03125F, z2, x1, y1 + 0.03125F, z1, x1, y1, z1, x2, y2, z2, 0.0F, 0.03125F, 1.0F, 0.0F, light);
			});
		});
	}

	@Unique
	private static void drawTexture(PoseStack matrices, VertexConsumer vertexConsumer, double x1, double y1, double z1, double x2, double y2, double z2, double x3, double y3, double z3, double x4, double y4, double z4, float u1, float v1, float u2, float v2, int light) {
		IDrawing.drawTexture(matrices.last(), vertexConsumer, (float) x1, (float) y1, (float) z1, (float) x2, (float) y2, (float) z2, (float) x3, (float) y3, (float) z3, (float) x4, (float) y4, (float) z4, u1, v1, u2, v2, Direction.UP, -1, light);
	}
}
