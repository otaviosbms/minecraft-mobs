package com.otavi.mobmod.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.otavi.mobmod.client.core.HasVanillaInfo;
import com.otavi.mobmod.client.core.VanillaInfoBar;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Puts the health bar over the vanilla animals in place of their name tag.
 */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    @Inject(method = "createRenderState(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;",
            at = @At("RETURN"))
    private void mobmod$extractInfo(Entity entity, float partialTick, CallbackInfoReturnable<EntityRenderState> cir) {
        var state = cir.getReturnValue();
        ((HasVanillaInfo) state).mobmod$setVanillaInfo(VanillaInfoBar.extract(entity, state));
    }

    @Inject(method = "submitNameDisplay(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("HEAD"), cancellable = true)
    private void mobmod$healthBar(EntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
                                  CameraRenderState camera, CallbackInfo ci) {
        var info = ((HasVanillaInfo) state).mobmod$vanillaInfo();
        if (info != null) {
            VanillaInfoBar.submit(state, info, poseStack, collector, camera);
            ci.cancel();
        }
    }
}
