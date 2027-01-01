package com.lx862.mtrscripting.api;

import com.mojang.blaze3d.vertex.PoseStack;
#if MC_VERSION >= "260200"
import mtr.util.MultiBufferSource;
#else
import net.minecraft.client.renderer.MultiBufferSource;
#endif
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

public abstract class ScriptResultCall {
    public abstract void run(Level level, PoseStack poseStack, MultiBufferSource bufferSource, Direction facing, int light);
}
