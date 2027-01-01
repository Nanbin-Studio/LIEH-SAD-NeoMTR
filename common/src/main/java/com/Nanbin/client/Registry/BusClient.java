package com.Nanbin.client.Registry;

import io.netty.buffer.Unpooled;
import mtr.RegistryClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import com.Nanbin.Registry.RegBlock.BusContent;

public final class BusClient {
    private BusClient() {}

    public static void init() {
        RegistryClient.registerNetworkReceiver(BusContent.OPEN, buf -> {
            if (buf.readableBytes() != 24) return;
            BlockPos pos = buf.readBlockPos();
            long token = buf.readLong();
            boolean fixed = buf.readInt() == 1;
            int amount = buf.readInt();
            Minecraft client = Minecraft.getInstance();
            client.execute(() -> {
                if (client.level != null) client.setScreenAndShow(new Editor(pos, token, fixed, amount));
            });
        });
    }

    private static final class Editor extends Screen {
        private final BlockPos pos;
        private final long token;
        private boolean fixed;
        private int amount;

        public Editor(BlockPos pos, long token, boolean fixed, int amount) {
            super(Component.translatable("gui.nanbin.ticket_processer"));
            this.pos = pos;
            this.token = token;
            this.fixed = fixed;
            this.amount = amount;
        }

        private Component modeLabel() {
            return Component.translatable("gui.nanbin.ticket_processer." + (fixed ? "fixed" : "two_tap"));
        }

        @Override protected void init() {
            int x = width / 2 - 90, y = height / 2 - 32;
            EditBox field = new EditBox(font, x, y + 26, 180, 20, title);
            field.setMaxLength(6);
            field.setValue(Integer.toString(amount));
            field.setEditable(fixed);
            Button save = Button.builder(Component.translatable("gui.done"), button -> {
                FriendlyByteBuf packet = new FriendlyByteBuf(Unpooled.buffer());
                packet.writeBlockPos(pos);
                packet.writeLong(token);
                packet.writeInt(fixed ? 1 : 0);
                packet.writeInt(amount);
                RegistryClient.sendToServer(BusContent.UPDATE, packet);
                onClose();
            }).bounds(x, y + 62, 180, 20).build();
            field.setResponder(text -> {
                int value = text.matches("[0-9]{1,6}") ? Integer.parseInt(text) : 0;
                if (value > 0) amount = value;
                save.active = !fixed || value > 0;
            });
            addRenderableWidget(Button.builder(modeLabel(), button -> {
                fixed = !fixed;
                button.setMessage(modeLabel());
                field.setEditable(fixed);
                field.setValue(Integer.toString(amount));
                save.active = true;
            }).bounds(x, y, 180, 20).build());
            addRenderableWidget(field);
            addRenderableWidget(save);
        }

        @Override public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            super.extractRenderState(graphics, mouseX, mouseY, partialTick);
            graphics.centeredText(font, title, width / 2, height / 2 - 49, 0xFFFFFFFF);
            if (!fixed) graphics.centeredText(font, Component.translatable("gui.nanbin.ticket_processer.two_tap.disabled"),
                    width / 2, height / 2 + 17, 0xFFAAAAAA);
        }

        @Override public boolean isPauseScreen() { return false; }
    }
}
