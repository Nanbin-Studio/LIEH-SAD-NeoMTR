package com.Nanbin.sign;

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
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Set;

/** Each wall panel carries two independently editable half-block cells. */
final class WallRenderer extends BlockEntityRendererMapper<CrtSign.Entity, WallRenderer.State> implements IDrawing, IGui {
    WallRenderer(BlockEntityRenderDispatcher dispatcher) { super(dispatcher); }

    static final class State extends BlockEntityRenderState {
        Direction facing;
        String[] ids;
        Set<Long> selected;
    }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(CrtSign.Entity entity, State state, float delta, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay overlay) {
        super.extractRenderState(entity, state, delta, camera, overlay);
        state.facing = entity.getBlockState().getValue(CrtSign.FACING);
        state.ids = entity.getSignIds().clone();
        state.selected = Set.copyOf(entity.getSelectedIds());
    }

    @Override
    public void submit(State state, PoseStack stack, SubmitNodeCollector collector, CameraRenderState camera) {
        Direction facing = state.facing;
        StoredMatrixTransformations transform = new StoredMatrixTransformations();
        transform.add(pose -> {
            pose.translate(state.blockPos.getX(), state.blockPos.getY(), state.blockPos.getZ());
            orient(pose, facing);
        });
        stack.pushPose();
        orient(stack, facing);
        for (int i = 0; i < state.ids.length; i++) {
            if (state.ids[i] == null) continue;
            RenderRailwaySign.drawSign(new MatrixStackWrapper.PoseStack(stack), false, transform, Minecraft.getInstance().font,
                    state.blockPos, state.ids[i], i * 0.5F, 0, 0.5F, RenderRailwaySign.getMaxWidth(state.ids, i, false),
                    RenderRailwaySign.getMaxWidth(state.ids, i, true), state.selected, facing, ARGB_BLACK,
                    (texture, x, y, size, flip) -> RenderTrains.scheduleRender(texture, true, RenderTrains.QueuedRenderLayer.LIGHT_TRANSLUCENT, (pose, consumer) -> {
                        transform.transform(pose);
                        IDrawing.drawTexture(pose.last(), consumer, x, y, size, size, flip ? 1 : 0, 0, flip ? 0 : 1, 1, facing, -1, MAX_LIGHT_GLOWING);
                        pose.popPose();
                    }), new TextDrawingCallback.World());
        }
        stack.popPose();
    }

    private static void orient(PoseStack pose, Direction facing) {
        pose.translate(0.5, 0.75, 0.5);
        UtilitiesClient.rotateYDegrees(pose, -facing.toYRot());
        UtilitiesClient.rotateZDegrees(pose, 180);
        pose.translate(-0.5, 0, 0.375 - 0.002);
    }
}
