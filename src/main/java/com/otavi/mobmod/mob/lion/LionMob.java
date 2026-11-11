package com.otavi.mobmod.mob.lion;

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

public final class LionMob {
    public static final TagKey<Item> FOOD = TagKey.create(Registries.ITEM, MobMod.id("lion_food"));

    public static final MobDefinition<Lion> DEFINITION = MobDefinition.builder("lion", Lion::new, MobCategory.CREATURE)
            // About 1.1 blocks at the shoulder like a real lioness; males are 20% bigger (Lion.maleScaleBonus)
            .type(type -> type.sized(0.9f, 1.2f).eyeHeight(1.0f).clientTrackingRange(10))
            .attributes(Lion::createLionAttributes)
            .spawn(SpawnRule.animal(BiomeTags.IS_SAVANNA, 4, 2, 5))
            .name("Lion", "Leão")
            .food(FOOD, new Translation("Food for Lions", "Comida para Leões"),
                    Items.BEEF, Items.PORKCHOP, Items.MUTTON, Items.CHICKEN, Items.RABBIT)
            .loot(context -> LootTable.lootTable()
                    .withPool(LootPool.lootPool()
                            .setRolls(ContextIntProviders.exactly(1))
                            .add(LootItem.lootTableItem(Items.LEATHER)
                                    .apply(SetItemCountFunction.setCount(ContextIntProviders.between(0, 2)))
                                    .apply(EnchantedCountIncreaseFunction.lootingMultiplier(context.enchantments(), ContextFloatProviders.between(0.0F, 1.0F))))))
            .spawnEggAfter(Items.OCELOT_SPAWN_EGG)
            .build();

    public static final EntityType<Lion> TYPE = DEFINITION.type();

    private LionMob() {
    }
}
