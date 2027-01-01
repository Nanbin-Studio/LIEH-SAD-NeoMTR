package com.Nanbin.client.Registry;

import com.Nanbin.Init;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import mtr.RegistryClient;
import mtr.client.CustomResources;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import com.Nanbin.Registry.RegBlock.SignContent;
import com.Nanbin.client.CRTRailwaySignEditor.render.LayoutTexture;
import com.Nanbin.client.Render.RenderCRTSignWall;

public final class SignClient {
    private SignClient() {}

    public static void init() {
        com.Nanbin.client.JavaScriptSupport.CRTJsSignLoader.register();
        SignContent.TYPES.forEach((key, type) -> RegistryClient.registerTileEntityRenderer(type, RenderCRTSignWall::new));
        CustomResources.registerReloadListener(manager -> {
            LayoutTexture.clear();
            load(manager, "signs.json");
            load(manager, "crt_signs.json");
        });
    }

    private static void load(ResourceManager manager, String path) {
        for (var resource : manager.getResourceStack(Init.id(path))) {
            try (var reader = new InputStreamReader(resource.open(), StandardCharsets.UTF_8)) {
                for (JsonElement entry : JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("signs")) {
                    try {
                        JsonObject sign = entry.getAsJsonObject();
                        String id = sign.get("id").getAsString();
                        String texture = sign.get("textureResource").getAsString();
                        Identifier location = Identifier.parse(texture.endsWith(".png") ? texture : texture + ".png");
                        if (id.isBlank() || manager.getResource(location).isEmpty()) continue;
                        String text = sign.has("customText") ? sign.get("customText").getAsString() : "";
                        int background = sign.has("backgroundColor") ? Integer.parseUnsignedInt(sign.get("backgroundColor").getAsString().replace("#", "").replace("0x", ""), 16) : 0;
                        CustomResources.CUSTOM_SIGNS.put(id, new CustomResources.CustomSign(location, flag(sign, "flipTexture"), text, flag(sign, "flipCustomText"), flag(sign, "small"), background));
                    } catch (RuntimeException e) {
                        Init.LOGGER.warn("Invalid CRT sign in {}: {}", path, e.getMessage());
                    }
                }
            } catch (Exception e) {
                Init.LOGGER.warn("Failed to load CRT signs: {}", path, e);
            }
        }
    }

    private static boolean flag(JsonObject sign, String key) {
        return sign.has(key) && sign.get(key).getAsBoolean();
    }
}
