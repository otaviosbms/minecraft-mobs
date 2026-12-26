package com.otavi.mobmod.client.mixin;

import com.otavi.mobmod.client.core.HasVanillaInfo;
import com.otavi.mobmod.client.core.MobTraitsRenderData;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityRenderState.class)
public abstract class EntityRenderStateMixin implements HasVanillaInfo {
    @Unique
    @Nullable
    private MobTraitsRenderData mobmod$info;

    @Override
    public MobTraitsRenderData mobmod$vanillaInfo() {
        return this.mobmod$info;
    }

    @Override
    public void mobmod$setVanillaInfo(@Nullable MobTraitsRenderData info) {
        this.mobmod$info = info;
    }
}
