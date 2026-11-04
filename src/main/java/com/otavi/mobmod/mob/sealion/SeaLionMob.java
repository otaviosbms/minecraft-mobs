package com.otavi.mobmod.mob.sealion;

import com.otavi.mobmod.MobMod;
import com.otavi.mobmod.core.MobDefinition;
import com.otavi.mobmod.core.SpawnRule;
import com.otavi.mobmod.core.Translation;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public final class SeaLionMob {
    public static final TagKey<Item> FOOD = TagKey.create(Registries.ITEM, MobMod.id("sea_lion_food"));

    public static final MobDefinition<SeaLion> DEFINITION = MobDefinition.builder("sea_lion", SeaLion::new, MobCategory.CREATURE)
            // About 2.6 blocks long from nose to flippers; the hitbox covers the middle of the body.
            // Males are 35% bigger (SeaLion.maleScaleBonus)
            .type(type -> type.sized(1.1f, 0.85f).eyeHeight(0.7f).clientTrackingRange(10))
            .attributes(SeaLion::createSeaLionAttributes)
            .spawn(SpawnRule.animal(BiomeTags.IS_BEACH, 8, 2, 5, SeaLion::checkSeaLionSpawnRules))
            .name("Sea Lion", "Leão-marinho")
            .food(FOOD, new Translation("Food for Sea Lions", "Comida para Leões-marinhos"), Items.COD, Items.SALMON)
            .spawnEggAfter(Items.SALMON_SPAWN_EGG)
            .build();

    public static final EntityType<SeaLion> TYPE = DEFINITION.type();

    private SeaLionMob() {
    }
}
