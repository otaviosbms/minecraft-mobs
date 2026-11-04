package com.otavi.mobmod.client.mob.fox;

import com.otavi.mobmod.client.core.HasMobTraits;
import com.otavi.mobmod.client.core.MobTraitsRenderData;
import net.minecraft.client.renderer.entity.state.FoxRenderState;

/**
 * The vanilla fox state, so the vanilla models and the held item layer can use it, plus the data of the mod.
 */
public class ModFoxRenderState extends FoxRenderState implements HasMobTraits {
    public final MobTraitsRenderData traits = new MobTraitsRenderData();

    @Override
    public MobTraitsRenderData traits() {
        return this.traits;
    }
}
