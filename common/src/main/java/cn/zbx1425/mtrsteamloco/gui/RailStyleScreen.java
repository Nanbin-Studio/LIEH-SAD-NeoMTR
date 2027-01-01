package cn.zbx1425.mtrsteamloco.gui;

import cn.zbx1425.mtrsteamloco.ClientConfig;
import cn.zbx1425.mtrsteamloco.MainClient;
import cn.zbx1425.mtrsteamloco.data.RailModelProperties;
import cn.zbx1425.mtrsteamloco.data.RailModelRegistry;
import cn.zbx1425.mtrsteamloco.mixin.GuiGraphicsExtractorAccessor;
import cn.zbx1425.mtrsteamloco.render.rail.RailStylePreviewModel;
import cn.zbx1425.mtrsteamloco.render.rail.RailStylePreviewState;
import com.mojang.datafixers.util.Pair;
import mtr.mappings.Text;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;

import java.util.List;

/**
 * Sub-screen of the NTE client config in which the player picks the rail style used by rails that
 * rely on NTE's built-in models. Picking a style applies it right away and shows a rotating sample
 * of its model, drawn by the GUI itself so that it works with or without a world being loaded.
 */
public class RailStyleScreen extends SelectListScreen {

    private static final int TEXT_COLOR = 0xFFFFFFFF;
    private static final int HINT_COLOR = 0xFFA0A0A0;
    private static final int PANEL_COLOR = 0x40000000;
    private static final int PANEL_MARGIN = 8;

    private final Screen parent;

    public RailStyleScreen(Screen parent) {
        super(Text.translatable("gui.mtrsteamloco.rail_style.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        loadPage();
    }

    @Override
    protected void loadPage() {
        clearWidgets();
        scrollList.visible = true;
        // The style in use is greyed out, just like the decoration object selector does it.
        loadSelectPage(key -> !key.equals(ClientConfig.getRailStyleOverride()));
    }

    @Override
    protected void onBtnClick(String btnKey) {
        if (ClientConfig.railStyleOverride.equals(btnKey)) return;
        ClientConfig.railStyleOverride = btnKey;
        ClientConfig.save();
        // Baked rail geometry is cached per rail, so drop it to make the new style show up at once.
        MainClient.railRenderDispatcher.clearRail();
    }

    @Override
    protected List<Pair<String, String>> getRegistryEntries() {
        return RailModelRegistry.elements.entrySet().stream()
                .filter(entry -> !entry.getKey().equals("null"))
                .filter(entry -> !entry.getValue().name.getString().isEmpty())
                .map(entry -> new Pair<>(entry.getKey(), entry.getValue().name.getString()))
                .toList();
    }

    private static String getStyleName(RailModelProperties props) {
        final String name = props.name.getString();
        return name.isEmpty() ? ClientConfig.getRailStyleOverride() : name;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
        renderSelectPage(guiGraphics);
    }

    @Override
    protected void renderSelectPage(GuiGraphicsExtractor guiGraphics) {
        final Font font = Minecraft.getInstance().font;
        final String styleKey = ClientConfig.getRailStyleOverride();
        final RailModelProperties current = RailModelRegistry.getProperty(styleKey);

        final int left = width / 2 + PANEL_MARGIN;
        final int right = width - PANEL_MARGIN;
        int y = SQUARE_SIZE + 6;

        guiGraphics.text(font, getTitle().getString(), left, y, TEXT_COLOR, true);
        y += TEXT_HEIGHT + 6;
        guiGraphics.text(font, Text.translatable("gui.mtrsteamloco.rail_style.current", getStyleName(current)).getString(),
                left, y, TEXT_COLOR, true);
        y += TEXT_HEIGHT + 8;

        if (styleKey.isEmpty()) {
            guiGraphics.text(font, Text.translatable("gui.mtrsteamloco.rail_style.follow_rail").getString(), left, y, HINT_COLOR, true);
            y += TEXT_HEIGHT + 2;
        }
        if (current.getModelCount() == 0) {
            guiGraphics.text(font, Text.translatable("gui.mtrsteamloco.rail_style.nomodel").getString(), left, y, HINT_COLOR, true);
            y += TEXT_HEIGHT + 2;
        }
        if (!ClientConfig.enableRail3D) {
            guiGraphics.text(font, Text.translatable("gui.mtrsteamloco.rail_style.rail3d_off").getString(), left, y, HINT_COLOR, true);
            y += TEXT_HEIGHT + 2;
        }
        guiGraphics.text(font, Text.translatable("gui.mtrsteamloco.rail_style.hint").getString(), left, y, HINT_COLOR, true);
        y += TEXT_HEIGHT + 8;

        final int panelBottom = height - PANEL_MARGIN;
        if (panelBottom - y < 24 || right - left < 24) return;

        guiGraphics.fill(left, y, right, panelBottom, PANEL_COLOR);
        submitPreview(guiGraphics, styleKey, left, y, right, panelBottom);
    }

    /** Hands the sample of the style in use to the GUI, which draws it as 3D content. */
    private void submitPreview(GuiGraphicsExtractor guiGraphics, String styleKey, int x0, int y0, int x1, int y1) {
        final RailStylePreviewModel.Sample sample = RailStylePreviewModel.getSample(styleKey);
        if (sample == null) return;

        final int boxSize = Math.min(x1 - x0, y1 - y0);
        ((GuiGraphicsExtractorAccessor) guiGraphics).mtrnte$getGuiRenderState().addPicturesInPictureState(new RailStylePreviewState(
                styleKey, sample.fitScale(boxSize), x0, y0, x1, y1,
                new ScreenRectangle(x0, y0, x1 - x0, y1 - y0)));
    }

    @Override
    public void onClose() {
        this.minecraft.setScreenAndShow(parent);
    }
}
