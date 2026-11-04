package com.otavi.mobmod.mob.fox;

import com.otavi.mobmod.core.AdaptedMob;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.item.Items;

/**
 * The vanilla fox, adapted to the rules of the mod by {@link com.otavi.mobmod.mixin.FoxMixin}: a sex and a skin variant,
 * the info bar, regeneration and a visible sleep. Everything else is the game's own: model and animations, sounds, the
 * red and snow foxes, hunting and pouncing, the item in its mouth, trust, loot, spawns and spawn egg.
 * <p>
 * It is the one exception to sleeping at night: it keeps the vanilla habit of sleeping by day, in the shade.
 */
public final class FoxAdaptation {
    public static final AdaptedMob<Fox> MOB = new AdaptedMob<>("fox", EntityTypes.FOX, Items.SWEET_BERRIES);

    private FoxAdaptation() {
    }

    /**
     * True for the fox itself, false for any subclass another mod might add.
     */
    public static boolean isAdapted(Fox fox) {
        return fox.getType() == EntityTypes.FOX;
    }
}
