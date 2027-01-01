package top.mcmtr.mod.screen;

import mtr.client.IDrawing;
import mtr.data.IGui;
import mtr.mappings.Text;
import mtr.screen.WidgetBetterTextField;
import mtr.util.UtilitiesClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import top.mcmtr.core.data.RigidCatenary;
import top.mcmtr.core.operation.MSDUpdateDataRequest;
import top.mcmtr.core.tool.Utilities;
import top.mcmtr.mod.client.MSDMinecraftClientData;
import top.mcmtr.mod.packet.MSDNetworking;
import top.mcmtr.mod.packet.MSDPacketUpdateData;

public class RigidCatenaryShapeModifierScreen extends Screen implements IGui {
    private boolean needUpdate;
    private RigidCatenary.Shape shape;
    private double radius;
    private final RigidCatenary rigidCatenary;
    private final double maxRadius;
    private final Button buttonShape;
    private final Button buttonMinus0;
    private final Button buttonMinus1;
    private final Button buttonMinus2;
    private final Button buttonPlus0;
    private final Button buttonPlus1;
    private final Button buttonPlus2;
    private final WidgetBetterTextField textFieldRadius;
    private final Component shapeText = Text.translatable("gui.msd.rigid_catenary_shape");
    private final Component radiusText = Text.translatable("gui.msd.rigid_catenary_radius");
    private final int xStart;
    private static final int BUTTON_WIDTH = SQUARE_SIZE * 16;

    public RigidCatenaryShapeModifierScreen(String rigidCatenaryId) {
        super(Text.literal(""));
        needUpdate = false;
        rigidCatenary = MSDMinecraftClientData.getInstance().rigidCatenaryIdMap.get(rigidCatenaryId);
        shape = rigidCatenary == null ? RigidCatenary.Shape.QUADRATIC : rigidCatenary.rigidCatenaryMath.getShape();
        radius = rigidCatenary == null ? 0 : rigidCatenary.rigidCatenaryMath.getVerticalRadius();
        maxRadius = rigidCatenary == null ? 0 : rigidCatenary.rigidCatenaryMath.getMaxVerticalRadius();

        buttonShape = UtilitiesClient.newButton(SQUARE_SIZE, Text.literal(""), button -> {
            shape = shape == RigidCatenary.Shape.QUADRATIC ? RigidCatenary.Shape.TWO_RADII : RigidCatenary.Shape.QUADRATIC;
            update(radius, true);
        });
        buttonMinus2 = UtilitiesClient.newButton(SQUARE_SIZE, Text.literal("-10"), button -> update(radius - 10, true));
        buttonMinus1 = UtilitiesClient.newButton(SQUARE_SIZE, Text.literal("-1"), button -> update(radius - 1, true));
        buttonMinus0 = UtilitiesClient.newButton(SQUARE_SIZE, Text.literal("-0.1"), button -> update(radius - 0.1, true));
        buttonPlus0 = UtilitiesClient.newButton(SQUARE_SIZE, Text.literal("+0.1"), button -> update(radius + 0.1, true));
        buttonPlus1 = UtilitiesClient.newButton(SQUARE_SIZE, Text.literal("+1"), button -> update(radius + 1, true));
        buttonPlus2 = UtilitiesClient.newButton(SQUARE_SIZE, Text.literal("+10"), button -> update(radius + 10, true));
        textFieldRadius = new WidgetBetterTextField("[^\\d\\.]", "0", 256);

        xStart = Math.max(font.width(shapeText), font.width(radiusText)) + TEXT_PADDING * 2;
    }

    @Override
    protected void init() {
        super.init();
        IDrawing.setPositionAndWidth(buttonShape, xStart, 0, BUTTON_WIDTH);
        IDrawing.setPositionAndWidth(buttonMinus2, xStart, SQUARE_SIZE + TEXT_FIELD_PADDING / 2, SQUARE_SIZE * 2);
        IDrawing.setPositionAndWidth(buttonMinus1, xStart + SQUARE_SIZE * 2, SQUARE_SIZE + TEXT_FIELD_PADDING / 2, SQUARE_SIZE * 2);
        IDrawing.setPositionAndWidth(buttonMinus0, xStart + SQUARE_SIZE * 4, SQUARE_SIZE + TEXT_FIELD_PADDING / 2, SQUARE_SIZE * 2);
        IDrawing.setPositionAndWidth(buttonPlus0, xStart + BUTTON_WIDTH - SQUARE_SIZE * 6, SQUARE_SIZE + TEXT_FIELD_PADDING / 2, SQUARE_SIZE * 2);
        IDrawing.setPositionAndWidth(buttonPlus1, xStart + BUTTON_WIDTH - SQUARE_SIZE * 4, SQUARE_SIZE + TEXT_FIELD_PADDING / 2, SQUARE_SIZE * 2);
        IDrawing.setPositionAndWidth(buttonPlus2, xStart + BUTTON_WIDTH - SQUARE_SIZE * 2, SQUARE_SIZE + TEXT_FIELD_PADDING / 2, SQUARE_SIZE * 2);
        IDrawing.setPositionAndWidth(textFieldRadius, (xStart + SQUARE_SIZE * 6) + TEXT_FIELD_PADDING / 2, SQUARE_SIZE + TEXT_FIELD_PADDING / 2, BUTTON_WIDTH - SQUARE_SIZE * 12 - TEXT_FIELD_PADDING);

        addRenderableWidget(buttonShape);
        addRenderableWidget(buttonMinus2);
        addRenderableWidget(buttonMinus1);
        addRenderableWidget(buttonMinus0);
        addRenderableWidget(buttonPlus0);
        addRenderableWidget(buttonPlus1);
        addRenderableWidget(buttonPlus2);
        addRenderableWidget(textFieldRadius);
        update(radius, false);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        guiGraphics.fill(0, 0, width, shape == RigidCatenary.Shape.QUADRATIC ? SQUARE_SIZE : SQUARE_SIZE * 2 + TEXT_FIELD_PADDING, ARGB_BACKGROUND);
        super.extractRenderState(guiGraphics, mouseX, mouseY, delta);
        guiGraphics.text(font, shapeText, TEXT_PADDING, TEXT_PADDING, ARGB_WHITE);
        if (shape != RigidCatenary.Shape.QUADRATIC) {
            guiGraphics.text(font, radiusText, TEXT_PADDING, SQUARE_SIZE + TEXT_PADDING + TEXT_FIELD_PADDING / 2, ARGB_WHITE);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        super.onClose();
        if (needUpdate) {
            MSDNetworking.sendPacketToServer(new MSDPacketUpdateData(new MSDUpdateDataRequest(MSDMinecraftClientData.getInstance()).addRigidCatenary(RigidCatenary.copy(rigidCatenary, shape, radius))));
        }
    }

    private void update(double newRadius, boolean updateClient) {
        radius = Utilities.clamp(Utilities.round(newRadius, 2), 0, maxRadius);
        buttonShape.setMessage(Text.translatable(shape == RigidCatenary.Shape.QUADRATIC ? "gui.msd.rigid_catenary_shape_quadratic" : "gui.msd.rigid_catenary_shape_two_radii"));
        buttonMinus2.visible = shape != RigidCatenary.Shape.QUADRATIC;
        buttonMinus1.visible = shape != RigidCatenary.Shape.QUADRATIC;
        buttonMinus0.visible = shape != RigidCatenary.Shape.QUADRATIC;
        buttonPlus0.visible = shape != RigidCatenary.Shape.QUADRATIC;
        buttonPlus1.visible = shape != RigidCatenary.Shape.QUADRATIC;
        buttonPlus2.visible = shape != RigidCatenary.Shape.QUADRATIC;
        buttonMinus2.active = radius > 0;
        buttonMinus1.active = radius > 0;
        buttonMinus0.active = radius > 0;
        buttonPlus0.active = radius < maxRadius;
        buttonPlus1.active = radius < maxRadius;
        buttonPlus2.active = radius < maxRadius;
        textFieldRadius.visible = shape != RigidCatenary.Shape.QUADRATIC;
        textFieldRadius.setValue(String.valueOf(radius));
        if (updateClient) {
            needUpdate = true;
            final MSDMinecraftClientData clientData = MSDMinecraftClientData.getInstance();
            clientData.rigidCatenaries.remove(rigidCatenary);
            clientData.rigidCatenaries.add(RigidCatenary.copy(rigidCatenary, shape, radius));
            clientData.sync();
        }
    }
}
