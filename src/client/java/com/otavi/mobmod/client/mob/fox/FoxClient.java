package com.otavi.mobmod.client.mob.fox;

import com.otavi.mobmod.client.core.ClientMob;
import com.otavi.mobmod.client.core.VanillaSkinSpec;
import com.otavi.mobmod.client.core.VanillaVariantTextures;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.fox.Fox;

import java.util.List;

/**
 * Client side of the adapted fox: its renderer replaces the vanilla one, and its skin variants are made from the game's
 * fox textures. The game has eight of them, for red and snow foxes, awake and asleep, adults and cubs.
 * <p>
 * The eyes closed while it sleeps are already painted in the vanilla sleeping textures, so there are no eyelid parts.
 */
public final class FoxClient implements ClientMob {
    /**
     * Adult pupils: one dark pixel on each side of the snout-side face of the head, on row 14.
     */
    private static final List<VanillaSkinSpec.Pixel> ADULT_EYES = List.of(px(7, 14), px(14, 14));
    /**
     * Cub pupils: one dark pixel on row 7.
     */
    private static final List<VanillaSkinSpec.Pixel> BABY_EYES = List.of(px(6, 7), px(9, 7));
    /**
     * A bit darker than the other adapted animals: its light belly and muzzle would otherwise read as brown.
     */
    private static final int MELANISTIC_DARK = 0x0F0B09;
    private static final int MELANISTIC_LIGHT = 0x3F2F25;

    private static final VanillaSkinSpec RED = spec("fox", ADULT_EYES);
    private static final VanillaSkinSpec RED_SLEEP = spec("fox_sleep", List.of());
    private static final VanillaSkinSpec SNOW = spec("fox_snow", ADULT_EYES);
    private static final VanillaSkinSpec SNOW_SLEEP = spec("fox_snow_sleep", List.of());
    private static final VanillaSkinSpec RED_BABY = spec("fox_baby", BABY_EYES);
    private static final VanillaSkinSpec RED_SLEEP_BABY = spec("fox_sleep_baby", List.of());
    private static final VanillaSkinSpec SNOW_BABY = spec("fox_snow_baby", BABY_EYES);
    private static final VanillaSkinSpec SNOW_SLEEP_BABY = spec("fox_snow_sleep_baby", List.of());

    @Override
    public void register(Registrar registrar) {
        registrar.renderer(EntityTypes.FOX, ModFoxRenderer::new);
        for (var spec : List.of(RED, RED_SLEEP, SNOW, SNOW_SLEEP, RED_BABY, RED_SLEEP_BABY, SNOW_BABY, SNOW_SLEEP_BABY)) {
            VanillaVariantTextures.register(spec);
        }
    }

    static VanillaSkinSpec skin(Fox.Variant variant, boolean sleeping, boolean baby) {
        if (variant == Fox.Variant.SNOW) {
            if (baby) {
                return sleeping ? SNOW_SLEEP_BABY : SNOW_BABY;
            }
            return sleeping ? SNOW_SLEEP : SNOW;
        }
        if (baby) {
            return sleeping ? RED_SLEEP_BABY : RED_BABY;
        }
        return sleeping ? RED_SLEEP : RED;
    }

    private static VanillaSkinSpec spec(String texture, List<VanillaSkinSpec.Pixel> eyes) {
        return new VanillaSkinSpec(Identifier.withDefaultNamespace("textures/entity/fox/" + texture + ".png"), "fox/" + texture, eyes, 0, 0, List.of(), MELANISTIC_DARK, MELANISTIC_LIGHT);
    }

    private static VanillaSkinSpec.Pixel px(int x, int y) {
        return new VanillaSkinSpec.Pixel(x, y);
    }
}
