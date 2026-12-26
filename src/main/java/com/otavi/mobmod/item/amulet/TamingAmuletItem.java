package com.otavi.mobmod.item.amulet;

import com.otavi.mobmod.MobMod;
import com.mojang.serialization.Codec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/**
 * The universal taming amulet. It has a number of charges, one for each new animal tamed. With none left it stays in
 * the inventory and still makes the tamed animals follow and be renamed; crafting it again with gold and amethyst
 * refills it.
 */
public class TamingAmuletItem extends Item {
    public static final int MAX_CHARGES = 5;
    public static final String CHARGES_TOOLTIP = "item.mobmod.taming_amulet.charges";

    public static final DataComponentType<Integer> CHARGES = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
            MobMod.id("amulet_charges"),
            DataComponentType.<Integer>builder()
                    .persistent(Codec.intRange(0, MAX_CHARGES))
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .build());

    private static final int BAR_PIXELS = 13;
    private static final int BAR_COLOR = 0x55FFEE;

    public TamingAmuletItem(Properties properties) {
        super(properties);
    }

    public static int charges(ItemStack stack) {
        return stack.getOrDefault(CHARGES, MAX_CHARGES);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable(CHARGES_TOOLTIP, charges(stack), MAX_CHARGES).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return charges(stack) < MAX_CHARGES;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round((float) BAR_PIXELS * charges(stack) / MAX_CHARGES);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }
}
