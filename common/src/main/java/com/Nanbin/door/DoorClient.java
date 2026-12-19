package com.Nanbin.door;

import com.Nanbin.Init;
import mtr.RegistryClient;
import mtr.render.RenderPSDAPGDoor;
import mtr.render.RenderPSDTop;
import net.minecraft.resources.Identifier;

public final class DoorClient {
    public static void init() {
        RegistryClient.registerTileEntityRenderer(DoorContent.TOP_TYPE, RenderPSDTop::new);
        register(DoorContent.APG1, 1);
        register(DoorContent.APG2, 2);
        register(DoorContent.PSD, 1);
    }

    private static void register(DoorContent.Family family, int version) {
        RegistryClient.registerTileEntityRenderer(family.type, dispatcher -> new RenderPSDAPGDoor<DoorContent.DoorEntity>(dispatcher, family.apg ? 2 : 0) {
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
