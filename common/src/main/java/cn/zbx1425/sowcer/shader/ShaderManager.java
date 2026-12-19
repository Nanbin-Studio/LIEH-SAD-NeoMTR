package cn.zbx1425.sowcer.shader;

import cn.zbx1425.mtrsteamloco.Main;
import cn.zbx1425.sowcer.batch.BatchType;
import cn.zbx1425.sowcer.batch.MaterialProp;
import cn.zbx1425.sowcer.batch.ShaderProp;
import cn.zbx1425.sowcer.math.Matrix4f;
import cn.zbx1425.sowcer.util.AttrUtil;
import cn.zbx1425.sowcer.vertex.HackGlState;
#if MC_VERSION >= "260200"
import cn.zbx1425.sowcer.util.RenderPassTracker;
#endif
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.ScissorState;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import mtr.RenderPipelineHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.AbstractTexture;
import org.joml.Vector3f;
import org.joml.Vector4f;

#if MC_VERSION >= "260200"
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.UniformType;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.renderer.rendertype.TextureTransform;

import java.util.Optional;
#else
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.rendertype.OutputTarget;
import net.minecraft.client.renderer.rendertype.TextureTransform;

import java.util.OptionalInt;
#endif

import java.util.OptionalDouble;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class ShaderManager {

    public static final RenderPipeline ENTITY_CUTOUT_INSTANCED_PIPELINE =
            instancedPipeline(RenderPipelines.ENTITY_CUTOUT, "entity_cutout_instanced",
#if MC_VERSION >= "260200"
                    GpuFormat.R8_SINT
#else
                    TextureFormat.RED8I
#endif
            );
    public static final RenderPipeline ENTITY_TRANSLUCENT_CULL_INSTANCED_PIPELINE =
            instancedPipeline(RenderPipelines.ENTITY_TRANSLUCENT_CULL, "entity_transluent_cull_instanced",
#if MC_VERSION >= "260200"
                    GpuFormat.RGBA8_UNORM
#else
                    TextureFormat.RGBA8
#endif
            );
    public static final RenderPipeline ENTITY_EMISSIVE_INSTANCED =
            instancedPipeline(RenderPipelines.ENTITY_TRANSLUCENT_EMISSIVE, "entity_transluent_emissive_instanced",
#if MC_VERSION >= "260200"
                    GpuFormat.RGBA8_UNORM
#else
                    TextureFormat.RGBA8
#endif
            );

#if MC_VERSION >= "260200"
    private static RenderPipeline instancedPipeline(RenderPipeline base, String name, GpuFormat instanceBufferFormat) {
        return RenderPipelineHelper.asBuilder(base)
                .withLocation(Main.id(name))
                .withShaderDefine("NO_OVERLAY")
                .withVertexShader(Main.id("core/entity_instanced_renderpearl"))
                .withBindGroupLayout(BindGroupLayout.builder()
                        .withUniform("InstanceBuffer", UniformType.TEXEL_BUFFER, instanceBufferFormat)
                        .build())
                .build();
    }
#else
    private static RenderPipeline instancedPipeline(RenderPipeline base, String name, TextureFormat instanceBufferFormat) {
        return RenderPipelineHelper.asBuilder(base)
                .withLocation(Main.id(name))
                .withShaderDefine("NO_OVERLAY")
                .withVertexFormat(DefaultVertexFormat.ENTITY, VertexFormat.Mode.TRIANGLES)
                .withVertexShader(Main.id("core/entity_instanced"))
                .withUniform("InstanceBuffer", UniformType.TEXEL_BUFFER, instanceBufferFormat)
                .build();
    }
#endif

    public static void registerPipelines(Consumer<RenderPipeline> register) {
        register.accept(ENTITY_CUTOUT_INSTANCED_PIPELINE);
        register.accept(ENTITY_TRANSLUCENT_CULL_INSTANCED_PIPELINE);
        register.accept(ENTITY_EMISSIVE_INSTANCED);
#if MC_VERSION >= "260200"
        // NeoForge needs the mod's pipelines registered up front, so the entity based ones the batched
        // drawing derives from vanilla render types are prepared here as well.
        for (RenderPipeline base : ENTITY_BASE_PIPELINES) {
            register.accept(sowcerEntityPipeline(base));
        }
#endif
    }

#if MC_VERSION >= "260200"
    private static final RenderPipeline[] ENTITY_BASE_PIPELINES = {
            RenderPipelines.ENTITY_CUTOUT,
            RenderPipelines.ENTITY_TRANSLUCENT_CULL,
            RenderPipelines.ENTITY_TRANSLUCENT_EMISSIVE,
    };

    private static final Map<RenderPipeline, RenderPipeline> SOWCER_ENTITY_PIPELINES = new HashMap<>();

    /**
     * The batched drawing needs the material colour and light map to be per draw call values, which is
     * what this copy of the vanilla entity shader reads out of the dynamic transforms block.
     */
    public static RenderPipeline sowcerEntityPipeline(RenderPipeline base) {
        return SOWCER_ENTITY_PIPELINES.computeIfAbsent(base, pipeline -> RenderPipelineHelper.asBuilder(pipeline)
                .withLocation(Main.id("sowcer/" + pipeline.getLocation().getNamespace() + "_" + pipeline.getLocation().getPath().replace('/', '_')))
                .withVertexShader(Main.id("core/entity_sowcer_renderpearl"))
                .build());
    }
#endif

    public boolean isReady() {
        return true;
    }

    private RenderPipeline resolvePipeline(MaterialProp materialProp, BatchType batchType) {
        if (batchType == BatchType.INSTANCED) {
            return switch (materialProp.shaderName) {
                case "rendertype_entity_cutout"             -> ENTITY_CUTOUT_INSTANCED_PIPELINE;
                case "rendertype_entity_translucent_cull"   -> ENTITY_TRANSLUCENT_CULL_INSTANCED_PIPELINE;
                case "rendertype_beacon_beam"               -> ENTITY_EMISSIVE_INSTANCED;
                default                                     -> throw new IllegalStateException("Cannot get shader: " + materialProp.shaderName);
            };
        }
#if MC_VERSION >= "260200"
        // renderpearl has no constant vertex attributes, so the material colour and light map travel
        // as dynamic transforms instead (see entity_sowcer_renderpearl.vsh).
        return sowcerEntityPipeline(materialProp.getBlazeRenderType().state.pipeline);
#else
        return materialProp.getBlazeRenderType().state.pipeline;
#endif
    }

    /**
     * Resolves everything that loads lazily: the batch texture and the compiled pipeline.
     * <p>
     * MC 26.2+ refuses texture uploads while a render pass is open, and the level renderer keeps its
     * main pass open for the whole frame, so this has to happen before any pass is touched. The
     * batched draw path calls this from its submit phase step.
     */
    public void warmUp(MaterialProp materialProp, BatchType batchType) {
        materialProp.getTexture();
#if MC_VERSION >= "260200"
        try {
            RenderSystem.getCompiledPipeline(resolvePipeline(materialProp, batchType));
        } catch (RuntimeException ex) {
            // A pipeline that will not build must not take the frame - or the game - down with it.
            if (!warmUpFailed) {
                warmUpFailed = true;
                cn.zbx1425.mtrsteamloco.Main.LOGGER.warn("Could not build the pipeline for " + materialProp.shaderName, ex);
            }
        }
#endif
    }

#if MC_VERSION >= "260200"
    private boolean warmUpFailed = false;
#endif

    public RenderPass setupShaderBatchPass(MaterialProp materialProp, ShaderProp shaderProp, BatchType batchType) {
        return setupShaderBatchPass(materialProp, shaderProp, batchType, materialProp.hackGlState);
    }

#if MC_VERSION >= "260200"
    /**
     * The colour and light map a batch is drawn with. renderpearl has no constant vertex attributes, so
     * the values the meshes do not carry are passed through the dynamic transforms block instead (see
     * entity_sowcer_renderpearl.vsh).
     */
    private static Vector4f materialColor(HackGlState materialState) {
        final Integer color = materialState == null ? null : materialState.color;
        if (color == null) {
            return new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
        return new Vector4f(
                (color >>> 24 & 0xFF) / 255.0F, (color >>> 16 & 0xFF) / 255.0F,
                (color >>> 8 & 0xFF) / 255.0F, (color & 0xFF) / 255.0F);
    }

    private static Vector3f materialLight(HackGlState materialState) {
        // Full bright when the material does not pin a light level, so unlit meshes stay visible.
        final int lightmap = materialState == null || materialState.lightmap == null ? 0x00F000F0 : materialState.lightmap;
        return new Vector3f((lightmap >>> 16) & 0xFFFF, lightmap & 0xFFFF, 0.0F);
    }
#endif

    public RenderPass setupShaderBatchPass(MaterialProp materialProp, ShaderProp shaderProp, BatchType batchType, HackGlState materialState) {
        RenderPipeline      renderPipeline      = resolvePipeline(materialProp, batchType);
        TextureTransform    textureTransform;
#if MC_VERSION < "260200"
        OutputTarget        outputTarget;
#endif
        boolean             useOverlay;
        boolean             useLightmap;

        if (batchType == BatchType.INSTANCED) {
            textureTransform    = TextureTransform  .DEFAULT_TEXTURING;
#if MC_VERSION < "260200"
            outputTarget        = OutputTarget      .MAIN_TARGET;
#endif
            useOverlay          = false;
            useLightmap         = true;
        } else {
            RenderSetup renderSetup = materialProp  .getBlazeRenderType()  .state;

            textureTransform    = renderSetup.textureTransform;
#if MC_VERSION < "260200"
            outputTarget        = renderSetup.outputTarget;
#endif
            useOverlay          = renderSetup.useOverlay;
            useLightmap         = renderSetup.useLightmap;
        }

        Matrix4f modelViewMatrix =
#if MC_VERSION >= "260200"
                new Matrix4f(RenderSystem.getModelViewMatrixCopy()).copy();
#else
                new Matrix4f(RenderSystem.getModelViewMatrix()).copy();
#endif

        if (shaderProp.viewMatrix != null) {
            modelViewMatrix.multiply(shaderProp.viewMatrix);
        }

        if (materialProp.billboard) {
            AttrUtil.zeroRotation(modelViewMatrix);
        }

        GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms().writeTransform(
                modelViewMatrix.asMoj(),
#if MC_VERSION >= "260200"
                // renderpearl has no constant vertex attributes, so the material colour and the light
                // map (which used to be set as constant attributes) are handed to the shader here.
                materialColor(materialState),
                materialLight(materialState),
#else
                new Vector4f(1.0F, 1.0F, 1.0F, 1.0F),
                new Vector3f(),
#endif
#if MC_VERSION >= "260200"
                textureTransform.createMatrix()
#else
                textureTransform.getMatrix()
#endif
        );

#if MC_VERSION >= "260200"
        // The renderpearl backend (OpenGL or Vulkan) drives the frame graph; mods draw into the
        // main render target directly.
        RenderTarget    renderTarget    = Minecraft.getInstance().gameRenderer.mainRenderTarget();
#else
        RenderTarget    renderTarget    = outputTarget.getRenderTarget();
#endif
        AbstractTexture texture         = materialProp.getTexture();

#if MC_VERSION >= "260200"
        GpuTextureView colorTexture = renderTarget.getColorTextureView();
        GpuTextureView depthTexture = renderTarget.hasDepth() ? renderTarget.getDepthTextureView() : null;
#else
        GpuTextureView colorTexture = RenderSystem.outputColorTextureOverride != null ? RenderSystem.outputColorTextureOverride : renderTarget.getColorTextureView();
        GpuTextureView depthTexture = renderTarget.useDepth ? (RenderSystem.outputDepthTextureOverride != null ? RenderSystem.outputDepthTextureOverride : renderTarget.getDepthTextureView()) : null;
#endif

#if MC_VERSION >= "260200"
        // MC 26.3 keeps one render pass open for the whole level frame and the encoder rejects a
        // nested pass ("Close the existing render pass before creating a new one!"), so the batch is
        // drawn into the pass that is already open whenever there is one.
        RenderPass renderPass = RenderPassTracker.current();
        if (renderPass == null) {
            renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                    () -> "MTR Immediate draw for " + materialProp.shaderName,
                    colorTexture,
                    Optional.empty(),
                    depthTexture, OptionalDouble.empty()
            );
        }
#else
        RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "MTR Immediate draw for " + materialProp.shaderName,
                colorTexture,
                OptionalInt.empty(),
                depthTexture, OptionalDouble.empty()
        );
#endif

#if MC_VERSION >= "260200"
        renderPass.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline));
#else
        renderPass.setPipeline(renderPipeline);
#endif

        ScissorState scissorState = RenderSystem.getScissorStateForRenderTypeDraws();

        if (scissorState.enabled()) {
            renderPass.enableScissor(
                    scissorState.x      (),
                    scissorState.y      (),
                    scissorState.width  (),
                    scissorState.height ()
            );
        }

        renderPass.setUniform("DynamicTransforms", dynamicTransforms);

#if MC_VERSION >= "260200"
        renderPass.setUniform(
#else
        renderPass.bindTexture(
#endif
                "Sampler0",
                texture.getTextureView  (),
                texture.getSampler      ()
        );

        RenderSystem.bindDefaultUniforms(renderPass);

#if MC_VERSION >= "260200"
        if (useOverlay)     renderPass.setUniform("Sampler1", Minecraft.getInstance().gameRenderer.overlayTexture().getTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
        if (useLightmap)    renderPass.setUniform("Sampler2", Minecraft.getInstance().gameRenderer.lightmap(),                                   RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
#else
        if (useOverlay)     renderPass.bindTexture("Sampler1", Minecraft.getInstance().gameRenderer.overlayTexture  ().getTextureView(),    RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
        if (useLightmap)    renderPass.bindTexture("Sampler2", Minecraft.getInstance().gameRenderer.lightmap        (),                     RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
#endif

        return renderPass;
    }
}
