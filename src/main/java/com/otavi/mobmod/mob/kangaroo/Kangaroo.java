package com.otavi.mobmod.mob.kangaroo;

import com.otavi.mobmod.entity.genetics.ModAnimal;
import com.otavi.mobmod.entity.genetics.Sex;
import com.otavi.mobmod.entity.goal.AdultMeleeAttackGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * A savanna grazer that lives in mobs (the name of a group of kangaroos), with the habits of real kangaroos:
 * <ul>
 *     <li>It gets around by hopping on both hind feet at once: every move, slow or fast, is a series of hops.</li>
 *     <li>The adult males defend the mob: when any kangaroo is hurt, the males around charge the attacker, lean back
 *     on the tail and kick with both feet, knocking it far away. Females and joeys never fight: they flee, hopping
 *     away fast.</li>
 *     <li>Now and then it stops and stands up tall on its feet and tail to keep watch, staring at a nearby player
 *     ({@link KangarooWatchGoal}), more often with a player around.</li>
 *     <li>It sleeps at night lying on its side, like the other animals.</li>
 * </ul>
 * Males are 30% bigger than females; adult females carry the pouch on the belly (drawn by the model).
 */
public class Kangaroo extends ModAnimal {
    private static final EntityDataAccessor<Boolean> DATA_STANDING = SynchedEntityData.defineId(Kangaroo.class, EntityDataSerializers.BOOLEAN);

    private static final byte ATTACK_EVENT = 4;
    public static final int ATTACK_ANIMATION_LENGTH = 14;
    /**
     * Part of the way between on all fours and standing up covered each tick.
     */
    private static final float STAND_SPEED = 0.15F;
    /**
     * Same for leaving the ground and landing, for the hop animation.
     */
    private static final float AIR_SPEED = 0.34F;
    /**
     * Control in the air, relative to the ground: enough to carry the speed through each hop instead of stalling.
     */
    private static final float HOP_AIR_CONTROL = 0.26F;
    /**
     * Forward input below which it is not really going anywhere (turning on the spot, arriving).
     */
    private static final float MIN_HOP_INPUT = 0.01F;

    private int attackAnimationTick;
    private float standAmount;
    private float standAmountO;
    private float airAmount;
    private float airAmountO;
    private boolean forceWatch;

    public Kangaroo(EntityType<? extends Kangaroo> type, Level level) {
        super(type, level);
    }

    /*========*/
    /*   AI   */
    /*========*/

    public static AttributeSupplier.Builder createKangarooAttributes() {
        return createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 5.0)
                .add(Attributes.ATTACK_KNOCKBACK, 1.5)
                .add(Attributes.FOLLOW_RANGE, 16.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new AdultMeleeAttackGoal(this, 1.4, true) {
            @Override
            public boolean canUse() {
                return Kangaroo.this.canFight() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return Kangaroo.this.canFight() && super.canContinueToUse();
            }
        });
        // Females and joeys hop away from danger instead of fighting
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.8) {
            @Override
            protected boolean shouldPanic() {
                return !Kangaroo.this.canFight() && super.shouldPanic();
            }
        });
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.1, stack -> stack.is(KangarooMob.FOOD), false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
        this.goalSelector.addGoal(5, new KangarooWatchGoal(this));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        // Any kangaroo that gets hurt calls the mob: the adult males around charge (see setTarget)
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(KangarooMob.FOOD);
    }

    /**
     * Only adult males fight; the others flee.
     */
    public boolean canFight() {
        return this.getSex() == Sex.MALE && !this.isBaby();
    }

    /**
     * Females and joeys never take a target: when the mob is called to fight, only the males answer.
     */
    @Override
    public void setTarget(@Nullable LivingEntity target) {
        super.setTarget(target != null && !this.canFight() ? null : target);
    }

    /*=============*/
    /*   HOPPING   */
    /*=============*/

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.attackAnimationTick > 0) {
            this.attackAnimationTick--;
        }
        // Moving at all means hopping: jumps again as soon as it lands (the jump delay of the game paces the hops)
        if (!this.level().isClientSide() && this.isHopping()) {
            this.getJumpControl().jump();
        }
    }

    /**
     * On the ground, out of water and on its way somewhere (the move control has set the forward input this tick).
     */
    private boolean isHopping() {
        return this.onGround() && !this.isInWater() && !this.isAsleep() && !this.isStanding() && this.zza > MIN_HOP_INPUT
                && this.getNavigation().isInProgress();
    }

    /**
     * In the air between hops it keeps steering, so it carries its speed from one hop to the next.
     */
    @Override
    protected float getFlyingSpeed() {
        return this.getControllingPassenger() == null ? this.getSpeed() * HOP_AIR_CONTROL : super.getFlyingSpeed();
    }

    @Override
    public void jumpFromGround() {
        super.jumpFromGround();
        this.playSound(SoundEvents.RABBIT_JUMP, 0.4F, this.getVoicePitch() * 0.6F);
    }

    /*==============*/
    /*   STANDING   */
    /*==============*/

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STANDING, false);
    }

    /**
     * Standing up tall on its feet and tail, keeping watch. Synced so clients can animate it.
     */
    public boolean isStanding() {
        return this.entityData.get(DATA_STANDING);
    }

    public void setStanding(boolean standing) {
        this.entityData.set(DATA_STANDING, standing);
    }

    /**
     * Makes the next {@link KangarooWatchGoal} check start a watch, skipping the chance roll (used by tests).
     */
    public void requestWatch() {
        this.forceWatch = true;
    }

    boolean consumeWatchRequest() {
        boolean requested = this.forceWatch;
        this.forceWatch = false;
        return requested;
    }

    @Override
    public void tick() {
        super.tick();
        this.standAmountO = this.standAmount;
        float stand = this.isStanding() ? 1.0F : 0.0F;
        this.standAmount += Math.clamp(stand - this.standAmount, -STAND_SPEED, STAND_SPEED);

        this.airAmountO = this.airAmount;
        float air = this.onGround() || this.isInWater() ? 0.0F : 1.0F;
        this.airAmount += Math.clamp(air - this.airAmount, -AIR_SPEED, AIR_SPEED);
    }

    /**
     * From 0 (crouched on all fours) to 1 (standing up), smoothed between ticks.
     */
    public float getStandAmount(float partialTick) {
        return this.standAmountO + (this.standAmount - this.standAmountO) * partialTick;
    }

    /**
     * From 0 (on the ground) to 1 (in the middle of a hop), smoothed between ticks.
     */
    public float getAirAmount(float partialTick) {
        return this.airAmountO + (this.airAmount - this.airAmountO) * partialTick;
    }

    /*============*/
    /*   ATTACK   */
    /*============*/

    /**
     * The kick: it leans back on its tail and strikes with both hind feet.
     */
    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        this.attackAnimationTick = ATTACK_ANIMATION_LENGTH;
        level.broadcastEntityEvent(this, ATTACK_EVENT);
        boolean hurt = super.doHurtTarget(level, target);
        if (hurt) {
            this.playSound(SoundEvents.GOAT_RAM_IMPACT, 1.0F, this.getVoicePitch());
        }
        return hurt;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == ATTACK_EVENT) {
            this.attackAnimationTick = ATTACK_ANIMATION_LENGTH;
        } else {
            super.handleEntityEvent(id);
        }
    }

    public int getAttackAnimationTick() {
        return this.attackAnimationTick;
    }

    /*==============*/
    /*   GENETICS   */
    /*==============*/

    /**
     * Male kangaroos are much bigger than females.
     */
    @Override
    public double maleScaleBonus() {
        return 0.3;
    }

    /*============*/
    /*   SOUNDS   */
    /*============*/

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.GOAT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.GOAT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.GOAT_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.GOAT_STEP, 0.15F, 1.0F);
    }

    @Override
    public int getAmbientSoundInterval() {
        return 300;
    }

    @Override
    public float getVoicePitch() {
        // Low grunts and clucks, deeper than the goat it borrows its voice from
        return super.getVoicePitch() * 0.7F;
    }
}
