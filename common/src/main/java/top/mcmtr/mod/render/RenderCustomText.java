package top.mcmtr.mod.render;

import com.mojang.blaze3d.vertex.PoseStack;
import mtr.client.IDrawing;
import mtr.data.IGui;
import mtr.mappings.BlockEntityRendererMapper;
import mtr.mappings.MatrixStackWrapper;
import mtr.render.RenderTrains;
import mtr.util.UtilitiesClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
#if MC_VERSION >= "260200"
import mtr.util.MultiBufferSource;
#else
import net.minecraft.client.renderer.MultiBufferSource;
#endif
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import top.mcmtr.mod.blocks.BlockCustomTextBase;
import top.mcmtr.mod.config.Config;

public class RenderCustomText<T extends BlockCustomTextBase.BlockCustomTextEntity> extends BlockEntityRendererMapper<T, RenderCustomText.CustomTextRenderState> implements IGui {

	private final int maxArrivals;
	private final float bigScale;
	private final float firstRowScale;
	private final float secondRowScale;
	private final float rowSpacing;
	private final float startX;
	private final float startY;
	private final float startZ;
	private final float maxHeight;
	private final float maxWidth;
	private final boolean rotate90;
	private final int[] colors;

	public RenderCustomText(BlockEntityRenderDispatcher dispatcher, int maxArrivals, float startX, float startY, float startZ, float maxHeight, float maxWidth, boolean rotate90, float textPadding, float fRowTextPadding, float sRowTextPadding, float rowSpacing, int... colors) {
		super(dispatcher);
		this.maxArrivals = maxArrivals;
		this.bigScale = 160 * maxArrivals / maxHeight * textPadding;
		this.firstRowScale = 160 * maxArrivals / maxHeight * fRowTextPadding;
		this.secondRowScale = 160 * maxArrivals / maxHeight * sRowTextPadding;
		this.startX = startX;
		this.startY = startY;
		this.startZ = startZ;
		this.maxHeight = maxHeight;
		this.maxWidth = maxWidth;
		this.rotate90 = rotate90;
		this.rowSpacing = rowSpacing;
		this.colors = new int[maxArrivals];
		System.arraycopy(colors, 0, this.colors, 0, Math.min(colors.length, maxArrivals));
		for (int i = colors.length; i < maxArrivals; i++) {
			this.colors[i] = colors[colors.length - 1];
		}
	}

	@Override
	public void submit(CustomTextRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
		if (!state.shouldRender) {
			return;
		}

		final Font font = Minecraft.getInstance().font;
		final MultiBufferSource.BufferSource immediate = UtilitiesClient.getBufferSource();
		final float maxWidthBlocks = maxWidth / 16F;

		for (int side = 0; side < 2; side++) {
			final boolean rightAlign = side == 1;
			// the second pass renders the opposite face of the block, as the reference implementation does
			final Direction facing = rightAlign ? state.facing.getOpposite() : state.facing;
			final int sideOffsetX = rightAlign ? state.facing.getStepX() : 0;
			final int sideOffsetZ = rightAlign ? state.facing.getStepZ() : 0;

			poseStack.pushPose();
			poseStack.translate(0.5 + sideOffsetX, 0, 0.5 + sideOffsetZ);
			UtilitiesClient.rotateYDegrees(poseStack, (rotate90 ? 90 : 0) - facing.toYRot());
			UtilitiesClient.rotateZDegrees(poseStack, 180);

			for (int i = 0; i < maxArrivals; i++) {
				final String message = state.messages[i];
				if (message == null || message.isEmpty()) {
					continue;
				}

				final String[] split = message.split("\\|");
				final String bigText = split[0];
				final String smallText = split.length > 1 ? split[split.length - 1] : null;
				final int color = ARGB_BLACK | colors[i];

				final float x = (rightAlign ? 13 - startX : startX - 8) / 16F;
				final float y = -startY / 16F + i * maxHeight / maxArrivals / 16F;
				final float z = (startZ - 8) / 16F - 0.02F - SMALL_OFFSET * 2;

				poseStack.pushPose();
				poseStack.translate(x, y, z);

				if (smallText == null) {
					drawText(poseStack, font, immediate, bigText, maxWidthBlocks, bigScale, color, rightAlign, state.lightCoords);
				} else {
					drawText(poseStack, font, immediate, bigText, maxWidthBlocks, firstRowScale, color, rightAlign, state.lightCoords);
					poseStack.pushPose();
					// the second row sits slightly below the first one, like the reference implementation
					poseStack.translate(0, 8F / firstRowScale + rowSpacing / 16F, 0);
					drawText(poseStack, font, immediate, smallText, maxWidthBlocks, secondRowScale, color, rightAlign, state.lightCoords);
					poseStack.popPose();
				}

				poseStack.popPose();
			}

			poseStack.popPose();
		}

		immediate.endBatch();
	}

	private static void drawText(PoseStack poseStack, Font font, MultiBufferSource.BufferSource immediate, String text, float maxWidth, float scale, int color, boolean rightAlign, int light) {
		// The reference renders text centred on the row origin (MTR's GraphicsHolder#drawText uses centre alignment),
		// and for the mirrored face it mirrors the anchor position within the text box.
		final float scaledWidth = font.width(text) / scale;
		final float alignX = rightAlign ? maxWidth - Math.min(scaledWidth, maxWidth) : 0;
		// the reference text box height is 9 pixels, matching the original implementation
		final float maxHeight = 9F / scale;
		IDrawing.drawStringWithFont(new MatrixStackWrapper.PoseStack(poseStack), font, immediate, text, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, alignX, 0, maxWidth, maxHeight, scale, color, false, light, null, new IDrawing.TextDrawingCallback.World());
	}

	@Override
	public CustomTextRenderState createRenderState() {
		return new CustomTextRenderState();
	}

	@Override
	public void extractRenderState(T blockEntity, CustomTextRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
		final BlockState blockState = blockEntity.getBlockState();
		final Direction facing = mtr.block.IBlock.getStatePropertySafe(blockState, BlockCustomTextBase.FACING);

		state.shouldRender = !RenderTrains.shouldNotRender(blockEntity.getBlockPos(), Config.getCustomTextSignMaxViewDistance(), facing);
		state.facing = facing;
		state.lightCoords = LightCoordsUtil.pack(15, 15);
		for (int i = 0; i < maxArrivals; i++) {
			state.messages[i] = blockEntity.getMessage(i);
		}
	}

	public static class CustomTextRenderState extends BlockEntityRenderState {
		boolean shouldRender;
		Direction facing;
		final String[] messages = new String[16];
	}
}
