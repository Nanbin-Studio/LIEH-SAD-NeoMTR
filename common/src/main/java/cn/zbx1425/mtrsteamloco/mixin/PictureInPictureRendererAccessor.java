package cn.zbx1425.mtrsteamloco.mixin;

import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
#if MC_VERSION < "260200"
import net.minecraft.client.renderer.MultiBufferSource;
#endif
import org.spongepowered.asm.mixin.Mixin;
#if MC_VERSION < "260200"
import org.spongepowered.asm.mixin.gen.Accessor;
#endif

/**
 * Exposes the buffer source the picture-in-picture renderers share, so that an additional renderer
 * can be created with the very same one.
 * <p>
 * MC 26.3 dropped the shared buffer source in favour of per-renderer submit nodes, so there is
 * nothing left to expose there.
 */
@Mixin(PictureInPictureRenderer.class)
public interface PictureInPictureRendererAccessor {

#if MC_VERSION < "260200"
    @Accessor("bufferSource")
    MultiBufferSource.BufferSource mtrnte$getBufferSource();
#endif
}
