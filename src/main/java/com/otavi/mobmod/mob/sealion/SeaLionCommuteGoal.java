package com.otavi.mobmod.mob.sealion;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.function.Predicate;

/**
 * The sea lion's day: it rests on the sand for a while, goes for a swim, comes back. At dusk it heads ashore, since it
 * only sleeps on land. Far from any water, or out in the open ocean, it stays where it is and looks again later.
 */
public class SeaLionCommuteGoal extends Goal {
    private static final int SEARCH_RANGE = 20;
    private static final int SEARCH_HEIGHT = 5;
    /**
     * Gives up on a trip after 30 s (something blocks the way) and looks again 5 s after finding no destination.
     */
    private static final int MAX_TRIP_TICKS = 600;
    private static final int RETRY_TICKS = 100;
    /**
     * On land for 30 to 60 s, in the water for 1 to 2 min.
     */
    private static final int LAND_STAY_MIN = 600;
    private static final int LAND_STAY_MAX = 1200;
    private static final int WATER_STAY_MIN = 1200;
    private static final int WATER_STAY_MAX = 2400;

    private final SeaLion seaLion;
    private long nextTripTime;
    private long nextSearchTime;
    private int tripTicks;
    private boolean headingAshore;
    @Nullable
    private Path path;

    public SeaLionCommuteGoal(SeaLion seaLion) {
        this.seaLion = seaLion;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        Level level = this.seaLion.level();
        boolean inWater = this.seaLion.isInWater();
        long time = level.getGameTime();
        if (!this.seaLion.consumeCommuteRequest()) {
            // At night it only heads for the shore, to go to sleep, and it does not wait for its swim to end
            boolean night = level.isDarkOutside();
            if (time < this.nextSearchTime || (night ? !inWater : time < this.nextTripTime)) {
                return false;
            }
        }
        BlockPos destination = inWater ? this.findShore() : this.findWater();
        this.path = destination != null ? this.seaLion.getNavigation().createPath(destination, 0) : null;
        if (this.path == null || !this.path.canReach()) {
            this.nextSearchTime = time + RETRY_TICKS;
            return false;
        }
        this.headingAshore = inWater;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return this.tripTicks < MAX_TRIP_TICKS && !this.hasArrived() && !this.seaLion.getNavigation().isDone();
    }

    private boolean hasArrived() {
        return this.headingAshore ? this.seaLion.onGround() && !this.seaLion.isInWater() : this.seaLion.isUnderWater();
    }

    @Override
    public void start() {
        this.tripTicks = 0;
        this.seaLion.getNavigation().moveTo(this.path, 1.0);
    }

    @Override
    public void tick() {
        this.tripTicks++;
    }

    @Override
    public void stop() {
        var random = this.seaLion.getRandom();
        this.nextTripTime = this.seaLion.level().getGameTime() + (this.seaLion.isInWater()
                ? WATER_STAY_MIN + random.nextInt(WATER_STAY_MAX - WATER_STAY_MIN + 1)
                : LAND_STAY_MIN + random.nextInt(LAND_STAY_MAX - LAND_STAY_MIN + 1));
        this.seaLion.getNavigation().stop();
        this.path = null;
    }

    /**
     * The nearest water at least two blocks deep, so it can swim there.
     */
    @Nullable
    private BlockPos findWater() {
        Level level = this.seaLion.level();
        return this.findNearest(pos -> level.isWaterAt(pos) && level.isWaterAt(pos.below()));
    }

    /**
     * The nearest dry spot with solid ground under it and room to stand.
     */
    @Nullable
    private BlockPos findShore() {
        Level level = this.seaLion.level();
        return this.findNearest(pos -> level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above()) && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP));
    }

    @Nullable
    private BlockPos findNearest(Predicate<BlockPos> wanted) {
        BlockPos center = this.seaLion.blockPosition();
        for (BlockPos pos : BlockPos.withinManhattan(center, SEARCH_RANGE)) {
            if (Math.abs(pos.getY() - center.getY()) <= SEARCH_HEIGHT && wanted.test(pos)) {
                return pos.immutable();
            }
        }
        return null;
    }
}
