package com.Nanbin.client.Render;

import com.mojang.blaze3d.vertex.PoseStack;
import mtr.client.IDrawing;
import mtr.data.IGui;
import mtr.mappings.BlockEntityRendererMapper;
import mtr.mappings.MatrixStackWrapper;
import mtr.render.RenderRailwaySign;
import mtr.render.RenderTrains;
import mtr.render.StoredMatrixTransformations;
import mtr.util.UtilitiesClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Set;
import com.Nanbin.InterfaceClass.CRTSignLayout;
import com.Nanbin.Registry.RegBlock.BlockCRTRailwaySign;
import com.Nanbin.client.CRTRailwaySignEditor.render.LayoutTexture;
import com.Nanbin.client.Screen.RailwaySignToolbar;

/**
 * Each wall panel carries two independently editable half-block cells.
 *
 * <p>渲染几何与底板规则对齐上游 {@code 1.20.1+mtr3} 分支的
 * {@code RenderCRTRailwaySign} / {@code RenderCRTRailwaySignWall1} / {@code CrtRenderLayers}：</p>
 * <ul>
 *   <li>非墙牌布局变换 z = {@link #SIGN_Z_OFFSET} (-0.075)，墙牌内容 z = {@link #CONTENT_OFFSET_Z} (0.36875)；</li>
 *   <li>底板沿本地 z 后移 {@link #BACKGROUND_Z} (0.003125)，先于内容绘制；</li>
 *   <li>无内容且无布局时整块 {@link #EMPTY_PLATE_COLOR} (#313131)，而不是什么都不画；</li>
 *   <li>布局牌先画 {@code layout.backgroundColor} 底板再画烘焙贴图；</li>
 *   <li>JS 样式烘焙失败时只画底板，不回退旧格子渲染。</li>
 * </ul>
 */
public final class RenderCRTSignWall extends BlockEntityRendererMapper<BlockCRTRailwaySign.Entity, RenderCRTSignWall.State> implements IDrawing, IGui {
    private final RenderRailwaySign<BlockCRTRailwaySign.Entity> legacy;
    public RenderCRTSignWall(BlockEntityRenderDispatcher dispatcher) { super(dispatcher); legacy = new RenderRailwaySign<>(dispatcher); }

    /** 上游 RenderCRTRailwaySign#SIGN_Z_OFFSET。 */
    private static final float SIGN_Z_OFFSET = -0.075F;
    /** 上游 RenderCRTRailwaySignWall1#contentOffsetZ。 */
    private static final float CONTENT_OFFSET_Z = 0.36875F;
    /** 上游布局底板 / 统一背景的本地 z 后移量。 */
    private static final float BACKGROUND_Z = 0.003125F;
    /** 上游 CrtRenderLayers.EMPTY_PLATE_COLOR。 */
    private static final int EMPTY_PLATE_COLOR = 0xFF313131;
    /** 上游 RenderCRTRailwaySign#WHITE_TEXTURE。 */
    private static final Identifier WHITE_TEXTURE = Identifier.parse("mtr:textures/block/white.png");
    private static final float CELL_WIDTH = 0.5F;
    private static final float CONTENT_HEIGHT = 0.5F;

    public static final class State extends BlockEntityRenderState {
        public Direction facing;
        public String[] ids;
        public Set<Long> selected;
        public boolean wall;
        public float offset;
        public net.minecraft.resources.Identifier baked;
        public boolean layoutPresent;
        public boolean jsStyle;
        public boolean allEmpty;
        public int layoutBackground = 0xFFFFFFFF;
        public int unifiedBackground = 0xFFFFFFFF;
        public final RenderRailwaySign.RailwaySignRenderState cells = new RenderRailwaySign.RailwaySignRenderState();
    }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(BlockCRTRailwaySign.Entity entity, State state, float delta, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay overlay) {
        super.extractRenderState(entity, state, delta, camera, overlay);
        state.facing = entity.getBlockState().getValue(BlockCRTRailwaySign.FACING);
        state.ids = entity.getSignIds().clone();
        state.selected = Set.copyOf(entity.getSelectedIds());
        BlockCRTRailwaySign sign = (BlockCRTRailwaySign) entity.getBlockState().getBlock();
        state.wall = sign instanceof BlockCRTRailwaySign.Wall;
        state.offset = sign.getXStart()/16F - 0.5F;

        String json = entity.layout();
        CRTSignLayout layout = CRTSignLayout.fromJson(json);
        final boolean marker = RailwaySignToolbar.hasJsStyleMarker(state.ids);
        if (layout == null && marker) {
            // 旧存档用 signIds[0] = crt_js_style_<id> 标记整牌 JS 样式（上游 JSSignConfig）；
            // 合成等价布局交给当前烘焙器，恢复上游 RenderRailwaySignMixin 的效果。
            final CRTSignLayout legacyStyle = CRTSignLayout.createBlank(state.ids.length);
            legacyStyle.jsStyleId = RailwaySignToolbar.styleScriptId(state.ids);
            json = legacyStyle.toJson();
            layout = legacyStyle;
        }
        state.layoutPresent = layout != null;
        state.jsStyle = layout != null && (layout.hasJsStyle() || marker);
        if (layout != null) state.layoutBackground = layout.backgroundColor | ARGB_BLACK;

        state.allEmpty = true;
        int firstBackground = 0;
        for (String id : state.ids) {
            if (id != null && !id.isEmpty()) state.allEmpty = false;
            final var customSign = RenderRailwaySign.getSign(id);
            if (customSign != null && customSign.backgroundColor != 0 && firstBackground == 0) firstBackground = customSign.backgroundColor;
        }
        state.unifiedBackground = (firstBackground != 0 ? firstBackground : 0xFFFFFF) | ARGB_BLACK;
        state.baked = LayoutTexture.get(entity.getBlockPos(), json == null ? "" : json, state.ids.length);
        if (!state.wall && state.baked == null && !(state.layoutPresent && state.jsStyle)) legacy.extractRenderState(entity,state.cells,delta,camera,overlay);
    }

    @Override
    public void submit(State state, PoseStack stack, SubmitNodeCollector collector, CameraRenderState camera) {
        Direction facing = state.facing;
        // 无布局（或布局烘焙失败）的非墙牌沿用 MTR 原版逐格渲染，其底板由 MTR 自己绘制。
        if (!state.wall && state.baked == null && !(state.layoutPresent && state.jsStyle)) {
            legacy.submit(state.cells,stack,collector,camera);
            return;
        }
        StoredMatrixTransformations transform = new StoredMatrixTransformations();
        transform.add(pose -> {
            pose.translate(state.blockPos.getX(), state.blockPos.getY(), state.blockPos.getZ());
            if (state.wall) orient(pose, facing);
            else {
                pose.translate(.5,.53125,.5);
                UtilitiesClient.rotateYDegrees(pose, -facing.toYRot());
                UtilitiesClient.rotateZDegrees(pose, 180);
                pose.translate(state.offset,0,SIGN_Z_OFFSET);
            }
        });
        final float plateWidth = state.ids.length * CELL_WIDTH;
        final float plateHeight = CONTENT_HEIGHT;

        if (state.baked != null) {
            // 上游 drawLayoutPlate：先底板、后内容。
            plate(state, transform, WHITE_TEXTURE, state.layoutBackground, plateWidth, plateHeight);
            RenderTrains.scheduleRender(state.baked, true, RenderTrains.QueuedRenderLayer.LIGHT_TRANSLUCENT, (pose,consumer) -> {
                transform.transform(pose);
                IDrawing.drawTexture(pose.last(),consumer,0,0,plateWidth,plateHeight,0,0,1,1,facing,-1,MAX_LIGHT_GLOWING);
                pose.popPose();
            });
            return;
        }
        if (state.layoutPresent && state.jsStyle) {
            // JS 样式烘焙失败：只画牌面底色，不回退旧格子渲染（与编辑器预览一致）。
            plate(state, transform, WHITE_TEXTURE, state.layoutBackground, plateWidth, plateHeight);
            return;
        }
        if (state.allEmpty && !state.layoutPresent) {
            // 上游 drawEmptySignPlaceholder：整块纯 #313131，而不是什么都不画。
            plate(state, transform, WHITE_TEXTURE, EMPTY_PLATE_COLOR, plateWidth, plateHeight);
            return;
        }
        // 统一背景底板（第一个格子的背景色，无则白底）。
        plate(state, transform, WHITE_TEXTURE, state.unifiedBackground, plateWidth, plateHeight);

        stack.pushPose();
        orient(stack, facing);
        for (int i = 0; i < state.ids.length; i++) {
            if (state.ids[i] == null) continue;
            RenderRailwaySign.drawSign(new MatrixStackWrapper.PoseStack(stack), false, transform, Minecraft.getInstance().font,
                    state.blockPos, state.ids[i], i * CELL_WIDTH, 0, CELL_WIDTH, RenderRailwaySign.getMaxWidth(state.ids, i, false),
                    RenderRailwaySign.getMaxWidth(state.ids, i, true), state.selected, facing, ARGB_BLACK,
                    (texture, x, y, size, flip) -> RenderTrains.scheduleRender(texture, true, RenderTrains.QueuedRenderLayer.LIGHT_TRANSLUCENT, (pose, consumer) -> {
                        transform.transform(pose);
                        IDrawing.drawTexture(pose.last(), consumer, x, y, size, size, flip ? 1 : 0, 0, flip ? 0 : 1, 1, facing, -1, MAX_LIGHT_GLOWING);
                        pose.popPose();
                    }), new TextDrawingCallback.World());
        }
        stack.popPose();
    }

    /** 上游 drawLayoutBackground / drawEmptySignPlaceholder 的 26.3 等价写法。 */
    private static void plate(State state, StoredMatrixTransformations transform, Identifier texture, int color, float width, float height) {
        RenderTrains.scheduleRender(texture, false, RenderTrains.QueuedRenderLayer.LIGHT, (pose, consumer) -> {
            transform.transform(pose);
            pose.translate(0, 0, BACKGROUND_Z);
            IDrawing.drawTexture(pose.last(), consumer, 0, 0, width, height, 0, 0, 1, 1, state.facing, color, MAX_LIGHT_GLOWING);
            pose.popPose();
        });
    }

    private static void orient(PoseStack pose, Direction facing) {
        pose.translate(0.5, 0.75, 0.5);
        UtilitiesClient.rotateYDegrees(pose, -facing.toYRot());
        UtilitiesClient.rotateZDegrees(pose, 180);
        pose.translate(-0.5, 0, CONTENT_OFFSET_Z);
    }
}
