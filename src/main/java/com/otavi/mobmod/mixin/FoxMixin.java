package com.otavi.mobmod.mixin;

import com.otavi.mobmod.entity.traits.AnimalTraits;
import com.otavi.mobmod.entity.traits.ModCreature;
import com.otavi.mobmod.mob.fox.FoxAdaptation;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Adapts the vanilla fox to the rules of the mod, like {@link ArmadilloMixin} does for the armadillo: it becomes a
 * {@link ModCreature} and wires the shared {@link AnimalTraits} into the vanilla methods. Methods the fox only inherits
 * are added as overrides calling {@code super}; the others take injections.
 * <p>
 * The fox keeps its vanilla sleep (by day, in the shade), so its goals decide when it sleeps: the mod's flag only
 * follows the vanilla one, in {@link #mobmod$syncSleep()}.
 * <p>
 * Careful: {@code Fox} has a {@code private void wakeUp()} with the signature of {@link ModCreature#wakeUp()}. Private
 * methods are skipped when an interface method is selected, so calls through the interface reach the default one, but
 * this class must not declare a method with that name. All the vanilla one does is {@code setSleeping(false)}.
 */
@Mixin(Fox.class)
public abstract class FoxMixin extends Animal implements ModCreature {
    @Unique
    private static final EntityDataAccessor<Byte> MOBMOD$DATA_SEX = SynchedEntityData.defineId(Fox.class, EntityDataSerializers.BYTE);
    @Unique
    private static final EntityDataAccessor<Byte> MOBMOD$DATA_SKIN_VARIANT = SynchedEntityData.defineId(Fox.class, EntityDataSerializers.BYTE);
    @Unique
    private static final EntityDataAccessor<Boolean> MOBMOD$DATA_ASLEEP = SynchedEntityData.defineId(Fox.class, EntityDataSerializers.BOOLEAN);

    @Unique
    @Nullable
    private AnimalTraits mobmod$traits;
    /**
     * The mod's flag on the last check: tells who changed what when the two flags disagree.
     */
    @Unique
    private boolean mobmod$wasAsleep;
    /**
     * Put to sleep through {@link #fallAsleep()} rather than by its vanilla goal.
     */
    @Unique
    private boolean mobmod$sleepRequested;

    protected FoxMixin(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Shadow
    private void setSleeping(boolean sleeping) {
        throw new AssertionError();
    }

    @Unique
    private Fox mobmod$self() {
        return (Fox) (Object) this;
    }

    @Unique
    private boolean mobmod$adapted() {
        return FoxAdaptation.isAdapted(this.mobmod$self());
    }

    @Override
    public AnimalTraits mobmod$traits() {
        // Created on first use: vanilla calls defineSynchedData before any field of this class is set
        if (this.mobmod$traits == null) {
            this.mobmod$traits = new AnimalTraits(this, MOBMOD$DATA_SEX, MOBMOD$DATA_SKIN_VARIANT, MOBMOD$DATA_ASLEEP);
        }
        return this.mobmod$traits;
    }

    @Override
    public boolean isModCreature() {
        return this.mobmod$adapted();
    }

    /*===========*/
    /*   SLEEP   */
    /*===========*/

    /**
     * Thunder wakes it up in vanilla, so it does not count as a place to sleep either.
     */
    @Override
    public boolean canSleep() {
        return this.mobmod$traits().canSleep() && !this.level().isThundering();
    }

    /**
     * Lies down right away, with the vanilla pose and closed-eyes texture, wherever and whenever it is asked to (used
     * by tests). In the game, its own sleep goal does this and the flags are synced on the next tick.
     */
    @Override
    public boolean fallAsleep() {
        if (!this.mobmod$traits().fallAsleep()) {
            return false;
        }
        var fox = this.mobmod$self();
        fox.setSitting(false);
        fox.setIsCrouching(false);
        fox.setIsInterested(false);
        this.setSleeping(true);
        this.mobmod$wasAsleep = true;
        this.mobmod$sleepRequested = true;
        return true;
    }

    /**
     * Every server tick, after the vanilla AI and the shared rules: vanilla decides when it sleeps, and whatever wakes
     * it up on either side (a target, water and thunder in vanilla; damage, a leash and love mode in the mod) wakes the
     * other side too.
     */
    @Unique
    private void mobmod$syncSleep() {
        var traits = this.mobmod$traits();
        boolean asleep = traits.isAsleep();
        this.mobmod$sleepRequested &= asleep;
        // The vanilla goal sees a sleeping fox with no shade or at the wrong time and gets it up in the same tick
        if (this.mobmod$sleepRequested && this.canSleep()) {
            this.setSleeping(true);
        }
        boolean sleeping = this.mobmod$self().isSleeping();
        if (sleeping && !this.canSleep()) {
            this.setSleeping(false);
            traits.wakeUp();
        } else if (asleep && !sleeping) {
            traits.wakeUp();
        } else if (!asleep && sleeping) {
            if (this.mobmod$wasAsleep) {
                this.setSleeping(false);
            } else {
                traits.fallAsleep();
            }
        }
        this.mobmod$wasAsleep = traits.isAsleep();
    }

    /*==========*/
    /*   DATA   */
    /*==========*/

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void mobmod$defineData(SynchedEntityData.Builder builder, CallbackInfo ci) {
        AnimalTraits.defineData(builder, MOBMOD$DATA_SEX, MOBMOD$DATA_SKIN_VARIANT, MOBMOD$DATA_ASLEEP);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void mobmod$save(ValueOutput output, CallbackInfo ci) {
        if (this.mobmod$adapted()) {
            this.mobmod$traits().save(output);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void mobmod$load(ValueInput input, CallbackInfo ci) {
        // Foxes from worlds saved before the mod get a random sex here
        if (this.mobmod$adapted()) {
            this.mobmod$traits().load(input);
            this.mobmod$wasAsleep = this.mobmod$traits().isAsleep();
        }
    }

    /*===========*/
    /*   TICKS   */
    /*===========*/

    @Inject(method = "tick", at = @At("TAIL"))
    private void mobmod$tick(CallbackInfo ci) {
        if (this.mobmod$adapted()) {
            this.mobmod$traits().tick();
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.mobmod$adapted()) {
            this.mobmod$traits().serverAiStep();
            this.mobmod$syncSleep();
        }
    }

    @Override
    protected void actuallyHurt(ServerLevel level, DamageSource source, float damage) {
        super.actuallyHurt(level, source, damage);
        if (this.mobmod$adapted()) {
            this.mobmod$traits().onHurt();
        }
    }

    /**
     * Asleep, only the soft snore of the shared rules, instead of the vanilla sleeping sound on top of it.
     */
    @Inject(method = "getAmbientSound", at = @At("RETURN"), cancellable = true)
    private void mobmod$quietWhileAsleep(CallbackInfoReturnable<SoundEvent> cir) {
        if (this.mobmod$adapted() && this.isAsleep()) {
            cir.setReturnValue(null);
        }
    }

    /*==============*/
    /*   GENETICS   */
    /*==============*/

    @Inject(method = "finalizeSpawn", at = @At("HEAD"))
    private void mobmod$rollGenes(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData groupData, CallbackInfoReturnable<SpawnGroupData> cir) {
        if (this.mobmod$adapted()) {
            this.mobmod$traits().onFinalizeSpawn(reason);
        }
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && (!this.mobmod$adapted() || this.mobmod$traits().isOppositeSex(other));
    }

    /**
     * The descriptor picks the real method over the bridge the compiler adds: the red or snow coat comes from vanilla.
     */
    @Inject(method = "getBreedOffspring(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/AgeableMob;)Lnet/minecraft/world/entity/animal/fox/Fox;", at = @At("RETURN"))
    private void mobmod$cubGenes(ServerLevel level, AgeableMob partner, CallbackInfoReturnable<Fox> cir) {
        ModCreature cub = ModCreature.of(cir.getReturnValue());
        if (this.mobmod$adapted() && cub != null) {
            this.mobmod$traits().giveGenesTo(cub, partner);
        }
    }

    /*==========*/
    /*   FOOD   */
    /*==========*/

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.mobmod$adapted() && this.mobmod$traits().feedWhileInjured(player, hand)) {
            if (!this.level().isClientSide()) {
                this.playEatingSound();
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }
}
