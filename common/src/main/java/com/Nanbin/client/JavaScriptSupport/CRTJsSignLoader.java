package com.Nanbin.client.JavaScriptSupport;

import com.Nanbin.Init;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import mtr.client.CustomResources;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

import javax.imageio.ImageIO;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;

/** Snapshot all resources on reload. Background sign baking never accesses Minecraft or GL. */
public final class CRTJsSignLoader {
    private static final AtomicBoolean REGISTERED = new AtomicBoolean();
    private static final Pattern TEXTURE = Pattern.compile("[\"']([a-z0-9_.-]+:textures/[a-z0-9_./-]+\\.png)[\"']");
    private static volatile Map<String, ScriptSign> scripts = Map.of();
    /** 上游 CustomFontTextureCache 用的 nanbin:font/sourcehansanshwsc_regular.otf，供布局烘焙共用。 */
    private static volatile Font signFont = new Font(Font.SANS_SERIF, Font.PLAIN, 32);

    private CRTJsSignLoader() {}

    public static void register() {
        if (REGISTERED.compareAndSet(false, true)) CustomResources.registerReloadListener(CRTJsSignLoader::reload);
    }

    public static Set<String> ids() { return scripts.keySet(); }

    /** 资源包字体（重载后更新）；布局文字绘制与 JS 脚本共用同一套字形。 */
    public static Font font() { return signFont; }

    public static BufferedImage render(String id, int width, int height, Map<String, Object> data) {
        ScriptSign script = scripts.get(id);
        return script == null ? null : script.render(width, height, data == null ? Map.of() : data);
    }

    public static void reload(ResourceManager manager) {
        Map<String, ScriptSign> next = new LinkedHashMap<>();
        Map<String, BufferedImage> textures = new LinkedHashMap<>();
        Font font = new Font(Font.SANS_SERIF, Font.PLAIN, 32);
        try (var stream = manager.getResourceOrThrow(Init.id("font/sourcehansanshwsc_regular.otf")).open()) {
            font = Font.createFont(Font.TRUETYPE_FONT, stream);
        } catch (Exception e) {
            Init.LOGGER.warn("CRT sign font unavailable, using system fallback", e);
        }
        signFont = font;
        for (String config : new String[]{"js_signs_config.json", "crt_js_signs_config.json"}) {
            for (var resource : manager.getResourceStack(Init.id(config))) {
                try (var reader = new InputStreamReader(resource.open(), StandardCharsets.UTF_8)) {
                    for (JsonElement entry : JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("scripts")) {
                        try {
                            JsonObject value = entry.getAsJsonObject();
                            String id = value.get("id").getAsString();
                            String path = value.get("path").getAsString().replaceFirst("^assets/([^/]+)/", "$1:");
                            if (id.isBlank() || next.size() >= 128) continue;
                            String source;
                            try (var input = manager.getResourceOrThrow(Identifier.parse(path)).open()) {
                                byte[] bytes = input.readNBytes(524289);
                                if (bytes.length > 524288) throw new IOException("Sign script too large");
                                source = new String(bytes, StandardCharsets.UTF_8);
                            }
                            var matcher = TEXTURE.matcher(source);
                            while (matcher.find() && textures.size() < 128) {
                                String key = matcher.group(1);
                                if (textures.containsKey(key)) continue;
                                var image = manager.getResource(Identifier.parse(key));
                                if (image.isPresent()) try (var input = image.get().open()) {
                                    BufferedImage decoded = ImageIO.read(input);
                                    if (decoded != null) textures.put(key, decoded);
                                }
                            }
                            next.put(id, new ScriptSign(id, source, font, Map.copyOf(textures)));
                        } catch (Exception e) {
                            Init.LOGGER.warn("Skipping invalid CRT script entry in {}", config, e);
                        }
                    }
                } catch (Exception e) {
                    Init.LOGGER.warn("Cannot read CRT sign config {}", config, e);
                }
            }
        }
        scripts = Map.copyOf(next);
        Init.LOGGER.info("Loaded CRT sign scripts: {}", scripts.keySet());
    }
}
