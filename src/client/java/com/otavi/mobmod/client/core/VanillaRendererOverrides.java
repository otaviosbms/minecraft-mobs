package com.otavi.mobmod.client.core;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The renderers of the adapted vanilla animals. The game's renderer registry already holds one for each of them and
 * takes no second entry, so these replace the vanilla ones when the renderers are created
 * (see {@link com.otavi.mobmod.client.mixin.EntityRenderersMixin}).
 */
public final class VanillaRendererOverrides {
    private static final Map<EntityType<?>, EntityRendererProvider<?>> OVERRIDES = new LinkedHashMap<>();

    private VanillaRendererOverrides() {
    }

    public static <T extends Entity> void put(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
        OVERRIDES.put(type, provider);
    }

    public static Map<EntityType<?>, EntityRenderer<?, ?>> apply(Map<EntityType<?>, EntityRenderer<?, ?>> vanilla,
                                                                 EntityRendererProvider.Context context) {
        var renderers = new HashMap<>(vanilla);
        OVERRIDES.forEach((type, provider) -> renderers.put(type, provider.create(context)));
        return renderers;
    }
}
