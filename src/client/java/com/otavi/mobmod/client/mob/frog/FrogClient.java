package com.otavi.mobmod.client.mob.frog;

import com.otavi.mobmod.client.core.ClientMob;
import com.otavi.mobmod.client.core.VanillaSkinSpec;
import com.otavi.mobmod.client.core.VanillaVariantTextures;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Client side of the adapted frog: its renderer replaces the vanilla one, and its skin variants are made from the
 * game's three frog textures (temperate, warm and cold, by biome).
 */
public final class FrogClient implements ClientMob {
    public static final ModelLayerLocation LAYER = ClientMob.layer("frog");

    /**
     * The dark pixels on the bottom row of the sides of both eyes.
     */
    private static final List<VanillaSkinSpec.Pixel> EYES = List.of(px(2, 4), px(3, 4), px(4, 4), px(4, 9), px(5, 9), px(6, 9));

    /**
     * Skin of each vanilla texture, by the path the frog variant gives.
     */
    private static final Map<Identifier, VanillaSkinSpec> SKINS = Stream.of("frog_temperate", "frog_warm", "frog_cold")
            .map(FrogClient::spec)
            .collect(Collectors.toMap(VanillaSkinSpec::source, spec -> spec));

    @Override
    public void register(Registrar registrar) {
        registrar.layer(LAYER, ModFrogModel::createLayer);
        registrar.renderer(EntityTypes.FROG, ModFrogRenderer::new);
        SKINS.values().forEach(VanillaVariantTextures::register);
    }

    @Nullable
    static VanillaSkinSpec skin(Identifier texture) {
        return SKINS.get(texture);
    }

    private static VanillaSkinSpec spec(String texture) {
        // The fur color for the eyelids comes from the top of the eye
        return new VanillaSkinSpec(Identifier.withDefaultNamespace("textures/entity/frog/" + texture + ".png"), "frog/" + texture,
                EYES, 4, 0, List.of(ModFrogModel.EYELID_UV));
    }

    private static VanillaSkinSpec.Pixel px(int x, int y) {
        return new VanillaSkinSpec.Pixel(x, y);
    }
}
