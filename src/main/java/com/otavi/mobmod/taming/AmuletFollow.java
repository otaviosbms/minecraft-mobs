package com.otavi.mobmod.taming;

import com.otavi.mobmod.entity.traits.ModCreature;
import com.otavi.mobmod.item.amulet.TamingAmuletItem;
import com.otavi.mobmod.mixin.SquidAccessor;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.animal.panda.Panda;
import net.minecraft.world.entity.animal.squid.Squid;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * A tamed animal walks behind its owner while the owner holds an amulet. Runs at the end of the AI step of every mob,
 * after both the goals and the Brain, so it has the last word on where the animal goes.
 */
public final class AmuletFollow {
    private static final double MAX_DISTANCE = 32.0;
    private static final double STOP_DISTANCE = 3.0;
    private static final double SPEED = 1.2;
    private static final int REPATH_TICKS = 5;
    private static final double BAT_SPEED = 0.25;
    private static final double SQUID_SPEED = 0.2;

    private AmuletFollow() {
    }

    public static void tick(Mob mob) {
        PetBond bond = mob.getAttached(PetBond.TYPE);
        if (bond == null || !bond.following() || mob.isPassenger() || mob.isVehicle() || mob.isLeashed()
                || mob.getTarget() != null) {
            return;
        }
        Player owner = mob.level().getPlayerByUUID(bond.owner());
        if (owner == null || !owner.isAlive() || owner.isSpectator() || !holdsAmulet(owner)
                || mob.distanceToSqr(owner) > MAX_DISTANCE * MAX_DISTANCE) {
            return;
        }
        boolean near = mob.distanceToSqr(owner) <= STOP_DISTANCE * STOP_DISTANCE;
        if (!near) {
            getUp(mob);
        }
        switch (mob) {
            case Bat bat -> fly(bat, owner, near);
            case Squid squid -> swim(squid, owner, near);
            default -> walk(mob, owner, near);
        }
    }

    public static boolean holdsAmulet(Player player) {
        return player.getMainHandItem().getItem() instanceof TamingAmuletItem
                || player.getOffhandItem().getItem() instanceof TamingAmuletItem;
    }

    private static void walk(Mob mob, Player owner, boolean near) {
        // So a Brain does not fight over where to go
        mob.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        mob.getLookControl().setLookAt(owner);
        if (near) {
            mob.getNavigation().stop();
        } else if (mob.tickCount % REPATH_TICKS == 0 || mob.getNavigation().isDone()) {
            mob.getNavigation().moveTo(owner, SPEED);
        }
    }

    /**
     * Bats have no navigation: vanilla pushes them towards a random spot, so this pushes them towards the owner.
     */
    private static void fly(Bat bat, Player owner, boolean near) {
        bat.setResting(false);
        Vec3 towards = owner.getEyePosition().subtract(bat.position());
        Vec3 movement = near ? Vec3.ZERO : towards.normalize().scale(BAT_SPEED);
        bat.setDeltaMovement(movement);
        if (!near) {
            float yaw = (float) Math.toDegrees(Math.atan2(movement.z, movement.x)) - 90.0F;
            bat.setYRot(yaw);
        }
    }

    /**
     * Squids move by their own vector, only in water.
     */
    private static void swim(Squid squid, Player owner, boolean near) {
        Vec3 towards = owner.position().subtract(squid.position());
        ((SquidAccessor) squid).mobmod$setMovementVector(near ? Vec3.ZERO : towards.normalize().scale(SQUID_SPEED));
    }

    /**
     * Wakes it up and gets it on its feet, whichever way it was resting.
     */
    private static void getUp(Mob mob) {
        ModCreature creature = ModCreature.of(mob);
        if (creature != null && creature.isAsleep()) {
            creature.wakeUp();
        }
        if (mob instanceof TamableAnimal tamable) {
            tamable.setOrderedToSit(false);
            tamable.setInSittingPose(false);
        }
        switch (mob) {
            case Camel camel when camel.isCamelSitting() -> camel.standUp();
            case Panda panda -> {
                panda.sit(false);
                panda.setOnBack(false);
            }
            case Fox fox -> fox.setSitting(false);
            default -> {
            }
        }
    }
}
