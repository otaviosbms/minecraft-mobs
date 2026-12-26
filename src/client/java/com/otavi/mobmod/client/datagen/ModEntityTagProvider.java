package com.otavi.mobmod.client.datagen;

import com.otavi.mobmod.core.ModMobs;
import com.otavi.mobmod.taming.AmuletTaming;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * The animals the taming amulet works on: the vanilla ones listed here, plus every animal of the mod, made from scratch
 * or adapted.
 */
public class ModEntityTagProvider extends FabricTagsProvider.EntityTypeTagsProvider {
    private static final List<EntityType<?>> VANILLA = List.of(
            EntityTypes.AXOLOTL, EntityTypes.BAT, EntityTypes.CAT, EntityTypes.CHICKEN, EntityTypes.COW,
            EntityTypes.DOLPHIN, EntityTypes.DONKEY, EntityTypes.SQUID, EntityTypes.GLOW_SQUID, EntityTypes.GOAT,
            EntityTypes.HORSE, EntityTypes.LLAMA, EntityTypes.MULE, EntityTypes.NAUTILUS, EntityTypes.OCELOT,
            EntityTypes.PANDA, EntityTypes.PARROT, EntityTypes.PIG, EntityTypes.POLAR_BEAR, EntityTypes.RABBIT,
            EntityTypes.SHEEP, EntityTypes.TURTLE, EntityTypes.WOLF);

    public ModEntityTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        var tag = this.builder(AmuletTaming.TAMEABLE);
        VANILLA.forEach(type -> tag.add(BuiltInRegistries.ENTITY_TYPE.getResourceKey(type).orElseThrow()));
        ModMobs.allAnimalTypes().forEach(type -> tag.add(BuiltInRegistries.ENTITY_TYPE.getResourceKey(type).orElseThrow()));
    }
}
