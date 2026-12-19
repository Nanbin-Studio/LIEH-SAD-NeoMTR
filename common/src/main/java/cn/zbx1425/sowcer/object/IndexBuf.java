package cn.zbx1425.sowcer.object;

#if MC_VERSION >= "260200"
import com.mojang.renderpearl.api.pipeline.IndexType;
#else
import com.mojang.blaze3d.vertex.VertexFormat;
#endif

public class IndexBuf extends VertBuf {

    public int faceCount;
#if MC_VERSION >= "260200"
    public final IndexType indexType;
#else
    public final VertexFormat.IndexType indexType;
#endif

    public int vertexCount;

#if MC_VERSION >= "260200"
    public IndexBuf(int faceCount, IndexType indexType) {
#else
    public IndexBuf(int faceCount, VertexFormat.IndexType indexType) {
#endif
        this.faceCount = faceCount;
        this.indexType = indexType;
        this.vertexCount = faceCount * 3;
    }

    public void setFaceCount(int faceCount) {
        this.faceCount = faceCount;
        this.vertexCount = faceCount * 3;
    }

}
