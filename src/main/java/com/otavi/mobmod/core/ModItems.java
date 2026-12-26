package com.otavi.mobmod.core;

import com.otavi.mobmod.MobMod;
import com.otavi.mobmod.item.amulet.TamingAmuletItem;
import com.otavi.mobmod.item.feces.FecesItem;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.DispenserBlock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/**
 * Items that are not spawn eggs (spawn eggs come from each {@link MobDefinition}). Datagen generates their names and
 * flat item models from this list, so their only hand-made asset is the texture at textures/item/&lt;name&gt;.png.
 */
public final class ModItems {
    private static final List<Entry> ENTRIES = new ArrayList<>();
    public static final List<Entry> ALL = Collections.unmodifiableList(ENTRIES);

    /**
     * Thrown by chimpanzees (and players) like a snowball.
     */
    public static final Item FECES = register("feces", FecesItem::new, new Item.Properties().stacksTo(16),
            new Translation("Feces", "Fezes"), CreativeModeTabs.COMBAT, Items.SNOWBALL);

    /**
     * Tames any animal of the tag {@code mobmod:amulet_tameable}; crafted only from rare items.
     */
    public static final Item TAMING_AMULET = register("taming_amulet", TamingAmuletItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
                    .component(TamingAmuletItem.CHARGES, TamingAmuletItem.MAX_CHARGES)
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true),
            new Translation("Taming Amulet", "Amuleto de Domesticação"), CreativeModeTabs.TOOLS_AND_UTILITIES, Items.NAME_TAG);

    public record Entry(Item item, Translation name, ResourceKey<CreativeModeTab> tab, Item after) {
    }

    private ModItems() {
    }

    public static void init() {
        for (var entry : ALL) {
            CreativeModeTabEvents.modifyOutputEvent(entry.tab()).register(output -> output.insertAfter(entry.after(), entry.item()));
        }
        DispenserBlock.registerProjectileBehavior(FECES);
    }

    private static <I extends Item> I register(String name, Function<Item.Properties, I> factory, Item.Properties properties,
                                               Translation translation, ResourceKey<CreativeModeTab> tab, Item after) {
        var key = ResourceKey.create(Registries.ITEM, MobMod.id(name));
        I item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
        ENTRIES.add(new Entry(item, translation, tab, after));
        return item;
    }
}
