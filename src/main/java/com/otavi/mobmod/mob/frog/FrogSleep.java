package com.otavi.mobmod.mob.frog;

import com.otavi.mobmod.entity.traits.ModCreature;
import com.otavi.mobmod.entity.traits.SleepSchedule;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.animal.frog.Frog;

/**
 * Sleep for the frog, whose AI is a vanilla brain instead of goals, so the {@link com.otavi.mobmod.entity.goal.SleepGoal}
 * cannot run. Same {@link SleepSchedule} as every other animal. The frog already sits low, so it simply stays where it
 * is: {@link com.otavi.mobmod.mixin.FrogMixin} skips its brain while it sleeps, so it does not walk, jump or croak.
 */
public final class FrogSleep {
    private final SleepSchedule schedule = new SleepSchedule();

    /**
     * Every server tick, before the vanilla AI.
     */
    public void tick(Frog frog) {
        ModCreature creature = (ModCreature) frog;
        if (creature.isAsleep()) {
            stayStill(frog);
            if (this.schedule.isTimeToWakeUp(frog)) {
                creature.wakeUp();
            }
        } else if (creature.canSleep() && SleepSchedule.isTimeToSleep(frog)) {
            creature.fallAsleep();
        }
    }

    /**
     * Falls asleep right now: drops whatever it was doing with its tongue or its voice.
     */
    public boolean fallAsleepNow(Frog frog) {
        if (!((ModCreature) frog).mobmod$traits().fallAsleep()) {
            return false;
        }
        this.schedule.start();
        frog.eraseTongueTarget();
        frog.setPose(Pose.STANDING);
        stayStill(frog);
        return true;
    }

    /**
     * The move control runs on its own and keeps going to the last place the brain sent it to.
     */
    private static void stayStill(Frog frog) {
        frog.getNavigation().stop();
        frog.getMoveControl().setWantedPosition(frog.getX(), frog.getY(), frog.getZ(), 0.0);
    }
}
