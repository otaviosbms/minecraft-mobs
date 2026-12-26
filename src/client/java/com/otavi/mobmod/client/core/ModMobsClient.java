package com.otavi.mobmod.client.core;

import net.minecraft.core.registries.BuiltInRegistries;
import com.otavi.mobmod.MobMod;
import com.otavi.mobmod.client.mob.armadillo.ArmadilloClient;
import com.otavi.mobmod.client.mob.camel.CamelClient;
import com.otavi.mobmod.client.mob.chimpanzee.ChimpanzeeClient;
import com.otavi.mobmod.client.mob.elephant.ElephantClient;
import com.otavi.mobmod.client.mob.fox.FoxClient;
import com.otavi.mobmod.client.mob.frog.FrogClient;
import com.otavi.mobmod.client.mob.kangaroo.KangarooClient;
import com.otavi.mobmod.client.mob.lion.LionClient;
import com.otavi.mobmod.client.mob.meerkat.MeerkatClient;
import com.otavi.mobmod.client.mob.sealion.SeaLionClient;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.List;
import java.util.function.Supplier;

/**
 * Client counterpart of {@link com.otavi.mobmod.core.ModMobs}: one entry per mob.
 */
public final class ModMobsClient {
    public static final List<ClientMob> ALL = List.of(
            new ElephantClient(),
            new ChimpanzeeClient(),
            new MeerkatClient(),
            new SeaLionClient(),
            new LionClient(),
            new KangarooClient(),
            // Adapted vanilla animals
            new CamelClient(),
            new ArmadilloClient(),
            new FoxClient(),
            new FrogClient()
    );

    private ModMobsClient() {
    }

    public static void init() {
        var registrar = new ClientMob.Registrar() {
            @Override
            public void layer(ModelLayerLocation layer, Supplier<LayerDefinition> definition) {
                ModelLayerRegistry.registerModelLayer(layer, definition::get);
            }

            @Override
            public <T extends Entity> void renderer(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
                // The game already has a renderer for its own animals: the adapted ones replace it
                if (BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace().equals(MobMod.MOD_ID)) {
                    EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, type, provider);
                } else {
                    VanillaRendererOverrides.put(type, provider);
                }
            }
        };
        ALL.forEach(mob -> mob.register(registrar));
        VanillaVariantTextures.init();
    }
}
