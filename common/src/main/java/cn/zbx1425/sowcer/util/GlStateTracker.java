package cn.zbx1425.sowcer.util;

//import com.mojang.blaze3d.shaders.ProgramManager;
//import net.minecraft.client.renderer.ShaderInstance;

import org.lwjgl.opengl.GL33;

public class GlStateTracker {

    private static int vertArrayBinding;
    private static int arrayBufBinding;
    private static int elementBufBinding;

//    private static ShaderInstance currentShaderInstance;

    public static boolean isStateProtected;

    public static void capture() {
        // if (isStateProtected) throw new IllegalStateException("GlStateTracker: Nesting");
        if (isStateProtected) return;

#if MC_VERSION < "260200"
        vertArrayBinding = GL33.glGetInteger(GL33.GL_VERTEX_ARRAY_BINDING);
        arrayBufBinding = GL33.glGetInteger(GL33.GL_ARRAY_BUFFER_BINDING);
        elementBufBinding = GL33.glGetInteger(GL33.GL_ELEMENT_ARRAY_BUFFER_BINDING);
#else
        // MC 26.2+ drives rendering through the renderpearl RHI; there is no global OpenGL
        // binding state to snapshot (and it may not even be an OpenGL context).
#endif

//        currentShaderInstance = RenderSystem.getShader();

        isStateProtected = true;
    }

    public static void restore() {
        if (!isStateProtected) throw new IllegalStateException("GlStateTracker: Not captured");
//        GL33.glBindVertexArray(vertArrayBinding);
//        GL33.glBindBuffer(GL33.GL_ARRAY_BUFFER, arrayBufBinding);
//        GL33.glBindBuffer(GL33.GL_ELEMENT_ARRAY_BUFFER, elementBufBinding);

//        RenderSystem.setShader(() -> currentShaderInstance);

        // Obtain original state from RenderSystem?
//        GlStateManager._enableCull();
//        GlStateManager._depthMask(true);

        isStateProtected = false;
    }

    public static void assertProtected() {
        if (!isStateProtected) throw new IllegalStateException("GlStateTracker: Not protected");
    }

}
