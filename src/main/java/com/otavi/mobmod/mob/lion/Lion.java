package com.otavi.mobmod.mob.lion;

import com.otavi.mobmod.entity.genetics.ModAnimal;
import com.otavi.mobmod.entity.genetics.Sex;
import com.otavi.mobmod.entity.goal.AdultMeleeAttackGoal;
import com.otavi.mobmod.entity.goal.BabyPanicGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * A savanna predator that lives in prides, with the habits of real lions:
 * <ul>
 *     <li>The lionesses defend the pride: when any lion is hurt (male, lioness or cub), it fights back and every
 *     lioness of the pride around charges the attacker. Males only fight for themselves. It never starts a fight
 *     with a player on its own.</li>
 *     <li>Lionesses do the hunting, and they hunt together: when one goes after a sheep, pig, cow or rabbit, the other
 *     hungry lionesses around join her. Males do not hunt.</li>
 *     <li>The kill is shared: the whole pride around eats and is fed for 5 minutes, so nobody hunts again meanwhile.</li>
 *     <li>A lioness guards the cubs: she growls at a player who comes near them, and attacks one who comes too
 *     close.</li>
 *     <li>Males roar now and then to mark their territory.</li>
 *     <li>Lions rest most of the day: they sleep at night like the other animals and also nap through the hottest hours
 *     around noon ({@link LionSleepGoal}).</li>
 * </ul>
 * Males are 20% bigger than females and carry the mane (drawn by the model). The melanistic variant is the
 * black-maned lion, common in the wild ({@link #MELANISTIC_CHANCE}); only males show it.
 */
public class Lion extends ModAnimal {
    private static final byte ATTACK_EVENT = 4;
    private static final byte ROAR_EVENT = 5;
    private static final byte GROWL_EVENT = 6;
    public static final int ATTACK_ANIMATION_LENGTH = 10;
    public static final int ROAR_ANIMATION_LENGTH = 40;
    public static final int GROWL_ANIMATION_LENGTH = 20;

    /**
     * One lion in five is born with the black mane.
     */
    public static final float MELANISTIC_CHANCE = 0.2F;
    /**
     * How far the pride reaches: lions this close defend each other, hunt together and share the kill.
     */
    public static final double PRIDE_RANGE = 20.0;
    /**
     * On average, a hungry lioness with prey in sight starts a hunt once every 25 seconds.
     */
    private static final int HUNT_INTERVAL = 500;
    /**
     * After a kill the pride is fed for 5 minutes.
     */
    public static final int FED_TICKS = 6000;
    /**
     * A lioness keeps watch over cubs this close to her.
     */
    private static final double CUB_WATCH_RANGE = 10.0;
    /**
     * She growls at a player this close to a cub...
     */
    private static final double CUB_WARN_DISTANCE = 7.0;
    /**
     * ...and attacks one this close.
     */
    private static final double CUB_ATTACK_DISTANCE = 3.0;
    /**
     * Ticks between two growls.
     */
    private static final int GROWL_COOLDOWN = 60;
    /**
     * Part of the ambient calls of an adult male that are a full roar.
     */
    private static final float ROAR_CHANCE = 0.3F;
    /**
     * Ticks between two strolls on average, twice the vanilla interval.
     */
    private static final int STROLL_INTERVAL = 240;

    private int attackAnimationTick;
    private int roarAnimationTick;
    private int growlAnimationTick;
    private int growlCooldown;
    private int fedTicks;

    public Lion(EntityType<? extends Lion> type, Level level) {
        super(type, level);
    }

    /*========*/
    /*   AI   */
    /*========*/

    public static AttributeSupplier.Builder createLionAttributes() {
        return createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        // The charge: much faster than its walk
        this.goalSelector.addGoal(1, new AdultMeleeAttackGoal(this, 1.6, true));
        this.goalSelector.addGoal(1, new BabyPanicGoal(this, 1.6));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.1, stack -> stack.is(LionMob.FOOD), false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
        // Lions spend little time on the move: they wander slowly, and half as often as other animals
        var stroll = new WaterAvoidingRandomStrollGoal(this, 0.8);
        stroll.setInterval(STROLL_INTERVAL);
        this.goalSelector.addGoal(5, stroll);
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        // Fights back on its own (squabbles inside the pride do not count); the rest of the pride is called by
        // defendPride
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Lion.class));
        this.targetSelector.addGoal(2, this.hunt(Sheep.class));
        this.targetSelector.addGoal(2, this.hunt(Pig.class));
        this.targetSelector.addGoal(2, this.hunt(Cow.class));
        this.targetSelector.addGoal(2, this.hunt(Rabbit.class));
    }

    private <T extends LivingEntity> NearestAttackableTargetGoal<T> hunt(Class<T> prey) {
        return new NearestAttackableTargetGoal<>(this, prey, HUNT_INTERVAL, true, false, (target, level) -> this.isHungry());
    }

    @Nullable
    @Override
    protected Goal createSleepGoal() {
        return new LionSleepGoal(this);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(LionMob.FOOD);
    }

    /*===========*/
    /*   PRIDE   */
    /*===========*/

    /**
     * The other lions of the pride around this one, cubs included.
     */
    public List<Lion> pride() {
        return this.level().getEntitiesOfClass(Lion.class, this.getBoundingBox().inflate(PRIDE_RANGE), lion -> lion != this && lion.isAlive());
    }

    @Override
    protected void actuallyHurt(ServerLevel level, DamageSource source, float damage) {
        super.actuallyHurt(level, source, damage);
        if (source.getEntity() instanceof LivingEntity attacker && !(attacker instanceof Lion)) {
            this.defendPride(attacker);
        }
    }

    /**
     * Every lioness of the pride around charges the one who hurt a lion of the pride, waking up if she has to.
     */
    public void defendPride(LivingEntity attacker) {
        if (!attacker.isAlive() || !EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(attacker)) {
            return;
        }
        for (Lion lion : this.pride()) {
            if (lion.getSex() == Sex.FEMALE && !lion.isBaby() && lion.getTarget() != attacker && lion.canAttack(attacker)) {
                lion.setTarget(attacker);
            }
        }
    }

    public static boolean isPrey(Entity entity) {
        return entity instanceof Sheep || entity instanceof Pig || entity instanceof Cow || entity instanceof Rabbit;
    }

    /**
     * A lioness that can go hunting: an adult that has not eaten lately and is not busy breeding or sleeping.
     */
    public boolean isHungry() {
        return this.getSex() == Sex.FEMALE && !this.isBaby() && this.fedTicks <= 0 && !this.isInLove() && !this.isAsleep();
    }

    public boolean isFed() {
        return this.fedTicks > 0;
    }

    public void setFedTicks(int ticks) {
        this.fedTicks = ticks;
    }

    /**
     * When a lioness goes after prey, the other hungry lionesses of the pride join the hunt.
     */
    @Override
    public void setTarget(@Nullable LivingEntity target) {
        boolean newHunt = target != null && target != this.getTarget() && isPrey(target);
        super.setTarget(target);
        if (newHunt && this.level() instanceof ServerLevel) {
            for (Lion lion : this.pride()) {
                if (lion.isHungry() && lion.getTarget() == null) {
                    lion.setTarget(target);
                }
            }
        }
    }

    /**
     * The kill feeds the whole pride around, cubs and males too.
     */
    private void shareKill() {
        this.fedTicks = FED_TICKS;
        for (Lion lion : this.pride()) {
            lion.fedTicks = FED_TICKS;
            if (isPrey(lion.getTarget())) {
                lion.setTarget(null);
            }
        }
    }

    /**
     * A lioness watching over cubs: she growls at the closest player near a cub, and attacks one who comes too close.
     */
    private void guardCubs(ServerLevel level) {
        if (this.getSex() != Sex.FEMALE || this.isBaby() || this.isAsleep() || this.getTarget() != null) {
            return;
        }
        var cubs = level.getEntitiesOfClass(Lion.class, this.getBoundingBox().inflate(CUB_WATCH_RANGE), Lion::isBaby);
        if (cubs.isEmpty()) {
            return;
        }
        Player intruder = null;
        double closest = CUB_WARN_DISTANCE * CUB_WARN_DISTANCE;
        for (Player player : level.players()) {
            if (!player.isAlive() || !EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(player)) {
                continue;
            }
            for (Lion cub : cubs) {
                double distance = cub.distanceToSqr(player);
                if (distance < closest) {
                    closest = distance;
                    intruder = player;
                }
            }
        }
        if (intruder == null) {
            return;
        }
        if (closest < CUB_ATTACK_DISTANCE * CUB_ATTACK_DISTANCE) {
            this.setTarget(intruder);
        } else {
            this.getLookControl().setLookAt(intruder);
            if (this.growlCooldown <= 0) {
                this.growl(level);
            }
        }
    }

    public void growl(ServerLevel level) {
        this.growlCooldown = GROWL_COOLDOWN;
        this.growlAnimationTick = GROWL_ANIMATION_LENGTH;
        level.broadcastEntityEvent(this, GROWL_EVENT);
        this.playSound(SoundEvents.POLAR_BEAR_WARNING, 0.8F, this.getVoicePitch() * 0.9F);
    }

    /*============*/
    /*   ATTACK   */
    /*============*/

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        this.attackAnimationTick = ATTACK_ANIMATION_LENGTH;
        level.broadcastEntityEvent(this, ATTACK_EVENT);
        boolean hurt = super.doHurtTarget(level, target);
        if (hurt) {
            this.playSound(SoundEvents.POLAR_BEAR_WARNING, 1.0F, this.getVoicePitch());
            if (!target.isAlive() && isPrey(target)) {
                this.shareKill();
            }
        }
        return hurt;
    }

    @Override
    public void handleEntityEvent(byte id) {
        switch (id) {
            case ATTACK_EVENT -> this.attackAnimationTick = ATTACK_ANIMATION_LENGTH;
            case ROAR_EVENT -> this.roarAnimationTick = ROAR_ANIMATION_LENGTH;
            case GROWL_EVENT -> this.growlAnimationTick = GROWL_ANIMATION_LENGTH;
            default -> super.handleEntityEvent(id);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.attackAnimationTick > 0) {
            this.attackAnimationTick--;
        }
        if (this.roarAnimationTick > 0) {
            this.roarAnimationTick--;
        }
        if (this.growlAnimationTick > 0) {
            this.growlAnimationTick--;
        }
        if (this.growlCooldown > 0) {
            this.growlCooldown--;
        }
        if (this.fedTicks > 0) {
            this.fedTicks--;
        }
        if (this.level() instanceof ServerLevel level && this.tickCount % 10 == 0) {
            this.guardCubs(level);
        }
    }

    public int getAttackAnimationTick() {
        return this.attackAnimationTick;
    }

    public int getRoarAnimationTick() {
        return this.roarAnimationTick;
    }

    public int getGrowlAnimationTick() {
        return this.growlAnimationTick;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("FedTicks", this.fedTicks);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.fedTicks = input.getIntOr("FedTicks", 0);
    }

    /*==============*/
    /*   GENETICS   */
    /*==============*/

    /**
     * Male lions are about a fifth bigger than lionesses.
     */
    @Override
    public double maleScaleBonus() {
        return 0.2;
    }

    @Override
    public float melanisticChance() {
        return MELANISTIC_CHANCE;
    }

    /*============*/
    /*   SOUNDS   */
    /*============*/

    /**
     * Adult males sometimes call with a full roar, heard far across the savanna, throwing the head up.
     */
    @Override
    public void playAmbientSound() {
        if (this.getSex() == Sex.MALE && !this.isBaby() && this.random.nextFloat() < ROAR_CHANCE && this.level() instanceof ServerLevel level) {
            this.roar(level);
        } else {
            super.playAmbientSound();
        }
    }

    public void roar(ServerLevel level) {
        this.roarAnimationTick = ROAR_ANIMATION_LENGTH;
        level.broadcastEntityEvent(this, ROAR_EVENT);
        this.playSound(SoundEvents.RAVAGER_ROAR, 2.0F, this.getVoicePitch() * 1.1F);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.POLAR_BEAR_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.POLAR_BEAR_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.POLAR_BEAR_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.POLAR_BEAR_STEP, 0.1F, 1.2F);
    }

    @Override
    public int getAmbientSoundInterval() {
        return 200;
    }

    @Override
    public float getVoicePitch() {
        // Deeper than the polar bear it borrows its voice from
        return super.getVoicePitch() * 0.75F;
    }
}
