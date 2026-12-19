package top.mcmtr.mod.screen;

import mtr.client.IDrawing;
import mtr.data.IGui;
import mtr.mappings.Text;
import mtr.screen.WidgetShorterSlider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import top.mcmtr.core.data.Catenary;
import top.mcmtr.core.data.OffsetPosition;
import top.mcmtr.core.data.Position;
import top.mcmtr.core.operation.MSDResetDataRequest;
import top.mcmtr.mod.blocks.BlockCatenaryNode;
import top.mcmtr.mod.client.MSDMinecraftClientData;
import top.mcmtr.mod.packet.MSDNetworking;
import top.mcmtr.mod.packet.MSDPacketResetData;
import top.mcmtr.mod.packet.MSDPacketUpdateCatenaryNode;

public class CatenaryScreen extends Screen implements IGui {
    private boolean needUpdate;
    private final boolean isConnected;
    private final BlockPos blockPos;
    private final OffsetPosition offsetPosition;
    private final WidgetShorterSlider sliderPositionX;
    private final WidgetShorterSlider sliderPositionY;
    private final WidgetShorterSlider sliderPositionZ;
    private static final int BUTTON_WIDTH = 60;
    private static final int BUTTON_HEIGHT = TEXT_HEIGHT + TEXT_PADDING;

    public CatenaryScreen(boolean isConnected, BlockPos blockPos) {
        super(Text.literal(""));
        this.needUpdate = false;
        this.isConnected = isConnected;
        this.blockPos = blockPos;
        this.offsetPosition = new OffsetPosition(0, 0, 0);
        final ClientLevel world = Minecraft.getInstance().level;
        if (world != null) {
            final BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof BlockCatenaryNode.BlockCatenaryNodeEntity) {
                final OffsetPosition temp = ((BlockCatenaryNode.BlockCatenaryNodeEntity) blockEntity).getOffsetPosition();
                this.offsetPosition.setX(temp.getX());
                this.offsetPosition.setY(temp.getY());
                this.offsetPosition.setZ(temp.getZ());
            }
        }
        this.sliderPositionX = new WidgetShorterSlider(0, 0, 16, num -> String.format("%d", num - 8), value -> updateMinecraftClientData());
        this.sliderPositionY = new WidgetShorterSlider(0, 0, 16, num -> String.format("%d", num - 8), value -> updateMinecraftClientData());
        this.sliderPositionZ = new WidgetShorterSlider(0, 0, 16, num -> String.format("%d", num - 8), value -> updateMinecraftClientData());
    }

    @Override
    protected void init() {
        super.init();
        int i = 1;
        IDrawing.setPositionAndWidth(sliderPositionX, width - (SQUARE_SIZE * 10) - BUTTON_WIDTH, (SQUARE_SIZE + TEXT_FIELD_PADDING) * (i++) + SQUARE_SIZE, BUTTON_WIDTH - TEXT_PADDING - font.width("-8") + (SQUARE_SIZE * 9));
        IDrawing.setPositionAndWidth(sliderPositionY, width - (SQUARE_SIZE * 10) - BUTTON_WIDTH, (SQUARE_SIZE + TEXT_FIELD_PADDING) * (i++) + SQUARE_SIZE, BUTTON_WIDTH - TEXT_PADDING - font.width("-8") + (SQUARE_SIZE * 9));
        IDrawing.setPositionAndWidth(sliderPositionZ, width - (SQUARE_SIZE * 10) - BUTTON_WIDTH, (SQUARE_SIZE + TEXT_FIELD_PADDING) * i + SQUARE_SIZE, BUTTON_WIDTH - TEXT_PADDING - font.width("-8") + (SQUARE_SIZE * 9));
        sliderPositionX.setHeight(BUTTON_HEIGHT);
        sliderPositionY.setHeight(BUTTON_HEIGHT);
        sliderPositionZ.setHeight(BUTTON_HEIGHT);
        sliderPositionX.setValue((int) (offsetPosition.getX() * 16 + 8));
        sliderPositionY.setValue((int) (offsetPosition.getY() * 16 + 8));
        sliderPositionZ.setValue((int) (offsetPosition.getZ() * 16 + 8));
        addRenderableWidget(sliderPositionX);
        addRenderableWidget(sliderPositionY);
        addRenderableWidget(sliderPositionZ);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        super.extractBackground(guiGraphics, mouseX, mouseY, delta);
        guiGraphics.centeredText(font, Text.translatable("gui.msd.catenary_offset"), width / 2, TEXT_PADDING, ARGB_WHITE);
        int i = 1;
        guiGraphics.text(font, Text.translatable("options.msd.catenary_offset_x"), SQUARE_SIZE, (SQUARE_SIZE + TEXT_FIELD_PADDING) * (i++) + SQUARE_SIZE + TEXT_PADDING, ARGB_WHITE);
        guiGraphics.text(font, Text.translatable("options.msd.catenary_offset_y"), SQUARE_SIZE, (SQUARE_SIZE + TEXT_FIELD_PADDING) * (i++) + SQUARE_SIZE + TEXT_PADDING, ARGB_WHITE);
        guiGraphics.text(font, Text.translatable("options.msd.catenary_offset_z"), SQUARE_SIZE, (SQUARE_SIZE + TEXT_FIELD_PADDING) * (i++) + SQUARE_SIZE + TEXT_PADDING, ARGB_WHITE);
        if (isConnected) {
            guiGraphics.centeredText(font, Text.translatable("gui.msd.shift_modify_offset"), width / 2, (SQUARE_SIZE + TEXT_FIELD_PADDING) * i + SQUARE_SIZE + TEXT_PADDING, ARGB_WHITE);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        super.onClose();
        offsetPosition.setX((sliderPositionX.getIntValue() - 8) / 16D);
        offsetPosition.setY((sliderPositionY.getIntValue() - 8) / 16D);
        offsetPosition.setZ((sliderPositionZ.getIntValue() - 8) / 16D);
        MSDNetworking.sendPacketToServer(new MSDPacketUpdateCatenaryNode(blockPos, offsetPosition));
        if (needUpdate) {
            final Position position = new Position(blockPos.getX(), blockPos.getY(), blockPos.getZ());
            MSDNetworking.sendPacketToServer(new MSDPacketResetData(new MSDResetDataRequest(MSDMinecraftClientData.getInstance()).addCatenaryNodePosition(position).addOffsetPosition(offsetPosition)));
        }
    }

    private void updateMinecraftClientData() {
        if (isConnected) {
            this.needUpdate = true;
            final OffsetPosition offsetPositionTemp = new OffsetPosition(
                    (sliderPositionX.getIntValue() - 8) / 16D,
                    (sliderPositionY.getIntValue() - 8) / 16D,
                    (sliderPositionZ.getIntValue() - 8) / 16D);
            final MSDMinecraftClientData clientData = MSDMinecraftClientData.getInstance();
            final Position position = new Position(blockPos.getX(), blockPos.getY(), blockPos.getZ());
            clientData.positionsToCatenary.get(position).forEach((endPosition, catenary) -> {
                clientData.catenaries.remove(catenary);
                clientData.catenaries.add(Catenary.copy(catenary,
                        position.equals(catenary.getPosition1()) ? offsetPositionTemp : catenary.getOffsetPositionStart(),
                        position.equals(catenary.getPosition2()) ? offsetPositionTemp : catenary.getOffsetPositionEnd()));
            });
            clientData.sync();
        }
    }
}
