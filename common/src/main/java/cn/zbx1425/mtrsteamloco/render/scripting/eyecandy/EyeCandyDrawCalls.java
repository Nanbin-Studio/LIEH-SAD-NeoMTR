package cn.zbx1425.mtrsteamloco.render.scripting.eyecandy;

import cn.zbx1425.mtrsteamloco.render.scripting.AbstractDrawCalls;
import cn.zbx1425.mtrsteamloco.render.scripting.util.DynamicModelHolder;
import cn.zbx1425.sowcer.math.Matrix4f;
import cn.zbx1425.sowcer.math.Vector3f;
import cn.zbx1425.sowcerext.model.ModelCluster;
import cn.zbx1425.sowcerext.reuse.DrawScheduler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.sounds.SoundEvent;

import java.util.ArrayList;
import java.util.List;

public class EyeCandyDrawCalls extends AbstractDrawCalls {

    private final List<ClusterDrawCall> drawList = new ArrayList<>();
    private final List<PlaySoundCall> soundList = new ArrayList<>();

    public void addModel(ModelCluster model, Matrix4f pose) {
        drawList.add(new ClusterDrawCall(model, pose));
    }

    public void addModel(DynamicModelHolder model, Matrix4f pose) {
        drawList.add(new ClusterDrawCall(model, pose));
    }

    public void addSound(SoundEvent sound, float volume, float pitch) {
        soundList.add(new PlaySoundCall(sound, Vector3f.ZERO, volume, pitch));
    }

    public void commit(DrawScheduler drawScheduler, Matrix4f basePose, int light) {
        for (ClusterDrawCall clusterDrawCall : drawList) {
            clusterDrawCall.commit(drawScheduler, basePose, light);
        }
        playSounds(basePose);
    }



    public void playSounds(Matrix4f basePose) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        for (PlaySoundCall playSoundCall : soundList) {
            playSoundCall.commit(level, basePose);
        }
    }

    /**
     * Writes this frame's draws into the given buffer source, for the path that is bound to the
     * current submit node collector instead of the frame-wide draw scheduler.
     */
    public void writeBlaze(cn.zbx1425.sowcerext.model.integration.BufferSourceProxy proxy, Matrix4f basePose, int light, cn.zbx1425.sowcer.util.DrawContext drawContext) {
        for (ClusterDrawCall clusterDrawCall : drawList) {
            final Matrix4f finalPose = basePose.copy();
            finalPose.multiply(clusterDrawCall.pose);
            final ModelCluster model = clusterDrawCall.model != null ? clusterDrawCall.model
                    : (clusterDrawCall.modelHolder != null ? clusterDrawCall.modelHolder.getUploadedModel() : null);
            if (model != null) {
                model.enqueueOpaqueBlaze(proxy, finalPose, light, drawContext);
                model.enqueueTranslucentBlaze(proxy, finalPose, light, drawContext);
            }
        }
    }

    public void reset() {
        drawList.clear();
        soundList.clear();
    }
}
