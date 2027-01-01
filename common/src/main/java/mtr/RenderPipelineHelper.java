package mtr;

#if MC_VERSION >= "260200"
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.ShaderType;
import com.mojang.renderpearl.api.vertex.VertexFormat;
#else
import com.mojang.blaze3d.pipeline.RenderPipeline;
#endif
import dev.architectury.injectables.annotations.ExpectPlatform;

#if MC_VERSION >= "260200"
import java.util.List;
#endif

public class RenderPipelineHelper {

	@ExpectPlatform
	public static RenderPipeline.Builder asBuilder(RenderPipeline pipeline) {
		throw new AssertionError();
	}

#if MC_VERSION >= "260200"
	/**
	 * Recreates a builder seeded with an existing pipeline.
	 * Needed on Fabric because the vanilla renderpearl {@link RenderPipeline} has no toBuilder().
	 */
	public static RenderPipeline.Builder copyToBuilder(RenderPipeline pipeline) {
		RenderPipeline.Builder builder = RenderPipeline.builder();
		builder.withLocation(pipeline.getLocation());
		if (pipeline.getShaders().containsKey(ShaderType.VERTEX)) {
			builder.withVertexShader(pipeline.getShaders().get(ShaderType.VERTEX));
		}
		if (pipeline.getShaders().containsKey(ShaderType.FRAGMENT)) {
			builder.withFragmentShader(pipeline.getShaders().get(ShaderType.FRAGMENT));
		}
		for (String flag : pipeline.getShaderDefines().flags()) {
			builder.withShaderDefine(flag);
		}
		pipeline.getShaderDefines().values().forEach((name, value) -> {
			try {
				builder.withShaderDefine(name, Integer.parseInt(value));
			} catch (NumberFormatException ex) {
				try {
					builder.withShaderDefine(name, Float.parseFloat(value));
				} catch (NumberFormatException ignored) {
					// Shader define value is not numeric; the flag form is used instead.
				}
			}
		});
		List<BindGroupLayout> layouts = pipeline.getBindGroupLayouts();
		for (BindGroupLayout layout : layouts) {
			builder.withBindGroupLayout(layout);
		}
		List<ColorTargetState> colorTargetStates = pipeline.getColorTargetStates();
		for (int i = 0; i < colorTargetStates.size(); i++) {
			builder.withColorTargetState(i, colorTargetStates.get(i));
		}
		List<VertexFormat> vertexFormats = pipeline.getVertexFormatBindings();
		for (int i = 0; i < vertexFormats.size(); i++) {
			builder.withVertexBinding(i, vertexFormats.get(i));
		}
		builder.withDepthStencilState(pipeline.getDepthStencilState());
		builder.withPolygonMode(pipeline.getPolygonMode());
		builder.withCull(pipeline.isCull());
		builder.withPrimitiveTopology(pipeline.getPrimitiveTopology());
		builder.withPushConstantSize(pipeline.pushConstantSize());
		return builder;
	}
#endif
}
