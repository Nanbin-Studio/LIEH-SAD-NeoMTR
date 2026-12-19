package com.Nanbin.name;

import com.mojang.blaze3d.vertex.PoseStack;
import mtr.RegistryClient;
import mtr.client.ClientData;
import mtr.client.IDrawing;
import mtr.data.RailwayData;
import mtr.data.Station;
import mtr.mappings.BlockEntityRendererMapper;
import mtr.render.RenderTrains;
import mtr.render.StoredMatrixTransformations;
import mtr.util.UtilitiesClient;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

public final class NameClient {
    private NameClient() {}

    public static void init() {
        for (NameContent.Kind kind : NameContent.Kind.values()) {
            RegistryClient.registerTileEntityRenderer(kind.entity, Renderer::new);
        }
    }

    private static final class State extends BlockEntityRenderState {
        Direction facing;
        NameContent.Kind kind;
        int color;
        String text;
    }

    private static final class Renderer extends BlockEntityRendererMapper<NameContent.PanelEntity, State> {
        Renderer(BlockEntityRenderDispatcher dispatcher) { super(dispatcher); }
        @Override public State createRenderState() { return new State(); }

        @Override public void extractRenderState(NameContent.PanelEntity entity, State state, float delta, Vec3 eye, ModelFeatureRenderer.CrumblingOverlay overlay) {
            super.extractRenderState(entity, state, delta, eye, overlay);
            state.facing = entity.getBlockState().getValue(NameContent.Panel.FACING);
            state.kind = entity.kind;
            Station station = RailwayData.getStation(ClientData.STATIONS, ClientData.DATA_CACHE, entity.getBlockPos());
            state.text = !entity.label.isBlank() ? entity.label : station == null ? Component.translatable("gui.mtr.untitled").getString() : station.name;
            boolean themed = entity.alternate ^ (entity.kind == NameContent.Kind.CRT2);
            state.color = themed ? 0xFF000000 | (station == null ? 0x146690 : station.color) : entity.kind == NameContent.Kind.ROAD ? 0xFFFFFFFF : 0xFF181818;
        }

        @Override public void submit(State state, PoseStack stack, SubmitNodeCollector output, CameraRenderState camera) {
            boolean road = state.kind == NameContent.Kind.ROAD;
            float depth = road ? 1/16F : state.kind.info() ? 2/16F : .6F/16 - .5F;
            float width = road ? 1.85F : state.kind.info() ? 2.7F : .82F;
            float height = state.kind.info() ? 1.4F : .7F;
            var texture = ClientData.DATA_CACHE.getStationName(state.text, width / height).resourceLocation;
            for (int i = 0; i < (road || state.kind == NameContent.Kind.DOUBLE ? 2 : 1); i++) {
                Direction facing = i == 0 ? state.facing : state.facing.getOpposite();
                StoredMatrixTransformations transform = new StoredMatrixTransformations();
                transform.add(matrices -> {
                    matrices.translate(.5 + state.blockPos.getX(), .5 + state.blockPos.getY(), .5 + state.blockPos.getZ());
                    UtilitiesClient.rotateYDegrees(matrices, -facing.toYRot());
                    UtilitiesClient.rotateZDegrees(matrices, 180);
                    matrices.translate(0, 0, -depth - .002);
                });
                RenderTrains.scheduleRender(texture, false, RenderTrains.QueuedRenderLayer.EXTERIOR, (pose, vertices) -> {
                    transform.transform(pose);
                    IDrawing.drawTexture(pose.last(), vertices, -width / 2, -height / 2, width, height, 0, 0, 1, 1, facing, state.color, state.lightCoords);
                    pose.popPose();
                });
            }
        }
    }
}
