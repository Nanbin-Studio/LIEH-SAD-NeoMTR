package com.Nanbin.client.Registry;

import com.Nanbin.Init;
import mtr.RegistryClient;
import mtr.render.RenderPSDAPGDoor;
import mtr.render.RenderPSDTop;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.vertex.PoseStack;
import mtr.util.UtilitiesClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import com.Nanbin.Registry.RegBlock.CabDoor.DoorContent;
import com.Nanbin.Registry.RegBlock.BlockNumberedDoor;

public final class DoorClient {
    private static final class NumberState extends RenderPSDAPGDoor.PSDAPGDoorRenderState {
        public String number;

        public void extract(DoorContent.DoorEntity entity) {
            var world = entity.getLevel();
            var block = entity.getBlockState();
            number = world != null && half && !side && block.getBlock() instanceof BlockNumberedDoor
                    ? Integer.toString(BlockNumberedDoor.number(world, entity.getBlockPos(), block)) : null;
        }

        public void draw(PoseStack stack, SubmitNodeCollector collector) {
            if (number == null) return;
            stack.pushPose();
            stack.translate(.5, .075, .5);
            UtilitiesClient.rotateYDegrees(stack, -facing.toYRot());
            stack.translate(open, 0, -.245);
            UtilitiesClient.rotateZDegrees(stack, 180);
            stack.scale(.013f, .013f, .013f);
            collector.submitText(stack, -Minecraft.getInstance().font.width(number) / 2f, -4, Component.literal(number).getVisualOrderText(), false, Font.DisplayMode.NORMAL, lightCoords, 0xffffffff, 0xcc101010, 0);
            stack.popPose();
        }
    }

    public static void init() {
        RegistryClient.registerTileEntityRenderer(DoorContent.TOP_TYPE, RenderPSDTop::new);
        register(DoorContent.APG1, 1);
        register(DoorContent.APG2, 2);
        register(DoorContent.PSD, 1);
    }

    private static void register(DoorContent.Family family, int version) {
        RegistryClient.registerTileEntityRenderer(family.type, dispatcher -> new RenderPSDAPGDoor<DoorContent.DoorEntity>(dispatcher, family.apg ? 2 : 0) {
            @Override public NumberState createRenderState() { return new NumberState(); }

            @Override public void extractRenderState(DoorContent.DoorEntity entity, PSDAPGDoorRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay overlay) {
                super.extractRenderState(entity, state, partialTicks, cameraPosition, overlay);
                ((NumberState) state).extract(entity);
            }

            @Override public void submit(PSDAPGDoorRenderState state, PoseStack stack, SubmitNodeCollector collector, CameraRenderState camera) {
                super.submit(state, stack, collector, camera);
                ((NumberState) state).draw(stack, collector);
            }

            @Override protected boolean isAPGGlass(net.minecraft.world.level.block.Block block) {
                return block instanceof DoorContent.LowGlass || super.isAPGGlass(block);
            }

            @Override protected Identifier texture(String path) {
                String name = path.substring(path.lastIndexOf('/') + 1);
                if (name.startsWith("psd_door_")) return Init.id("textures/block/crt_" + name);
                if (name.startsWith("apg_door_light_") || name.startsWith("light_")) {
                    return Init.id("textures/block/crt_door_light_" + (name.endsWith("_on.png") ? "green" : "off") + ".png");
                }
                if (name.startsWith("apg_door_")) {
                    int style = version == 1 && name.contains("top_") ? 2 : version;
                    return Init.id("textures/block/crt_apg_door_" + style + "_" + name.substring(9));
                }
                return super.texture(path);
            }
        });
    }
}
