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
import top.mcmtr.core.data.Catenary;
import top.mcmtr.core.data.OffsetPosition;
import top.mcmtr.core.data.Position;
import top.mcmtr.core.operation.MSDResetDataRequest;
import top.mcmtr.mod.blocks.BlockCatenaryWithModel;
import top.mcmtr.mod.client.MSDMinecraftClientData;
import top.mcmtr.mod.packet.MSDNetworking;
import top.mcmtr.mod.packet.MSDPacketResetData;
import top.mcmtr.mod.packet.MSDPacketUpdateModel;

public final class CatenaryWithModelScreen extends Screen implements IGui {
    private final WidgetBetterTextField textFieldTranslateX;
    private final WidgetBetterTextField textFieldTranslateY;
    private final WidgetBetterTextField textFieldTranslateZ;
    private final WidgetBetterTextField textFieldRotateY;

    private static final Component MODEL_TRANSLATION_TEXT = Text.translatable("gui.mtr.model_translation");
    private static final Component MODEL_ROTATION_TEXT = Text.translatable("gui.mtr.model_rotation");
    private static final Component X_TEXT = Text.literal("X");
    private static final Component Y_TEXT = Text.literal("Y");
    private static final Component Z_TEXT = Text.literal("Z");
    private static final int MAX_NUMBER_TEXT_LENGTH = 10;

    private final BlockPos blockPos;
    private final BlockCatenaryWithModel.BlockCatenaryWithModelEntity blockEntity;
    private final boolean isConnected;
    private final int xStart;
    private final double offsetXDefault;
    private final double offsetYDefault;
    private final double offsetZDefault;
    private final double rotationYDefault;

    public CatenaryWithModelScreen(BlockPos blockPos, boolean isConnected) {
        super(Text.literal(""));
        final ClientLevel world = Minecraft.getInstance().level;
        if (world != null && world.getBlockEntity(blockPos) instanceof BlockCatenaryWithModel.BlockCatenaryWithModelEntity) {
            this.blockPos = blockPos;
            this.isConnected = isConnected;
            this.blockEntity = (BlockCatenaryWithModel.BlockCatenaryWithModelEntity) world.getBlockEntity(blockPos);
            this.offsetXDefault = blockEntity.getOffsetPosition().getX();
            this.offsetYDefault = blockEntity.getOffsetPosition().getY();
            this.offsetZDefault = blockEntity.getOffsetPosition().getZ();
            this.rotationYDefault = blockEntity.getRotation().getY();
            this.textFieldTranslateX = new WidgetBetterTextField("[^\\d.-]", null, MAX_NUMBER_TEXT_LENGTH);
            this.textFieldTranslateX.setResponder(text -> updateClient());
            this.textFieldTranslateY = new WidgetBetterTextField("[^\\d.-]", null, MAX_NUMBER_TEXT_LENGTH);
            this.textFieldTranslateY.setResponder(text -> updateClient());
            this.textFieldTranslateZ = new WidgetBetterTextField("[^\\d.-]", null, MAX_NUMBER_TEXT_LENGTH);
            this.textFieldTranslateZ.setResponder(text -> updateClient());
            this.textFieldRotateY = new WidgetBetterTextField("[^\\d.]", null, MAX_NUMBER_TEXT_LENGTH);
            this.textFieldRotateY.setResponder(text -> updateClient());
            this.xStart = Math.max(font.width(X_TEXT), Math.max(font.width(Y_TEXT), font.width(Z_TEXT)));
        } else {
            this.blockPos = null;
            this.blockEntity = null;
            this.xStart = 0;
            this.textFieldTranslateX = null;
            this.textFieldTranslateY = null;
            this.textFieldTranslateZ = null;
            this.textFieldRotateY = null;
            this.offsetXDefault = 0;
            this.offsetYDefault = 0;
            this.offsetZDefault = 0;
            this.rotationYDefault = 0;
            this.isConnected = false;
        }
    }

    @Override
    protected void init() {
        super.init();
        if (blockEntity != null) {
            IDrawing.setPositionAndWidth(textFieldTranslateX, SQUARE_SIZE + xStart + TEXT_PADDING, SQUARE_SIZE * 3 + TEXT_FIELD_PADDING / 2, SQUARE_SIZE * 4);
            IDrawing.setPositionAndWidth(textFieldTranslateY, SQUARE_SIZE + xStart + TEXT_PADDING, SQUARE_SIZE * 4 + TEXT_FIELD_PADDING * 3 / 2, SQUARE_SIZE * 4);
            IDrawing.setPositionAndWidth(textFieldTranslateZ, SQUARE_SIZE + xStart + TEXT_PADDING, SQUARE_SIZE * 5 + TEXT_FIELD_PADDING * 5 / 2, SQUARE_SIZE * 4);
            IDrawing.setPositionAndWidth(textFieldRotateY, width / 2 + xStart + TEXT_PADDING, SQUARE_SIZE * 3 + TEXT_FIELD_PADDING * 3 / 2, SQUARE_SIZE * 4);

            textFieldTranslateX.setValue(String.valueOf(offsetXDefault));
            textFieldTranslateY.setValue(String.valueOf(offsetYDefault));
            textFieldTranslateZ.setValue(String.valueOf(offsetZDefault));
            textFieldRotateY.setValue(String.valueOf(rotationYDefault));

            addRenderableWidget(textFieldTranslateX);
            addRenderableWidget(textFieldTranslateY);
            addRenderableWidget(textFieldTranslateZ);
            addRenderableWidget(textFieldRotateY);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        if (blockEntity != null) {
            super.extractRenderState(guiGraphics, mouseX, mouseY, delta);
            guiGraphics.text(font, MODEL_TRANSLATION_TEXT, SQUARE_SIZE, SQUARE_SIZE * 2 + TEXT_PADDING, ARGB_WHITE);
            guiGraphics.text(font, X_TEXT, SQUARE_SIZE, SQUARE_SIZE * 3 + TEXT_FIELD_PADDING / 2 + TEXT_PADDING, ARGB_WHITE);
            guiGraphics.text(font, Y_TEXT, SQUARE_SIZE, SQUARE_SIZE * 4 + TEXT_FIELD_PADDING * 3 / 2 + TEXT_PADDING, ARGB_WHITE);
            guiGraphics.text(font, Z_TEXT, SQUARE_SIZE, SQUARE_SIZE * 5 + TEXT_FIELD_PADDING * 5 / 2 + TEXT_PADDING, ARGB_WHITE);
            guiGraphics.text(font, MODEL_ROTATION_TEXT, width / 2, SQUARE_SIZE * 2 + TEXT_PADDING, ARGB_WHITE);
            guiGraphics.text(font, Y_TEXT, width / 2, SQUARE_SIZE * 3 + TEXT_FIELD_PADDING / 2 + TEXT_PADDING, ARGB_WHITE);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        if (blockEntity != null) {
            super.onClose();
            final OffsetPosition offsetPosition = new OffsetPosition(parse(textFieldTranslateX.getValue(), -1.0, 1.0), parse(textFieldTranslateY.getValue(), -1.0, 1.0), parse(textFieldTranslateZ.getValue(), -1.0, 1.0));
            final OffsetPosition rotationPosition = new OffsetPosition(0, parse(textFieldRotateY.getValue(), 0, 360.0), 0);
            final Position position = new Position(blockPos.getX(), blockPos.getY(), blockPos.getZ());
            MSDNetworking.sendPacketToServer(new MSDPacketUpdateModel(this.blockPos, offsetPosition, rotationPosition));
            MSDNetworking.sendPacketToServer(new MSDPacketResetData(new MSDResetDataRequest(MSDMinecraftClientData.getInstance()).addCatenaryNodePosition(position).addOffsetPosition(offsetPosition)));
        }
    }

    private void updateClient() {
        final OffsetPosition offsetPosition = new OffsetPosition(parse(textFieldTranslateX.getValue(), -1.0, 1.0), parse(textFieldTranslateY.getValue(), -1.0, 1.0), parse(textFieldTranslateZ.getValue(), -1.0, 1.0));
        final OffsetPosition rotationPosition = new OffsetPosition(0, parse(textFieldRotateY.getValue(), 0, 360.0), 0);
        this.blockEntity.setOffsetPosition(offsetPosition, rotationPosition);
        if (isConnected) {
            final MSDMinecraftClientData clientData = MSDMinecraftClientData.getInstance();
            final Position position = new Position(blockPos.getX(), blockPos.getY(), blockPos.getZ());
            clientData.positionsToCatenary.get(position).forEach((endPosition, catenary) -> {
                clientData.catenaries.remove(catenary);
                clientData.catenaries.add(Catenary.copy(catenary,
                        position.equals(catenary.getPosition1()) ? offsetPosition : catenary.getOffsetPositionStart(),
                        position.equals(catenary.getPosition2()) ? offsetPosition : catenary.getOffsetPositionEnd()));
            });
            clientData.sync();
        }
    }

    private static double parse(String text, double mixValue, double maxValue) {
        try {
            final double number = Double.parseDouble(text);
            return number < mixValue ? mixValue : Math.min(number, maxValue);
        } catch (Exception ignored) {
            return 0;
        }
    }
}
