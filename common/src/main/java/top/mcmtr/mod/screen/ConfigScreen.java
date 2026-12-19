package top.mcmtr.mod.screen;

import mtr.client.IDrawing;
import mtr.data.IGui;
import mtr.mappings.Text;
import mtr.screen.WidgetShorterSlider;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import top.mcmtr.Constants;
import top.mcmtr.mod.config.Config;

public class ConfigScreen extends Screen implements IGui {
    private final WidgetShorterSlider sliderRigidCatenarySegmentLength;
    private final WidgetShorterSlider sliderPIDSViewDistance;
    private final WidgetShorterSlider sliderRailwaySignViewDistance;
    private final WidgetShorterSlider sliderCustomTextViewDistance;
    private final WidgetShorterSlider sliderElectricCurvatureScale;
    private final Screen parent;
    private static final int BUTTON_WIDTH = 60;
    private static final int BUTTON_HEIGHT = TEXT_HEIGHT + TEXT_PADDING;

    public ConfigScreen() {
        this(null);
    }

    public ConfigScreen(Screen parent) {
        super(Text.literal(""));
        this.parent = parent;
        this.sliderRigidCatenarySegmentLength = new WidgetShorterSlider(0, 0, 4, num -> String.format("%d", Math.max(num, 1)), null);
        this.sliderPIDSViewDistance = new WidgetShorterSlider(0, 0, Config.MAX_VIEW_DISTANCE, num -> String.format("%d", Math.max(num, 4)), null);
        this.sliderRailwaySignViewDistance = new WidgetShorterSlider(0, 0, Config.MAX_VIEW_DISTANCE, num -> String.format("%d", Math.max(num, 4)), null);
        this.sliderCustomTextViewDistance = new WidgetShorterSlider(0, 0, Config.MAX_VIEW_DISTANCE, num -> String.format("%d", Math.max(num, 4)), null);
        this.sliderElectricCurvatureScale = new WidgetShorterSlider(0, 0, Config.MAX_ELECTRIC_CURVATURE_SCALE, num -> String.format("%d", Math.max(num, 10)), null);
    }

    public static Screen createScreen(Screen parent) {
        return new ConfigScreen(parent);
    }

    @Override
    protected void init() {
        super.init();
        Config.refreshProperties();
        int i = 1;
        IDrawing.setPositionAndWidth(sliderRigidCatenarySegmentLength, width - (SQUARE_SIZE * 10) - BUTTON_WIDTH, (SQUARE_SIZE + TEXT_FIELD_PADDING) * (i++) + SQUARE_SIZE, BUTTON_WIDTH - TEXT_PADDING - font.width("256") + (SQUARE_SIZE * 9));
        IDrawing.setPositionAndWidth(sliderPIDSViewDistance, width - (SQUARE_SIZE * 10) - BUTTON_WIDTH, (SQUARE_SIZE + TEXT_FIELD_PADDING) * (i++) + SQUARE_SIZE, BUTTON_WIDTH - TEXT_PADDING - font.width("256") + (SQUARE_SIZE * 9));
        IDrawing.setPositionAndWidth(sliderRailwaySignViewDistance, width - (SQUARE_SIZE * 10) - BUTTON_WIDTH, (SQUARE_SIZE + TEXT_FIELD_PADDING) * (i++) + SQUARE_SIZE, BUTTON_WIDTH - TEXT_PADDING - font.width("256") + (SQUARE_SIZE * 9));
        IDrawing.setPositionAndWidth(sliderCustomTextViewDistance, width - (SQUARE_SIZE * 10) - BUTTON_WIDTH, (SQUARE_SIZE + TEXT_FIELD_PADDING) * (i++) + SQUARE_SIZE, BUTTON_WIDTH - TEXT_PADDING - font.width("256") + (SQUARE_SIZE * 9));
        IDrawing.setPositionAndWidth(sliderElectricCurvatureScale, width - (SQUARE_SIZE * 10) - BUTTON_WIDTH, (SQUARE_SIZE + TEXT_FIELD_PADDING) * i + SQUARE_SIZE, BUTTON_WIDTH - TEXT_PADDING - font.width("256") + (SQUARE_SIZE * 9));
        this.sliderRigidCatenarySegmentLength.setHeight(BUTTON_HEIGHT);
        this.sliderPIDSViewDistance.setHeight(BUTTON_HEIGHT);
        this.sliderRailwaySignViewDistance.setHeight(BUTTON_HEIGHT);
        this.sliderCustomTextViewDistance.setHeight(BUTTON_HEIGHT);
        this.sliderElectricCurvatureScale.setHeight(BUTTON_HEIGHT);
        this.sliderRigidCatenarySegmentLength.setValue(Config.getRigidCatenarySegmentLength());
        this.sliderPIDSViewDistance.setValue(Config.getYuuniPIDSMaxViewDistance());
        this.sliderRailwaySignViewDistance.setValue(Config.getYamanoteRailwaySignMaxViewDistance());
        this.sliderCustomTextViewDistance.setValue(Config.getCustomTextSignMaxViewDistance());
        this.sliderElectricCurvatureScale.setValue(Config.getElectricCurvatureScale());
        addRenderableWidget(sliderRigidCatenarySegmentLength);
        addRenderableWidget(sliderPIDSViewDistance);
        addRenderableWidget(sliderRailwaySignViewDistance);
        addRenderableWidget(sliderCustomTextViewDistance);
        addRenderableWidget(sliderElectricCurvatureScale);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        try {
            super.extractBackground(guiGraphics, mouseX, mouseY, delta);
            guiGraphics.centeredText(font, Text.translatable("gui.msd.options"), width / 2, TEXT_PADDING, ARGB_WHITE);
            int i = 1;
            guiGraphics.text(font, Text.translatable("options.msd.rigid_catenary_segment_length"), SQUARE_SIZE, (SQUARE_SIZE + TEXT_FIELD_PADDING) * (i++) + SQUARE_SIZE + TEXT_PADDING, ARGB_WHITE);
            guiGraphics.text(font, Text.translatable("options.msd.pids_view_distance"), SQUARE_SIZE, (SQUARE_SIZE + TEXT_FIELD_PADDING) * (i++) + SQUARE_SIZE + TEXT_PADDING, ARGB_WHITE);
            guiGraphics.text(font, Text.translatable("options.msd.railway_sign_view_distance"), SQUARE_SIZE, (SQUARE_SIZE + TEXT_FIELD_PADDING) * (i++) + SQUARE_SIZE + TEXT_PADDING, ARGB_WHITE);
            guiGraphics.text(font, Text.translatable("options.msd.custom_text_view_distance"), SQUARE_SIZE, (SQUARE_SIZE + TEXT_FIELD_PADDING) * (i++) + SQUARE_SIZE + TEXT_PADDING, ARGB_WHITE);
            guiGraphics.text(font, Text.translatable("options.msd.electric_curvature_scale"), SQUARE_SIZE, (SQUARE_SIZE + TEXT_FIELD_PADDING) * i + SQUARE_SIZE + TEXT_PADDING, ARGB_WHITE);
        } catch (Exception e) {
            Constants.logException(e, "Config Screen Render Exception");
        }
    }

    @Override
    public void onClose() {
        Config.setRigidCatenarySegmentLength(Math.max(sliderRigidCatenarySegmentLength.getIntValue(), 1));
        Config.setYuuniPIDSMaxViewDistance(Math.max(sliderPIDSViewDistance.getIntValue(), 4));
        Config.setYamanoteRailwaySignMaxViewDistance(Math.max(sliderRailwaySignViewDistance.getIntValue(), 4));
        Config.setCustomTextSignMaxViewDistance(Math.max(sliderCustomTextViewDistance.getIntValue(), 4));
        Config.setElectricCurvatureScale(Math.max(sliderElectricCurvatureScale.getIntValue(), 10));
        Config.refreshProperties();
        if (parent == null) {
            super.onClose();
        } else {
            minecraft.setScreenAndShow(parent);
        }
    }
}
