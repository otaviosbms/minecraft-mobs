package com.otavi.mobmod.mob.lion;

import com.otavi.mobmod.entity.traits.SleepSchedule;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * Lions rest most of the day. Like every animal of the mod they sleep at night ({@link SleepSchedule}), and they also
 * nap through the hottest hours, from late morning to early afternoon (game time 5000 to 9000, noon is 6000).
 * <p>
 * Each lion lies down at a random moment once it is time, and checks now and then whether it is time to get up, so a
 * pride does not go down or get up all at once. Being hurt, getting a target or anything else that keeps an animal
 * from sleeping wakes it up right away.
 */
public class LionSleepGoal extends Goal {
    public static final int NAP_START = 5000;
    public static final int NAP_END = 9000;

    private final Lion lion;
    private int checkTicks;

    public LionSleepGoal(Lion lion) {
        this.lion = lion;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    /**
     * Night, or the noon nap.
     */
    private boolean isRestTime() {
        long time = Math.floorMod(this.lion.level().getOverworldClockTime(), 24000L);
        return this.lion.level().isDarkOutside() || (time >= NAP_START && time < NAP_END);
    }

    @Override
    public boolean canUse() {
        if (!this.lion.canSleep()) {
            return false;
        }
        // Already asleep: put to sleep by a test, or the world was saved while it slept
        return this.lion.isAsleep() || (this.isRestTime() && this.lion.getRandom().nextInt(SleepSchedule.NIGHT_CHANCE) == 0);
    }

    @Override
    public boolean canContinueToUse() {
        return this.lion.isAsleep() && this.lion.canSleep();
    }

    @Override
    public void start() {
        this.checkTicks = SleepSchedule.CHECK_TICKS;
        this.lion.fallAsleep();
    }

    @Override
    public void stop() {
        this.lion.wakeUp();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.lion.getNavigation().stop();
        if (--this.checkTicks <= 0) {
            this.checkTicks = SleepSchedule.CHECK_TICKS;
            if (!this.isRestTime()) {
                this.lion.wakeUp();
            }
        }
    }
}
