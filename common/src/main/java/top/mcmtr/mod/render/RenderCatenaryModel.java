package top.mcmtr.mod.render;

import cn.zbx1425.mtrsteamloco.MainClient;
import cn.zbx1425.mtrsteamloco.data.EyeCandyProperties;
import cn.zbx1425.mtrsteamloco.data.EyeCandyRegistry;
import cn.zbx1425.sowcer.math.Matrix4f;
import com.mojang.blaze3d.vertex.PoseStack;
import mtr.block.IBlock;
import mtr.mappings.BlockEntityRendererMapper;
import mtr.render.RenderTrains;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import top.mcmtr.mod.blocks.BlockCatenaryWithModel;

public class RenderCatenaryModel<T extends BlockCatenaryWithModel.BlockCatenaryWithModelEntity> extends BlockEntityRendererMapper<T, RenderCatenaryModel.CatenaryModelRenderState> {

	private final String modelId;

	private static boolean loggedMissingModel = false;

	public RenderCatenaryModel(BlockEntityRenderDispatcher dispatcher, BlockCatenaryWithModel.CatenaryModel model) {
		super(dispatcher);
		modelId = model.getModelId();
	}

	@Override
	public void submit(CatenaryModelRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
		if (state.prop == null || state.prop.model == null) {
			if (!loggedMissingModel) {
				loggedMissingModel = true;
				top.mcmtr.Constants.LOGGER.warn("Missing catenary model resource for {}, make sure the eyecandy resources are available", state.modelId);
			}
			return;
		}

		final Matrix4f candyPose = new Matrix4f(poseStack.last().pose()).copy();
		candyPose.translate(0.5F, 0, 0.5F);
		candyPose.translate((float) state.offsetX, (float) state.offsetY, (float) state.offsetZ);
		candyPose.rotateY((float) (-Math.toRadians(state.blockYRotation) + Math.PI));
		candyPose.rotateX((float) Math.toRadians(state.rotateX));
		candyPose.rotateY((float) Math.toRadians(state.rotateY));
		candyPose.rotateZ((float) Math.toRadians(state.rotateZ));
		MainClient.drawScheduler.enqueue(state.prop.model, candyPose, state.lightToUse);
	}

	@Override
	public CatenaryModelRenderState createRenderState() {
		return new CatenaryModelRenderState();
	}

	@Override
	public void extractRenderState(T blockEntity, CatenaryModelRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
		final BlockState blockState = blockEntity.getBlockState();
		final Direction facing = IBlock.getStatePropertySafe(blockState, BlockCatenaryWithModel.FACING);
		state.blockYRotation = facing.toYRot();
		state.offsetX = blockEntity.getOffsetPosition().getX();
		state.offsetY = blockEntity.getOffsetPosition().getY();
		state.offsetZ = blockEntity.getOffsetPosition().getZ();
		state.rotateX = blockEntity.getRotation().getX();
		state.rotateY = blockEntity.getRotation().getY();
		state.rotateZ = blockEntity.getRotation().getZ();
		state.modelId = blockEntity.getModelId() == null ? modelId : blockEntity.getModelId();
		state.prop = EyeCandyRegistry.getProperty(state.modelId);
		state.lightToUse = RenderTrains.shouldNotRender(blockEntity.getBlockPos(), 256, null) ? 0 : state.lightCoords;
	}

	@Override
	public boolean shouldRenderOffScreen() {
		return true;
	}

	public static class CatenaryModelRenderState extends BlockEntityRenderState {
		String modelId;
		EyeCandyProperties prop;
		int lightToUse;
		float blockYRotation;
		double offsetX;
		double offsetY;
		double offsetZ;
		double rotateX;
		double rotateY;
		double rotateZ;
	}
}
