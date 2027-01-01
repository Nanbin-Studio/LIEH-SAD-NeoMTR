package com.Nanbin.InterfaceClass;

import com.Nanbin.Init;
import io.netty.buffer.Unpooled;
import mtr.Items;
import mtr.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.UUID;
import com.Nanbin.Registry.RegBlock.NameContent;

public record PanelEdit(String[] fields, long platform, long route, boolean alternate, boolean backFlip) {
    public static final Identifier OPEN = Init.id("open_panel");
    public static final Identifier SAVE = Init.id("save_panel");
    public static final String[] KEYS = {"roadNameText1", "roadNameText2", "roadNameText3", "roadNameText4", "routeNumber",
            "url", "url_back", "crt_sign_ids_0_0", "crt_sign_ids_back_0_0"};
    public static final int LIMIT = 128;
    public static final PanelEdit EMPTY = new PanelEdit(new String[]{"", "", "", "", "", "", "", "", ""}, 0, 0, false, false);

    public static PanelEdit read(ValueInput in) {
        String[] fields = new String[KEYS.length];
        for (int i = 0; i < fields.length; i++) {
            String text = in.getStringOr(KEYS[i], "");
            fields[i] = text.substring(0, Math.min(text.length(), LIMIT));
        }
        return new PanelEdit(fields, in.getLongOr("platform_id", 0), in.getLongOr("nanbin_route", 0),
                in.getBooleanOr("crt_flip", false), in.getBooleanOr("crt_flip_back", false));
    }

    public void save(ValueOutput out) {
        for (int i = 0; i < fields.length; i++) out.putString(KEYS[i], fields[i]);
        out.putLong("platform_id", platform);
        out.putLong("nanbin_route", route);
        out.putBoolean("crt_flip", alternate);
        out.putBoolean("crt_flip_back", backFlip);
    }

    public FriendlyByteBuf encode(BlockPos pos, long token) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeBlockPos(pos);
        buf.writeLong(token);
        for (String field : fields) buf.writeUtf(field, LIMIT);
        buf.writeLong(platform);
        buf.writeLong(route);
        buf.writeBoolean(alternate);
        buf.writeBoolean(backFlip);
        return buf;
    }

    public static PanelEdit decode(FriendlyByteBuf buf) {
        String[] fields = new String[KEYS.length];
        for (int i = 0; i < fields.length; i++) fields[i] = buf.readUtf(LIMIT);
        return new PanelEdit(fields, buf.readLong(), buf.readLong(), buf.readBoolean(), buf.readBoolean());
    }

    private static boolean allowed(ServerPlayer player, BlockPos pos) {
        return player.isAlive() && !player.isSpectator() && player.mayBuild() && player.isHolding(Items.BRUSH.get())
                && player.distanceToSqr(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5) <= 64
                && player.mayInteract(player.level(), pos);
    }

    public static void open(NameContent.PanelEntity panel, ServerPlayer player) {
        if (!allowed(player, panel.getBlockPos())) return;
        panel.editor = player.getUUID();
        panel.token = UUID.randomUUID().getLeastSignificantBits();
        panel.expires = player.level().getGameTime() + 6000;
        Registry.sendToPlayer(player, OPEN, panel.data.encode(panel.getBlockPos(), panel.token));
    }

    public static void register() {
        Registry.registerNetworkPacket(OPEN);
        Registry.registerNetworkReceiver(SAVE, (server, player, buf) -> {
            if (buf.readableBytes() < 43 || buf.readableBytes() > 4096) return;
            BlockPos pos = buf.readBlockPos();
            long token = buf.readLong();
            PanelEdit draft;
            try { draft = decode(buf); } catch (RuntimeException malformed) { return; }
            if (buf.isReadable()) return;
            for (String field : draft.fields) if (field.chars().anyMatch(Character::isISOControl)) return;
            server.execute(() -> {
                if (!allowed(player, pos) || !(player.level().getBlockEntity(pos) instanceof NameContent.PanelEntity panel)) return;
                if (!player.getUUID().equals(panel.editor) || panel.token != token || player.level().getGameTime() > panel.expires) return;
                panel.editor = null;
                panel.data = draft;
                panel.setChanged();
                panel.syncData();
            });
        });
    }
}
