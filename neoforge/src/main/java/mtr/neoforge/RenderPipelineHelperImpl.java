package mtr.neoforge;

import mtr.RenderPipelineHelper;

#if MC_VERSION >= "260200"
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
#else
import com.mojang.blaze3d.pipeline.RenderPipeline;
#endif

public class RenderPipelineHelperImpl {

#if MC_VERSION >= "260200"
	public static RenderPipeline.Builder asBuilder(RenderPipeline pipeline) {
		return RenderPipelineHelper.copyToBuilder(pipeline);
	}
#else
	public static RenderPipeline.Builder asBuilder(RenderPipeline pipeline) {
		return pipeline.toBuilder();
	}
#endif
}
