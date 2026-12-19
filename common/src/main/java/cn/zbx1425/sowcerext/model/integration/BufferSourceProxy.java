package cn.zbx1425.sowcerext.model.integration;

#if MC_VERSION >= "260200"
import mtr.util.MultiBufferSource;
#else
import net.minecraft.client.renderer.MultiBufferSource;
#endif
import net.minecraft.client.renderer.rendertype.RenderType;

import java.util.HashMap;
import java.util.Map;

public class BufferSourceProxy {

    private final MultiBufferSource bufferSource;
    private final Map<RenderType, FaceList> builders = new HashMap<>();

    public BufferSourceProxy(MultiBufferSource bufferSource) {
        this.bufferSource = bufferSource;
    }

    public FaceList getBuffer(RenderType renderType, boolean needSorting) {
        return builders.computeIfAbsent(renderType,
                type -> new FaceList(renderType, needSorting));
    }

    public void commit() {
        for (FaceList builder : builders.values()) {
            builder.commit(bufferSource);
        }
        builders.clear();
    }
}
