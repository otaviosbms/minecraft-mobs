package com.otavi.mobmod.mob.sealion;

import com.otavi.mobmod.entity.genetics.ModAnimal;
import com.otavi.mobmod.entity.goal.AdultMeleeAttackGoal;
import com.otavi.mobmod.entity.goal.BabyPanicGoal;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.StandardLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariants;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * A neutral animal of the beaches that lives between the sand and the sea: clumsy on land and fast in the water, where
 * it dives but has to come back up to breathe. It rests and sleeps ashore. Now and then, on land, it sits up on its hind
 * flippers and claps its front flippers ({@link SeaLionClapGoal}).
 */
public class SeaLion extends ModAnimal {
    private static final EntityDataAccessor<Boolean> DATA_CLAPPING = SynchedEntityData.defineId(SeaLion.class, EntityDataSerializers.BOOLEAN);

    private static final byte ATTACK_EVENT = 4;
    public static final int ATTACK_ANIMATION_LENGTH = 8;

    /**
     * Ticks to sit up, and to get back down.
     */
    public static final int SIT_LENGTH = 10;
    /**
     * Ticks from one clap to the next; the flippers meet halfway through.
     */
    public static final int CLAP_PERIOD = 8;
    /**
     * Ticks to change between the walking and the swimming pose.
     */
    private static final int SWIM_POSE_LENGTH = 10;
    /**
     * How long it holds its breath: 4 minutes, like the dolphin.
     */
    private static final int MAX_AIR = 4800;

    /**
     * With the base speed of 1.0: a quick swimmer, a slow walker (the vanilla pathfinding speed of each medium).
     */
    private static final float WATER_SPEED = 0.03F;
    private static final float LAND_SPEED = 0.16F;

    private float sitAmount;
    private float sitAmountO;
    private float swimAmount;
    private float swimAmountO;
    /**
     * Ticks spent clapping, counted on both sides so the sound lands when the flippers meet on screen.
     */
    private int clapTicks;
    private int attackAnimationTick;
    private boolean forceClap;
    private boolean forceCommute;

    public SeaLion(EntityType<? extends SeaLion> type, Level level) {
        super(type, level);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.moveControl = new SmoothSwimmingMoveControl<>(this, 85, 10, WATER_SPEED, LAND_SPEED, false);
        this.lookControl = new SeaLionLookControl(this);
    }

    /*========*/
    /*   AI   */
    /*========*/

    public static AttributeSupplier.Builder createSeaLionAttributes() {
        return createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 1.0)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                // Walks up one block without jumping, so it can climb out of the water
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void registerGoals() {
        // No FloatGoal: it dives, and only comes up when it runs out of air
        this.goalSelector.addGoal(0, new SeaLionBreatheGoal(this));
        this.goalSelector.addGoal(1, new AdultMeleeAttackGoal(this, 1.3, true));
        this.goalSelector.addGoal(1, new BabyPanicGoal(this, 1.6));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.1, stack -> stack.is(SeaLionMob.FOOD), false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
        this.goalSelector.addGoal(5, new SeaLionClapGoal(this));
        this.goalSelector.addGoal(6, new SeaLionCommuteGoal(this));
        this.goalSelector.addGoal(7, new RandomSwimmingGoal(this, 1.0, 40) {
            @Override
            public boolean canUse() {
                return SeaLion.this.isInWater() && super.canUse();
            }
        });
        this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 1.0) {
            @Override
            public boolean canUse() {
                return !SeaLion.this.isInWater() && super.canUse();
            }
        });
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));

        // Pups don't fight, but they still call the adults around them
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
    }

    /**
     * Males are far bigger than females, as in real sea lions.
     */
    @Override
    public double maleScaleBonus() {
        return 0.35;
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(SeaLionMob.FOOD);
    }

    /**
     * On the sand of the beaches, where the vanilla rule (grass) would never let it spawn.
     */
    public static boolean checkSeaLionSpawnRules(EntityType<SeaLion> type, LevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        BlockState ground = level.getBlockState(pos.below());
        return (ground.is(BlockTags.SAND) || ground.is(BlockTags.ANIMALS_SPAWNABLE_ON)) && isBrightEnoughToSpawn(level, pos);
    }

    /*==============*/
    /*   SWIMMING   */
    /*==============*/

    /**
     * No gravity under water: the swimming move control steers it in three dimensions.
     */
    @Override
    protected void travelInWater(Vec3 input, double baseGravity, boolean isFalling, double oldY) {
        this.moveRelative(this.getSpeed(), input);
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
    }

    @Override
    public int getMaxAirSupply() {
        return MAX_AIR;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    /**
     * Stretched out and swimming, rather than walking along the bottom of shallow water.
     */
    public boolean isSwimmingPose() {
        return this.isInWater() && (!this.onGround() || this.isUnderWater());
    }

    /**
     * Makes the next {@link SeaLionCommuteGoal} check leave for the water or the shore right away (used by tests).
     */
    public void requestCommute() {
        this.forceCommute = true;
    }

    boolean consumeCommuteRequest() {
        boolean requested = this.forceCommute;
        this.forceCommute = false;
        return requested;
    }

    /**
     * Under water the body pitch belongs to the swimming move control: looking around only turns the head.
     */
    private static final class SeaLionLookControl extends StandardLookControl {
        private static final float LEVEL_OUT_SPEED = 5.0F;

        private SeaLionLookControl(SeaLion seaLion) {
            super(seaLion);
        }

        @Override
        public void tick() {
            float pitch = this.mob.getXRot();
            super.tick();
            if (this.mob.isInWater()) {
                this.mob.setXRot(this.mob.getNavigation().isDone() ? Mth.approachDegrees(pitch, 0.0F, LEVEL_OUT_SPEED) : pitch);
            }
        }
    }

    /*==============*/
    /*   CLAPPING   */
    /*==============*/

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CLAPPING, false);
    }

    /**
     * Sitting up on its hind flippers and clapping. Synced so clients can animate it.
     */
    public boolean isClapping() {
        return this.entityData.get(DATA_CLAPPING);
    }

    public void setClapping(boolean clapping) {
        this.entityData.set(DATA_CLAPPING, clapping);
    }

    /**
     * Makes the next {@link SeaLionClapGoal} check start clapping, skipping the chance roll (used by tests).
     */
    public void requestClap() {
        this.forceClap = true;
    }

    boolean consumeClapRequest() {
        boolean requested = this.forceClap;
        this.forceClap = false;
        return requested;
    }

    /**
     * From 0 (on all four flippers) to 1 (sitting up), smoothed between ticks.
     */
    public float getSitAmount(float partialTick) {
        return this.sitAmountO + (this.sitAmount - this.sitAmountO) * partialTick;
    }

    /**
     * From 0 (walking) to 1 (swimming), smoothed between ticks.
     */
    public float getSwimAmount(float partialTick) {
        return this.swimAmountO + (this.swimAmount - this.swimAmountO) * partialTick;
    }

    /**
     * Where it is in the clap: 0 flippers apart, 0.5 flippers together, back to apart at 1.
     */
    public float getClapPhase(float partialTick) {
        return this.clapTicks > 0 ? ((this.clapTicks + partialTick) % CLAP_PERIOD) / CLAP_PERIOD : 0.0F;
    }

    public int getClapTicks() {
        return this.clapTicks;
    }

    @Override
    public void tick() {
        super.tick();
        this.sitAmountO = this.sitAmount;
        float sitTarget = this.isClapping() ? 1.0F : 0.0F;
        this.sitAmount += Math.clamp(sitTarget - this.sitAmount, -1.0F / SIT_LENGTH, 1.0F / SIT_LENGTH);

        this.swimAmountO = this.swimAmount;
        float swimTarget = this.isSwimmingPose() ? 1.0F : 0.0F;
        this.swimAmount += Math.clamp(swimTarget - this.swimAmount, -1.0F / SWIM_POSE_LENGTH, 1.0F / SWIM_POSE_LENGTH);

        // The claps start once it is sitting up
        if (this.isClapping() && this.sitAmount >= 1.0F) {
            this.clapTicks++;
            if (this.level().isClientSide() && this.clapTicks % CLAP_PERIOD == CLAP_PERIOD / 2) {
                this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_WEAK, SoundSource.NEUTRAL,
                        0.6F, 1.3F + this.getRandom().nextFloat() * 0.2F, false);
            }
        } else {
            this.clapTicks = 0;
        }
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
            this.playSound(SoundEvents.PANDA_BITE, 1.0F, this.getVoicePitch());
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

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.attackAnimationTick > 0) {
            this.attackAnimationTick--;
        }
    }

    public int getAttackAnimationTick() {
        return this.attackAnimationTick;
    }

    /*============*/
    /*   SOUNDS   */
    /*============*/

    /**
     * A bark, borrowed from the wolf at a deeper pitch. Quiet under water.
     */
    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return this.isUnderWater() ? null : SoundEvents.WOLF_SOUNDS.get(WolfSoundVariants.SoundSet.CLASSIC).adultSounds().ambientSound().map(Holder::value).orElse(null);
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
        this.playSound(SoundEvents.TURTLE_SHAMBLE, 0.3F, 0.8F);
    }

    @Override
    protected SoundEvent getSwimSound() {
        return SoundEvents.DOLPHIN_SWIM;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 200;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.8F;
    }
}
