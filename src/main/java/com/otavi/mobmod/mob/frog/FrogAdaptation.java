package com.otavi.mobmod.mob.frog;

import com.otavi.mobmod.core.AdaptedMob;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.item.Items;

/**
 * The vanilla frog, adapted to the rules of the mod by {@link com.otavi.mobmod.mixin.FrogMixin}: a sex and a skin
 * variant, the info bar, regeneration and sleep, and a realistic size. Everything else is the game's own: model and
 * animations, sounds, the colors by biome, the tongue, its brain AI, frogspawn, loot, spawns and spawn egg.
 */
public final class FrogAdaptation {
    public static final AdaptedMob<Frog> MOB = new AdaptedMob<>("frog", EntityTypes.FROG, Items.SLIME_BALL);

    /**
     * About 0.2 blocks long: twice a real frog, like the meerkat, so it still reads in game. Tadpoles shrink with it,
     * or a frog would come out smaller than its own tadpole.
     */
    public static final double SCALE = 0.35;

    private FrogAdaptation() {
    }

    /**
     * True for the frog itself, false for any subclass another mod might add.
     */
    public static boolean isAdapted(Frog frog) {
        return frog.getType() == EntityTypes.FROG;
    }

    /**
     * Sets the size through the scale attribute, so hitbox and model shrink together. Runs after loading too: saved
     * attributes overwrite it, and frogs from worlds saved before the mod are still full size.
     */
    public static void applyScale(LivingEntity entity) {
        var scale = entity.getAttribute(Attributes.SCALE);
        if (scale != null) {
            scale.setBaseValue(SCALE);
        }
    }
}
