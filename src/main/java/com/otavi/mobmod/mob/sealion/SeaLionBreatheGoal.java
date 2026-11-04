package com.otavi.mobmod.mob.sealion;

import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * Running out of air, the sea lion swims straight up and floats at the surface until it has its breath back. With
 * something overhead (a ceiling of ice, a cave) it heads for the shore instead.
 * <p>
 * The vanilla BreathAirGoal does not work here: it paths to the air above the water, which amphibious navigation
 * refuses to reach, so the animal would drown looking at the surface.
 */
public class SeaLionBreatheGoal extends Goal {
    /**
     * Comes up with 20 s of air left and stays until it has 50 s (air comes back four times faster than it goes).
     */
    private static final int LOW_AIR = 400;
    private static final int RECOVERED_AIR = 1000;
    private static final double RISE_ACCELERATION = 0.04;
    private static final int BLOCKED_COOLDOWN = 100;

    private final SeaLion seaLion;
    private int blockedCooldown;

    public SeaLionBreatheGoal(SeaLion seaLion) {
        this.seaLion = seaLion;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (this.blockedCooldown > 0) {
            this.blockedCooldown--;
            return false;
        }
        return this.seaLion.isUnderWater() && this.seaLion.getAirSupply() < LOW_AIR;
    }

    @Override
    public boolean canContinueToUse() {
        return this.blockedCooldown == 0 && this.seaLion.isInWater() && this.seaLion.getAirSupply() < RECOVERED_AIR;
    }

    @Override
    public void start() {
        this.seaLion.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (!this.seaLion.isUnderWater()) {
            return;
        }
        if (this.seaLion.verticalCollision && !this.seaLion.onGround()) {
            this.blockedCooldown = BLOCKED_COOLDOWN;
            this.seaLion.requestCommute();
            return;
        }
        this.seaLion.setDeltaMovement(this.seaLion.getDeltaMovement().add(0.0, RISE_ACCELERATION, 0.0));
    }
}
