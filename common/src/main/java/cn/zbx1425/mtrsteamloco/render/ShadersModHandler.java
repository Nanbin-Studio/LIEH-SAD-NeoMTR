package cn.zbx1425.mtrsteamloco.render;

import cn.zbx1425.sowcer.ContextCapability;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

public final class ShadersModHandler {

    private static final List<InternalHandler> handlers = new ArrayList<>();
    private static boolean optifinePresent = false;
    private static boolean previousShaderPackInUse = false;

    public static void init() {
        handlers.clear();
        optifinePresent = false;

        try {
            Class<?> ignored = Class.forName("optifine.Installer");
            handlers.add(new Optifine());
            optifinePresent = true;
        } catch (Exception ignored) { }

        try {
            Class<?> ignored = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            handlers.add(new Iris());
        } catch (Exception ignored) { }

        // Vitrail runs OptiFine-format packs on the native Vulkan renderer, so only one of Iris and
        // Vitrail is actually driving rendering at a time (OpenGL or Vulkan respectively). Both are
        // checked, so the batched drawing backs off whichever one is in use.
        try {
            Class<?> ignored = Class.forName("dev.vitrail.render.PackChain");
            handlers.add(new Vitrail());
        } catch (Exception ignored) { }

        if (handlers.isEmpty()) {
            handlers.add(new InternalHandler() { });
        }
    }

    public static boolean canInstance() {
        return canUseCustomShader() && ContextCapability.supportVertexAttribDivisor;
    }

    public static boolean canUseCustomShader() {
        return !isShaderPackInUse() && !ContextCapability.isGL4ES;
    }

    public static boolean canDrawWithBuffer() {
        return !optifinePresent || canUseCustomShader();
    }

    public static boolean checkAndResetShaderStateChanged() {
        boolean current = isShaderPackInUse();
        if (current != previousShaderPackInUse) {
            previousShaderPackInUse = current;
            return true;
        }
        return false;
    }

    public static boolean isRenderingShadowPass() {
        for (InternalHandler handler : handlers) {
            if (handler.isRenderingShadowPass()) return true;
        }
        return false;
    }

    public static boolean isShaderPackInUse() {
        for (InternalHandler handler : handlers) {
            if (handler.isShaderPackInUse()) return true;
        }
        return false;
    }

    private interface InternalHandler {
        default boolean isShaderPackInUse() {
            return false;
        }
        default boolean isRenderingShadowPass() { return false; };
    }

    private static class Iris implements InternalHandler {
        private final BooleanSupplier shadersEnabledSupplier;
        private final BooleanSupplier isRenderingShadowPassSupplier;

        Iris() {
            shadersEnabledSupplier = createShadersEnabledSupplier();
            isRenderingShadowPassSupplier = createIsRenderingShadowPassSupplier();
        }

        @Override
        public boolean isShaderPackInUse() {
            return shadersEnabledSupplier.getAsBoolean();
        }

        private static BooleanSupplier createShadersEnabledSupplier() {
            try {
                Class<?> irisApiClass = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                Object irisApiInstance = irisApiClass.getMethod("getInstance").invoke(null);
                Method fnIsShaderPackInUse = irisApiClass.getMethod("isShaderPackInUse");
                return () -> {
                    try {
                        return (Boolean)fnIsShaderPackInUse.invoke(irisApiInstance);
                    } catch (Exception ignored) {
                        return false;
                    }
                };
            } catch (Exception ignored) {
                return () -> false;
            }
        }

        @Override
        public boolean isRenderingShadowPass() {
            return isRenderingShadowPassSupplier.getAsBoolean();
        }

        private static BooleanSupplier createIsRenderingShadowPassSupplier() {
            try {
                Class<?> irisApiClass = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                Object irisApiInstance = irisApiClass.getMethod("getInstance").invoke(null);
                Method fnIsRenderingShadowPass = irisApiClass.getMethod("isRenderingShadowPass");
                return () -> {
                    try {
                        return (Boolean)fnIsRenderingShadowPass.invoke(irisApiInstance);
                    } catch (Exception ignored) {
                        return false;
                    }
                };
            } catch (Exception ignored) {
                return () -> false;
            }
        }
    }

    /**
     * Vitrail's public {@code PackChain.drawingPack()} is true while a pack is driving the Vulkan
     * renderer, which is exactly the state in which the mod's own pipelines have to step aside.
     */
    private static class Vitrail implements InternalHandler {
        private final Method drawingPack;

        Vitrail() {
            Method method = null;
            try {
                method = Class.forName("dev.vitrail.render.PackChain").getMethod("drawingPack");
            } catch (Throwable ignored) {
                // Older Vitrail builds or a partially initialised renderer: treat as inactive.
            }
            this.drawingPack = method;
        }

        @Override
        public boolean isShaderPackInUse() {
            if (drawingPack == null) return false;
            try {
                return (Boolean)drawingPack.invoke(null);
            } catch (Throwable ignored) {
                return false;
            }
        }
    }

    private static class Optifine implements InternalHandler {
        private final BooleanSupplier shadersEnabledSupplier;
        private final BooleanSupplier isRenderingShadowPassSupplier;

        Optifine() {
            shadersEnabledSupplier = createShadersEnabledSupplier();
            isRenderingShadowPassSupplier = createIsRenderingShadowPassSupplier();
        }

        @Override
        public boolean isShaderPackInUse() {
            return shadersEnabledSupplier.getAsBoolean();
        }

        private static BooleanSupplier createShadersEnabledSupplier() {
            try {
                Class<?> ofShaders = Class.forName("net.optifine.shaders.Shaders");
                Field field = ofShaders.getDeclaredField("activeProgramID");
                // field.setAccessible(true);
                return () -> {
                    try {
                        return (int)field.get(null) != 0;
                    } catch (IllegalAccessException ignored) {
                        return false;
                    }
                };
            } catch (Exception ignored) {
                return () -> false;
            }
        }

        @Override
        public boolean isRenderingShadowPass() {
            return isRenderingShadowPassSupplier.getAsBoolean();
        }

        private static BooleanSupplier createIsRenderingShadowPassSupplier() {
            try {
                Class<?> ofShaders = Class.forName("net.optifine.shaders.Shaders");
                Field field = ofShaders.getDeclaredField("isShadowPass");
                field.setAccessible(true);
                return () -> {
                    try {
                        return field.getBoolean(null);
                    } catch (IllegalAccessException ignored) {
                        return false;
                    }
                };
            } catch (Exception ignored) {
                return () -> false;
            }
        }
    }
}
