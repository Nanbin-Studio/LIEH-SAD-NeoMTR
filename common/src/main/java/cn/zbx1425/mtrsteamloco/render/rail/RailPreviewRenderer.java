package cn.zbx1425.mtrsteamloco.render.rail;

import cn.zbx1425.mtrsteamloco.ClientConfig;
import cn.zbx1425.mtrsteamloco.MainClient;
import cn.zbx1425.mtrsteamloco.data.RailExtraSupplier;
import cn.zbx1425.mtrsteamloco.data.RailModelProperties;
import cn.zbx1425.mtrsteamloco.data.RailModelRegistry;
import cn.zbx1425.mtrsteamloco.data.RailModelRepeater;
import mtr.data.Rail;
import mtr.data.RailType;
import net.minecraft.core.BlockPos;

import java.util.List;

/**
 * Hands the rail the player is currently connecting (first node picked, second one not yet) to the
 * rail render dispatcher, so that it is drawn with the OBJ rail style in use instead of MTR's flat
 * rail texture.
 *
 * <p>Nothing is rendered here: the preview rails go through {@link RailRenderDispatcher} exactly
 * like real rails do, which is what makes them look the same — shader pack or not.
 */
public class RailPreviewRenderer {

    private RailPreviewRenderer() {
    }

    /**
     * Offers this frame's preview to the dispatcher, which is called for the two rails a connection
     * creates.
     *
     * @return true when the rail models took over, in which case the caller must skip MTR's flat
     *         rendering, false when MTR should draw the preview as usual.
     */
    public static boolean setPreviewRails(Rail rail1, Rail rail2, BlockPos posStart, BlockPos posEnd) {
        if (ClientConfig.getRailRenderLevel() < 2) return false; // Rails are flat in this setup.
        if (rail1 == null || rail2 == null
                || rail1.railType == RailType.NONE || rail2.railType == RailType.NONE) {
            return false; // One-way rails are indicated by MTR's arrow texture.
        }

        final String styleKey = RailRenderDispatcher.getModelKeyForRender(rail1, "");
        final RailModelProperties props = RailModelRegistry.getProperty(styleKey);
        if (styleKey.isEmpty() || props.getModelCount() == 0) return false;

        // Give the preview rails the very model a newly created rail would use, so the preview does
        // not depend on whatever model the rail objects happen to be created with.
        ((RailExtraSupplier) rail1).setRepeaters(List.of(new RailModelRepeater(styleKey, false)));
        ((RailExtraSupplier) rail2).setRepeaters(List.of(new RailModelRepeater(styleKey, false)));

        final boolean rail1Taken = MainClient.railRenderDispatcher.registerTransientRail(rail1, posStart, posEnd);
        final boolean rail2Taken = MainClient.railRenderDispatcher.registerTransientRail(rail2, posEnd, posStart);
        return rail1Taken || rail2Taken;
    }
}
