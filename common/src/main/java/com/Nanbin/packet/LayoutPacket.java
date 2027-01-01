package com.Nanbin.packet;

import com.Nanbin.Init;
import com.google.gson.JsonParser;
import mtr.Registry;
import net.minecraft.resources.Identifier;
import com.Nanbin.Registry.RegBlock.BlockCRTRailwaySign;

/** Only ship data, never executable script source. Keep the dedicated server independent of client fonts. */
public final class LayoutPacket {
    public static final Identifier UPDATE = Init.id("update_sign_layout");
    public static final int MAX = 16384;

    public static void register() {
        Registry.registerNetworkReceiver(UPDATE, (server, player, buf) -> {
            if (buf.readableBytes() < 9 || buf.readableBytes() > 3 * MAX + 12) return;
            try {
                var pos = buf.readBlockPos();
                String json = buf.readUtf(MAX);
                if (buf.isReadable()) return;
                server.execute(() -> {
                    if (!player.isAlive() || !player.mayBuild() || player.isSpectator() || !player.isHolding(mtr.Items.BRUSH.get())
                            || player.distanceToSqr(pos.getX()+.5, pos.getY()+.5, pos.getZ()+.5) > 81
                            || !player.mayInteract(player.level(), pos) || !player.level().hasChunkAt(pos)) return;
                    if (player.level().getBlockEntity(pos) instanceof BlockCRTRailwaySign.Entity entity && valid(json)) entity.saveLayout(json);
                });
            } catch (RuntimeException ignored) { /* truncated input */ }
        });
    }

    public static boolean valid(String json) {
        if (json.isEmpty()) return true; // return to legacy MTR cells
        if (json.length() > MAX) return false;
        try {
            var root = JsonParser.parseString(json).getAsJsonObject();
            var sign = root.has("sign") ? root.getAsJsonObject("sign") : root;
            var rows = sign.getAsJsonArray("rows");
            if (rows == null || rows.size() < 1 || rows.size() > 8) return false;
            int count = 0;
            for (var row : rows) {
                var elements = row.getAsJsonObject().getAsJsonArray("elements");
                if (elements == null || (count += elements.size()) > 96) return false;
                for (var element : elements) if (!element.isJsonObject()) return false;
            }
            return true;
        } catch (RuntimeException ignored) { return false; }
    }
}
