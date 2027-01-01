package com.Nanbin.client.Registry;

import com.mojang.blaze3d.vertex.PoseStack;
import mtr.RegistryClient;
import mtr.client.ClientData;
import mtr.client.CustomResources;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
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
import com.Nanbin.Registry.RegBlock.NameContent;
import com.Nanbin.InterfaceClass.PanelEdit;
import com.Nanbin.client.Screen.PanelScreen;

public final class NameClient {
    private NameClient() {}

    public static void init() {
        RegistryClient.registerNetworkReceiver(PanelEdit.OPEN, buf -> {
            var pos = buf.readBlockPos();
            long token = buf.readLong();
            var draft = PanelEdit.decode(buf);
            var client = Minecraft.getInstance();
            client.execute(() -> {
                if (client.level != null && client.level.getBlockEntity(pos) instanceof NameContent.PanelEntity panel)
                    client.setScreenAndShow(new PanelScreen(panel, token, draft));
            });
        });
        for (NameContent.Kind kind : NameContent.Kind.values()) {
            RegistryClient.registerTileEntityRenderer(kind.entity, Renderer::new);
        }
    }

    private static final class State extends BlockEntityRenderState {
        public Direction facing;
        public NameContent.Kind kind;
        public int color;
        public String text;
        public PanelEdit data;
    }

    private static final class Renderer extends BlockEntityRendererMapper<NameContent.PanelEntity, State> {
        public Renderer(BlockEntityRenderDispatcher dispatcher) { super(dispatcher); }
        @Override public State createRenderState() { return new State(); }

        @Override public void extractRenderState(NameContent.PanelEntity entity, State state, float delta, Vec3 eye, ModelFeatureRenderer.CrumblingOverlay overlay) {
            super.extractRenderState(entity, state, delta, eye, overlay);
            state.facing = entity.getBlockState().getValue(NameContent.Panel.FACING);
            state.kind = entity.kind;
            Station station = RailwayData.getStation(ClientData.STATIONS, ClientData.DATA_CACHE, entity.getBlockPos());
            state.data = entity.data;
            String label = entity.data.fields()[0];
            state.text = !label.isBlank() ? label : station == null ? Component.translatable("gui.mtr.untitled").getString() : station.name;
            boolean themed = entity.data.alternate() ^ (entity.kind == NameContent.Kind.CRT2);
            state.color = themed ? 0xFF000000 | (station == null ? 0x146690 : station.color) : entity.kind == NameContent.Kind.ROAD ? 0xFFFFFFFF : 0xFF181818;
            if (!entity.kind.wide()) {
                String number = state.data.fields()[4];
                for (var route : ClientData.ROUTES) {
                    if (state.data.route() != 0 ? state.data.route() != route.id : state.data.platform() == 0 || !route.containsPlatformId(state.data.platform())) continue;
                    state.color = 0xFF000000 | route.color;
                    if (number.isBlank()) number = route.lightRailRouteNumber == null || route.lightRailRouteNumber.isBlank() ? route.name.split("[|/]", 2)[0] : route.lightRailRouteNumber;
                    break;
                }
                if (!number.isBlank()) state.text = number + "  " + state.text;
            }
        }

        @Override public void submit(State state, PoseStack stack, SubmitNodeCollector output, CameraRenderState camera) {
            boolean road = state.kind == NameContent.Kind.ROAD;
            float depth = road ? 1/16F : state.kind.info() ? 2/16F : .6F/16 - .5F;
            float width = road ? 1.85F : state.kind.info() ? 2.7F : .82F;
            float height = state.kind.info() ? 1.4F : .7F;
            String[] fields = state.data.fields();
            for (int i = 0; i < (road || state.kind == NameContent.Kind.DOUBLE ? 2 : 1); i++) {
                Direction facing = i == 0 ? state.facing : state.facing.getOpposite();
                StoredMatrixTransformations transform = new StoredMatrixTransformations();
                transform.add(matrices -> {
                    matrices.translate(.5 + state.blockPos.getX(), .5 + state.blockPos.getY(), .5 + state.blockPos.getZ());
                    UtilitiesClient.rotateYDegrees(matrices, -facing.toYRot());
                    UtilitiesClient.rotateZDegrees(matrices, 180);
                    matrices.translate(0, 0, -depth - .002);
                });
                if (road) {
                    text(state, transform, facing, state.text, 0, -.14F, width, .31F);
                    text(state, transform, facing, fields[1], 0, .09F, width, .15F);
                    text(state, transform, facing, fields[2 + i], -.46F, .25F, .88F, .14F);
                    text(state, transform, facing, fields[3 - i], .46F, .25F, .88F, .14F);
                } else if (state.kind.info()) {
                    Identifier image = Identifier.tryParse(fields[5 + i]);
                    if (image == null || !image.getPath().startsWith("textures/") || !image.getPath().endsWith(".png")
                            || Minecraft.getInstance().getResourceManager().getResource(image).isEmpty()) image = null;
                    var sign = CustomResources.CUSTOM_SIGNS.get(fields[7 + i]);
                    if (image == null && sign != null) image = sign.textureId;
                    if (image != null) draw(state, transform, facing, image, 0, -.32F, 1.76F, 1.76F, -1, i == 0 ? state.data.alternate() : state.data.backFlip());
                    text(state, transform, facing, i == 1 && !fields[1].isBlank() ? fields[1] : state.text, 0, image == null ? 0 : .92F, width, image == null ? height : .45F);
                } else text(state, transform, facing, state.text, 0, 0, width, height);
            }
        }

        private void text(State state, StoredMatrixTransformations transform, Direction facing, String text, float x, float y, float w, float h) {
            if (!text.isBlank()) draw(state, transform, facing, ClientData.DATA_CACHE.getStationName(text, w / h).resourceLocation, x, y, w, h, state.color, false);
        }

        private void draw(State state, StoredMatrixTransformations transform, Direction facing, Identifier texture, float x, float y, float w, float h, int color, boolean flip) {
            RenderTrains.scheduleRender(texture, false, RenderTrains.QueuedRenderLayer.EXTERIOR, (pose, vertices) -> {
                transform.transform(pose);
                IDrawing.drawTexture(pose.last(), vertices, x - w / 2, y - h / 2, w, h, flip ? 1 : 0, 0, flip ? 0 : 1, 1, facing, color, state.lightCoords);
                pose.popPose();
            });
        }
    }
}
