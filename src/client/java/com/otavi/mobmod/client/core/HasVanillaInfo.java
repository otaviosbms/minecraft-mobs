package com.otavi.mobmod.client.core;

import org.jetbrains.annotations.Nullable;

/**
 * Added to every render state by a mixin, to carry the {@link VanillaInfoBar} from extraction to drawing.
 */
public interface HasVanillaInfo {
    @Nullable
    MobTraitsRenderData mobmod$vanillaInfo();

    void mobmod$setVanillaInfo(@Nullable MobTraitsRenderData info);
}
