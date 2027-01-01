package cn.zbx1425.mtrsteamloco.render.rail;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;

/**
 * Render state of the rotating rail sample shown in the rail style selection screen. Handing it to
 * {@code GuiGraphicsExtractor.guiRenderState} makes the GUI draw it as 3D content, which works with
 * or without a world being loaded.
 *
 * <p>All components describe the sample itself and stay identical between frames: the rotation is
 * animation and belongs to the renderer, while NeoForge caches one renderer per distinct state, so
 * a value that changed every frame would make it create a renderer per frame.
 */
public record RailStylePreviewState(String styleKey, float scale,
                                    int x0, int y0, int x1, int y1,
                                    ScreenRectangle scissorArea) implements PictureInPictureRenderState {

    @Override
    public ScreenRectangle bounds() {
        return PictureInPictureRenderState.getBounds(x0, y0, x1, y1, scissorArea);
    }
}
