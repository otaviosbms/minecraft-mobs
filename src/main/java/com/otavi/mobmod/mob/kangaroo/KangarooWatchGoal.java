package com.otavi.mobmod.mob.kangaroo;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * The kangaroo stops, stands up tall on its hind feet and tail and keeps watch: it stares at a nearby player or looks
 * around, its ears turning. Any goal with a higher priority (fleeing, fighting, food, breeding) brings it back down.
 */
public class KangarooWatchGoal extends Goal {
    /**
     * Average ticks between two watches: every 25 s alone, every 5 s with a player within {@link #PLAYER_RANGE}.
     */
    static final int CHANCE = 500;
    static final int CHANCE_WITH_PLAYER = 100;
    static final double PLAYER_RANGE = 12.0;
    /**
     * A watch lasts 4 to 10 seconds.
     */
    private static final int DURATION_MIN = 80;
    private static final int DURATION_MAX = 200;

    private final Kangaroo kangaroo;
    private int ticksLeft;
    private int nextScan;
    @Nullable
    private Player watched;

    public KangarooWatchGoal(Kangaroo kangaroo) {
        this.kangaroo = kangaroo;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (!this.canWatch()) {
            return false;
        }
        if (this.kangaroo.consumeWatchRequest()) {
            return true;
        }
        Player player = this.nearestPlayer();
        return this.kangaroo.getRandom().nextInt(player != null ? CHANCE_WITH_PLAYER : CHANCE) == 0;
    }

    @Override
    public boolean canContinueToUse() {
        return this.ticksLeft > 0 && this.canWatch();
    }

    private boolean canWatch() {
        return this.kangaroo.onGround() && !this.kangaroo.isInWater() && !this.kangaroo.isInLove() && !this.kangaroo.isAsleep()
                && this.kangaroo.getTarget() == null && !this.kangaroo.isLeashed();
    }

    @Override
    public void start() {
        this.ticksLeft = DURATION_MIN + this.kangaroo.getRandom().nextInt(DURATION_MAX - DURATION_MIN + 1);
        this.nextScan = 0;
        this.kangaroo.getNavigation().stop();
        this.kangaroo.setStanding(true);
    }

    @Override
    public void stop() {
        this.kangaroo.setStanding(false);
        this.watched = null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.ticksLeft--;
        if (this.kangaroo.tickCount % 10 == 0) {
            this.watched = this.nearestPlayer();
        }
        if (this.watched != null) {
            this.kangaroo.getLookControl().setLookAt(this.watched, 30.0F, 30.0F);
            return;
        }
        // Nobody around: turn the head to a new direction every 1 to 2.5 seconds
        if (--this.nextScan <= 0) {
            this.nextScan = 20 + this.kangaroo.getRandom().nextInt(30);
            double angle = this.kangaroo.getRandom().nextDouble() * Math.PI * 2.0;
            this.kangaroo.getLookControl().setLookAt(this.kangaroo.getX() + Math.cos(angle) * 6.0, this.kangaroo.getEyeY() + 0.5,
                    this.kangaroo.getZ() + Math.sin(angle) * 6.0);
        }
    }

    @Nullable
    private Player nearestPlayer() {
        Player player = this.kangaroo.level().getNearestPlayer(this.kangaroo, PLAYER_RANGE);
        return player != null && !player.isSpectator() ? player : null;
    }
}
