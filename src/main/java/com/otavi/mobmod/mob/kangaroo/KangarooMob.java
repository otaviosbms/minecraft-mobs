package com.otavi.mobmod.mob.kangaroo;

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
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

public final class KangarooMob {
    public static final TagKey<Item> FOOD = TagKey.create(Registries.ITEM, MobMod.id("kangaroo_food"));

    public static final MobDefinition<Kangaroo> DEFINITION = MobDefinition.builder("kangaroo", Kangaroo::new, MobCategory.CREATURE)
            // About 1.2 blocks to the top of the head in its usual crouch, like a female red kangaroo; males are 30%
            // bigger (Kangaroo.maleScaleBonus)
            .type(type -> type.sized(0.8f, 1.25f).eyeHeight(1.05f).clientTrackingRange(10))
            .attributes(Kangaroo::createKangarooAttributes)
            .spawn(SpawnRule.animal(BiomeTags.IS_SAVANNA, 6, 2, 5))
            .name("Kangaroo", "Canguru")
            .food(FOOD, new Translation("Food for Kangaroos", "Comida para Cangurus"), Items.WHEAT, Items.SHORT_GRASS, Items.FERN)
            .loot(context -> LootTable.lootTable()
                    .withPool(LootPool.lootPool()
                            .setRolls(ContextIntProviders.exactly(1))
                            .add(LootItem.lootTableItem(Items.LEATHER)
                                    .apply(SetItemCountFunction.setCount(ContextIntProviders.between(0, 2)))
                                    .apply(EnchantedCountIncreaseFunction.lootingMultiplier(context.enchantments(), ContextFloatProviders.between(0.0F, 1.0F))))))
            .spawnEggAfter(Items.IRON_GOLEM_SPAWN_EGG)
            .build();

    public static final EntityType<Kangaroo> TYPE = DEFINITION.type();

    private KangarooMob() {
    }
}
