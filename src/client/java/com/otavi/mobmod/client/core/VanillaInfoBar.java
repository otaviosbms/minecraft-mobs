package com.otavi.mobmod.client.core;

import com.mojang.blaze3d.vertex.PoseStack;
import com.otavi.mobmod.entity.traits.ModCreature;
import com.otavi.mobmod.taming.AmuletTaming;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.animal.AgeableWaterCreature;
import org.jetbrains.annotations.Nullable;

/**
 * The {@link MobInfoBar} of the vanilla animals the mod does not adapt: just the health bar, plus the name the player
 * gave it, since they have no sexes. The adapted ones and the animals of the mod get theirs from their own renderer
 * ({@link ModMobRenderer}).
 */
public final class VanillaInfoBar {
    private VanillaInfoBar() {
    }

    private static boolean isVanillaAnimal(Entity entity) {
        return entity instanceof Mob mob && ModCreature.of(mob) == null
                && (mob instanceof Animal || mob instanceof AgeableWaterCreature || mob instanceof WaterAnimal
                || mob instanceof Bat || mob.is(AmuletTaming.TAMEABLE));
    }

    /**
     * What to draw over the entity, or {@code null} to leave its name tag to the game.
     */
    @Nullable
    public static MobTraitsRenderData extract(Entity entity, EntityRenderState state) {
        if (!isVanillaAnimal(entity) || !(state instanceof LivingEntityRenderState living)) {
            return null;
        }
        var mob = (Mob) entity;
        var traits = new MobTraitsRenderData();
        traits.health = mob.getHealth();
        traits.maxHealth = mob.getMaxHealth();
        traits.customName = mob.getCustomName();
        traits.showInfoBar = MobInfoBar.shouldShow(mob, living);
        return traits;
    }

    public static void submit(EntityRenderState state, MobTraitsRenderData traits, PoseStack poseStack, SubmitNodeCollector collector,
                              CameraRenderState camera) {
        if (traits.showInfoBar) {
            MobInfoBar.submit((LivingEntityRenderState) state, traits, poseStack, collector, camera);
        }
    }
}
