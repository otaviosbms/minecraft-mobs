package com.otavi.mobmod.client.datagen;

import com.otavi.mobmod.MobMod;
import com.otavi.mobmod.core.ModItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Blocks;

import java.util.concurrent.CompletableFuture;

/**
 * The taming amulet: an expensive recipe to make it and a cheap one to refill its charges.
 */
public class ModRecipeProvider extends FabricRecipeProvider {
    public ModRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes,
                                                  BootstrapContext<Advancement> advancements) {
        return new RecipeProvider(recipes, advancements) {
            @Override
            public void buildRecipes() {
                this.shaped(RecipeCategory.TOOLS, ModItems.TAMING_AMULET)
                        .define('G', Blocks.GOLD_BLOCK)
                        .define('H', Items.HEART_OF_THE_SEA)
                        .define('A', Items.AMETHYST_SHARD)
                        .define('T', Items.TOTEM_OF_UNDYING)
                        .define('D', Items.DIAMOND)
                        .pattern("GHG")
                        .pattern("ATA")
                        .pattern("GDG")
                        .unlockedBy("has_heart_of_the_sea", this.has(Items.HEART_OF_THE_SEA))
                        .save(this.output, key("taming_amulet"));
                this.shapeless(RecipeCategory.TOOLS, ModItems.TAMING_AMULET)
                        .requires(ModItems.TAMING_AMULET)
                        .requires(Items.GOLD_INGOT, 2)
                        .requires(Items.AMETHYST_SHARD)
                        .unlockedBy("has_taming_amulet", this.has(ModItems.TAMING_AMULET))
                        .save(this.output, key("taming_amulet_refill"));
            }
        };
    }

    private static ResourceKey<Recipe<?>> key(String name) {
        return ResourceKey.create(Registries.RECIPE, MobMod.id(name));
    }

    @Override
    public String getName() {
        return "Mob mod recipes";
    }
}
