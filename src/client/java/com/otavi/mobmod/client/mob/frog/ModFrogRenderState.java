package com.otavi.mobmod.client.mob.frog;

import com.otavi.mobmod.client.core.HasMobTraits;
import com.otavi.mobmod.client.core.MobTraitsRenderData;
import net.minecraft.client.renderer.entity.state.FrogRenderState;

/**
 * The vanilla frog state, so the vanilla model can use it, plus the data of the mod.
 */
public class ModFrogRenderState extends FrogRenderState implements HasMobTraits {
    public final MobTraitsRenderData traits = new MobTraitsRenderData();

    @Override
    public MobTraitsRenderData traits() {
        return this.traits;
    }
}
