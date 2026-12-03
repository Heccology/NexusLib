package net.hecco.nexuslib.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexBuffer;
import net.hecco.nexuslib.lib.util.NLParticleRenderTypes;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleRenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ParticleEngine.class)
public class CloudParticleEngineMixin {
    @Unique
    private static VertexBuffer nexuslib$cloudParticleBuffer;

    @WrapOperation(method = "render(Lnet/minecraft/client/renderer/LightTexture;Lnet/minecraft/client/Camera;FLnet/minecraft/client/renderer/culling/Frustum;Ljava/util/function/Predicate;)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/BufferUploader;drawWithShader(Lcom/mojang/blaze3d/vertex/MeshData;)V"))
    private void nexuslib$cloudParticleDepthMask(MeshData meshData, Operation<Void> original, @Local ParticleRenderType particleRenderType) {
        if (particleRenderType == NLParticleRenderTypes.PARTICLE_SHEET_CLOUD) {
            if (nexuslib$cloudParticleBuffer == null) {
                nexuslib$cloudParticleBuffer = new VertexBuffer(VertexBuffer.Usage.DYNAMIC);
            }
            nexuslib$cloudParticleBuffer.bind();
            nexuslib$cloudParticleBuffer.upload(meshData);
            RenderSystem.depthMask(false);
            nexuslib$cloudParticleBuffer.drawWithShader(RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(), RenderSystem.getShader());

            RenderSystem.colorMask(false, false, false, false);
            RenderSystem.depthMask(true);
            nexuslib$cloudParticleBuffer.drawWithShader(RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(), RenderSystem.getShader());

            RenderSystem.colorMask(true, true, true, true);
            VertexBuffer.unbind();
        } else {
            original.call(meshData);
        }
    }
}
