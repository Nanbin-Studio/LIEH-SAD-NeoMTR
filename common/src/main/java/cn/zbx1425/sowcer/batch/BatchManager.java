package cn.zbx1425.sowcer.batch;

import cn.zbx1425.sowcer.model.VertArrays;
import cn.zbx1425.sowcer.object.VertArray;
import cn.zbx1425.sowcer.shader.ShaderManager;
import cn.zbx1425.sowcer.util.DrawContext;
import cn.zbx1425.sowcer.vertex.HackGlState;
#if MC_VERSION >= "260200"
import com.mojang.renderpearl.api.commands.RenderPass;
#else
import com.mojang.blaze3d.systems.RenderPass;
#endif
#if DEBUG
import org.lwjgl.opengl.KHRDebug;
#endif

import java.util.*;

public class BatchManager {

    public HashMap<BatchTuple, Queue<RenderCall>> batches = new HashMap<>();

    public void enqueue(VertArrays model, EnqueueProp enqueueProp, ShaderProp shaderProp) {
        for (VertArray vertArray : model.meshList) {
            enqueue(vertArray, enqueueProp, shaderProp);
        }
    }

    public void enqueue(VertArray vertArray, EnqueueProp enqueueProp, ShaderProp shaderProp) {
        Queue<RenderCall> queue = batches.computeIfAbsent(
                new BatchTuple(vertArray.materialProp, shaderProp, vertArray.batchType,
                        HackGlState.merge(enqueueProp.hackGlState, vertArray.materialProp.hackGlState)),
                (key) -> new LinkedList<>()
        );
        queue.add(new RenderCall(vertArray, enqueueProp));
    }

    public void drawAll(ShaderManager shaderManager, DrawContext drawContext) {
        drawContext.recordBatches(batches.size());

#if MC_VERSION >= "260200"
        // MC 26.3 draws from inside the level's main render pass and the engine refuses both a nested
        // pass and texture uploads made while a pass is open. So the batches are prepared here (this
        // runs in the submit phase, where loading is still allowed) and kept until drawDeferred() runs
        // with the pass the engine actually has open.
        for (Map.Entry<BatchTuple, Queue<RenderCall>> entry : batches.entrySet()) {
            shaderManager.warmUp(entry.getKey().materialProp, entry.getKey().batchType);
        }
        deferredShaderManager = shaderManager;
        deferredDrawContext = drawContext;
        hasDeferredBatches = !batches.isEmpty();
#else
        drawBatches(shaderManager, drawContext);
#endif
    }

    /**
     * Draws the batches that {@link #drawAll} kept back on MC 26.3. Must be called while a render pass
     * is open, which is what {@link cn.zbx1425.sowcer.util.RenderPassTracker} arranges for.
     */
    public void drawDeferred() {
#if MC_VERSION >= "260200"
        if (!hasDeferredBatches) {
            return;
        }
        hasDeferredBatches = false;
        try {
            drawBatches(deferredShaderManager, deferredDrawContext);
        } finally {
            deferredShaderManager = null;
            deferredDrawContext = null;
        }
#endif
    }

    private void drawBatches(ShaderManager shaderManager, DrawContext drawContext) {
        pushDebugGroup("SOWCER");
        // shaderManager.unbindShader();

        for (Map.Entry<BatchTuple, Queue<RenderCall>> entry : batches.entrySet()) {
            if (entry.getKey().materialProp.translucent || entry.getKey().materialProp.cutoutHack) continue;
            drawBatch(shaderManager, entry, drawContext);
        }

        for (Map.Entry<BatchTuple, Queue<RenderCall>> entry : batches.entrySet()) {
            if (!entry.getKey().materialProp.cutoutHack) continue;
            drawBatch(shaderManager, entry, drawContext);
        }

        for (Map.Entry<BatchTuple, Queue<RenderCall>> entry : batches.entrySet()) {
            if (!entry.getKey().materialProp.translucent) continue;
            drawBatch(shaderManager, entry, drawContext);
        }

        popDebugGroup();

        batches.clear();
    }

#if MC_VERSION >= "260200"
    private ShaderManager deferredShaderManager;
    private DrawContext deferredDrawContext;
    private boolean hasDeferredBatches;
#endif

    private void drawBatch(ShaderManager shaderManager, Map.Entry<BatchTuple, Queue<RenderCall>> entry, DrawContext drawContext) {
        MaterialProp materialProp = entry.getKey().materialProp;
        ShaderProp shaderProp = entry.getKey().shaderProp;
        BatchType batchType = entry.getKey().batchType;
        pushDebugGroup(materialProp.toString());
        // shaderManager.setupShaderBatchState(materialProp, shaderProp);
        try {
            try (RenderPass renderPass = shaderManager.setupShaderBatchPass(materialProp, shaderProp, batchType, entry.getKey().hackGlState)) {
                Queue<RenderCall> queue = entry.getValue();
                while (!queue.isEmpty()) {
                    RenderCall renderCall = queue.poll();
                    renderCall.draw(/*shaderProp*/ renderPass );
                    drawContext.recordDrawCall(renderCall);
                }
            }
        } catch (RuntimeException ex) {
            // renderpearl refuses a render pass nested inside another one. Losing a single batch is a
            // far better outcome than taking the whole frame (and with it the game) down.
            if (!nestedPassWarned) {
                nestedPassWarned = true;
                cn.zbx1425.mtrsteamloco.Main.LOGGER.warn("Could not draw a batch of " + materialProp.shaderName + ", skipping it", ex);
            }
        }
        // shaderManager.cleanupShaderBatchState(materialProp, shaderProp);
        popDebugGroup();
    }

    private static boolean nestedPassWarned = false;

    private static class BatchTuple {

        public MaterialProp materialProp;
        public ShaderProp shaderProp;
        public BatchType batchType;
        /** The colour and light map the batch is drawn with. Part of the key so a batch is drawn with
         *  one uniform set up (MC 26.2+ has no constant vertex attributes to vary it per draw). */
        public HackGlState hackGlState;

        public BatchTuple(MaterialProp materialProp, ShaderProp shaderProp, BatchType batchType, HackGlState hackGlState) {
            this.materialProp = materialProp;
            this.shaderProp = shaderProp;
            this.batchType = batchType;
            this.hackGlState = hackGlState;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            BatchTuple that = (BatchTuple) o;
            return materialProp.equals(that.materialProp) && shaderProp.equals(that.shaderProp) && batchType.equals(that.batchType)
                    && Objects.equals(hackGlState, that.hackGlState);
        }

        @Override
        public int hashCode() {
            return Objects.hash(materialProp, shaderProp, batchType, hackGlState);
        }
    }

    public static class RenderCall {

        public VertArray vertArray;
        public EnqueueProp enqueueProp;

        public RenderCall(VertArray vertArray, EnqueueProp enqueueProp) {
            this.vertArray = vertArray;
            this.enqueueProp = enqueueProp;
        }

        public void draw(/*ShaderProp shaderProp*/ RenderPass renderPass) {
            HackGlState effective = HackGlState.merge(enqueueProp.hackGlState, vertArray.materialProp.hackGlState);
            vertArray.draw(renderPass, effective);
        }
    }

    private void pushDebugGroup(String name) {
#if DEBUG
        KHRDebug.glPushDebugGroup(KHRDebug.GL_DEBUG_SOURCE_APPLICATION, 65472, name);
#endif
    }

    private void popDebugGroup() {
#if DEBUG
        KHRDebug.glPopDebugGroup();
#endif
    }
}
