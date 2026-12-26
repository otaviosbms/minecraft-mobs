package com.otavi.mobmod.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.otavi.mobmod.client.core.VanillaRendererOverrides;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;

@Mixin(EntityRenderers.class)
public abstract class EntityRenderersMixin {
    @ModifyReturnValue(method = "createEntityRenderers", at = @At("RETURN"))
    private static Map<EntityType<?>, EntityRenderer<?, ?>> mobmod$adaptedRenderers(
            Map<EntityType<?>, EntityRenderer<?, ?>> renderers, EntityRendererProvider.Context context) {
        return VanillaRendererOverrides.apply(renderers, context);
    }
}
