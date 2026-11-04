package com.otavi.mobmod.mob.sealion;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * The sea lion stops, sits up on its hind flippers and claps its front flippers, barking now and then and looking at
 * the player nearby. Any goal with a higher priority (fleeing, fighting, food, breeding) makes it drop back down.
 */
public class SeaLionClapGoal extends Goal {
    /**
     * Average ticks between two shows: every 5 min alone, every minute with a player within {@link #PLAYER_RANGE}.
     */
    static final int CHANCE = 6000;
    static final int CHANCE_WITH_PLAYER = 1200;
    static final double PLAYER_RANGE = 10.0;
    /**
     * A show lasts 5 to 10 seconds.
     */
    private static final int DURATION_MIN = 100;
    private static final int DURATION_MAX = 200;
    /**
     * A bark on average every 1.5 s while it claps.
     */
    private static final int BARK_CHANCE = 30;

    private final SeaLion seaLion;
    private int ticksLeft;
    @Nullable
    private Player audience;

    public SeaLionClapGoal(SeaLion seaLion) {
        this.seaLion = seaLion;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (!this.canClap()) {
            return false;
        }
        if (this.seaLion.consumeClapRequest()) {
            return true;
        }
        return this.seaLion.getRandom().nextInt(this.nearestPlayer() != null ? CHANCE_WITH_PLAYER : CHANCE) == 0;
    }

    @Override
    public boolean canContinueToUse() {
        return this.ticksLeft > 0 && this.canClap();
    }

    private boolean canClap() {
        return this.seaLion.onGround() && !this.seaLion.isInWater() && !this.seaLion.isAsleep() && !this.seaLion.isInLove()
                && this.seaLion.getTarget() == null && !this.seaLion.isLeashed();
    }

    @Override
    public void start() {
        this.ticksLeft = DURATION_MIN + this.seaLion.getRandom().nextInt(DURATION_MAX - DURATION_MIN + 1);
        this.seaLion.getNavigation().stop();
        this.seaLion.setClapping(true);
    }

    @Override
    public void stop() {
        this.seaLion.setClapping(false);
        this.audience = null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.ticksLeft--;
        if (this.seaLion.tickCount % 10 == 0) {
            this.audience = this.nearestPlayer();
        }
        if (this.audience != null) {
            this.seaLion.getLookControl().setLookAt(this.audience, 30.0F, 30.0F);
        }
        if (this.seaLion.getClapTicks() > 0 && this.seaLion.getRandom().nextInt(BARK_CHANCE) == 0) {
            this.seaLion.playAmbientSound();
        }
    }

    @Nullable
    private Player nearestPlayer() {
        Player player = this.seaLion.level().getNearestPlayer(this.seaLion, PLAYER_RANGE);
        return player != null && !player.isSpectator() ? player : null;
    }
}
