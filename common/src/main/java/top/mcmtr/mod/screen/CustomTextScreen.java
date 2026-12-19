package top.mcmtr.mod.screen;

import mtr.client.IDrawing;
import mtr.data.IGui;
import mtr.mappings.Text;
import mtr.screen.WidgetBetterTextField;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import top.mcmtr.mod.blocks.BlockCustomTextBase;
import top.mcmtr.mod.packet.MSDNetworking;
import top.mcmtr.mod.packet.MSDPacketUpdateCustomText;

public class CustomTextScreen extends Screen implements IGui {
    private final BlockPos blockPos;
    private final String[] messages;
    private final WidgetBetterTextField[] textFieldMessages;
    private final int maxArrivals;
    private final Component messageText = Text.translatable("gui.msd.custom_text");
    private static final int MAX_MESSAGE_LENGTH = 2048;

    public CustomTextScreen(BlockPos blockPos, int maxArrivals) {
        super(Text.literal(""));
        this.blockPos = blockPos;
        this.maxArrivals = maxArrivals;
        this.messages = new String[maxArrivals];
        for (int i = 0; i < maxArrivals; i++) {
            messages[i] = "";
        }
        final ClientLevel clientWorld = Minecraft.getInstance().level;
        if (clientWorld != null) {
            final BlockEntity blockEntity = clientWorld.getBlockEntity(blockPos);
            if (blockEntity instanceof BlockCustomTextBase.BlockCustomTextEntity) {
                for (int i = 0; i < maxArrivals; i++) {
                    messages[i] = ((BlockCustomTextBase.BlockCustomTextEntity) blockEntity).getMessage(i);
                }
            }
        }
        this.textFieldMessages = new WidgetBetterTextField[maxArrivals];
        for (int i = 0; i < maxArrivals; i++) {
            textFieldMessages[i] = new WidgetBetterTextField("", MAX_MESSAGE_LENGTH);
        }
    }

    @Override
    protected void init() {
        super.init();
        for (int i = 0; i < maxArrivals; i++) {
            final int y = SQUARE_SIZE * (i + 2);
            final WidgetBetterTextField textFieldMessage = textFieldMessages[i];
            IDrawing.setPositionAndWidth(textFieldMessage, SQUARE_SIZE + TEXT_FIELD_PADDING / 2, y, width - SQUARE_SIZE);
            textFieldMessage.setValue(messages[i]);
            addRenderableWidget(textFieldMessage);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        super.extractBackground(guiGraphics, mouseX, mouseY, delta);
        guiGraphics.text(font, messageText, SQUARE_SIZE, SQUARE_SIZE, ARGB_WHITE);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        for (int i = 0; i < maxArrivals; i++) {
            messages[i] = textFieldMessages[i].getValue();
            MSDNetworking.sendPacketToServer(new MSDPacketUpdateCustomText(blockPos, messages));
        }
        super.onClose();
    }
}
