package com.otavi.mobmod.mixin;

import com.otavi.mobmod.entity.genetics.Sex;
import com.otavi.mobmod.entity.traits.AnimalTraits;
import com.otavi.mobmod.entity.traits.ModCreature;
import com.otavi.mobmod.mob.frog.FrogAdaptation;
import com.otavi.mobmod.mob.frog.FrogSleep;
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
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Adapts the vanilla frog to the rules of the mod, like {@link ArmadilloMixin} does for the armadillo: it becomes a
 * {@link ModCreature} and wires the shared {@link AnimalTraits} into the vanilla methods. Sleep follows
 * {@link FrogSleep}, since the frog's AI is a brain; its size comes from {@link FrogAdaptation#SCALE}.
 * <p>
 * Frogs breed through frogspawn, a block that knows nothing about its parents, so a frog that grows from a tadpole
 * gets a new sex and a natural roll of its skin variant: skin variants are not inherited here.
 */
@Mixin(Frog.class)
public abstract class FrogMixin extends Animal implements ModCreature {
    @Unique
    private static final EntityDataAccessor<Byte> MOBMOD$DATA_SEX = SynchedEntityData.defineId(Frog.class, EntityDataSerializers.BYTE);
    @Unique
    private static final EntityDataAccessor<Byte> MOBMOD$DATA_SKIN_VARIANT = SynchedEntityData.defineId(Frog.class, EntityDataSerializers.BYTE);
    @Unique
    private static final EntityDataAccessor<Boolean> MOBMOD$DATA_ASLEEP = SynchedEntityData.defineId(Frog.class, EntityDataSerializers.BOOLEAN);

    @Unique
    @Nullable
    private AnimalTraits mobmod$traits;
    @Unique
    @Nullable
    private FrogSleep mobmod$sleep;

    protected FrogMixin(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Unique
    private Frog mobmod$self() {
        return (Frog) (Object) this;
    }

    @Unique
    private boolean mobmod$adapted() {
        return FrogAdaptation.isAdapted(this.mobmod$self());
    }

    @Unique
    private FrogSleep mobmod$sleep() {
        if (this.mobmod$sleep == null) {
            this.mobmod$sleep = new FrogSleep();
        }
        return this.mobmod$sleep;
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

    @Override
    public boolean fallAsleep() {
        return this.mobmod$sleep().fallAsleepNow(this.mobmod$self());
    }

    /*==========*/
    /*   SIZE   */
    /*==========*/

    @Inject(method = "<init>", at = @At("TAIL"))
    private void mobmod$shrink(CallbackInfo ci) {
        if (this.mobmod$adapted()) {
            FrogAdaptation.applyScale(this);
        }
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
        // Frogs from worlds saved before the mod get a random sex and the new size here
        if (this.mobmod$adapted()) {
            FrogAdaptation.applyScale(this);
            this.mobmod$traits().load(input);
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

    /**
     * Asleep, the vanilla brain does not run at all: it would have it walk, jump and croak. It carries on from where it
     * was once it wakes up.
     */
    @Inject(method = "customServerAiStep", at = @At("HEAD"), cancellable = true)
    private void mobmod$serverAiStep(ServerLevel level, CallbackInfo ci) {
        if (this.mobmod$adapted()) {
            this.mobmod$traits().serverAiStep();
            this.mobmod$sleep().tick(this.mobmod$self());
            if (this.isAsleep()) {
                ci.cancel();
            }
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
     * No croaking in the middle of the night (the frog does not override baseTick, so the sound is muted here).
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

    /**
     * Also runs when a tadpole grows into a frog: that is where the sex and the skin variant of a new frog come from.
     */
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
     * In the game, whichever frog of the couple runs this lays the eggs. Here it is always the female.
     */
    @Inject(method = "spawnChildFromBreeding", at = @At("HEAD"), cancellable = true)
    private void mobmod$femaleLaysTheEggs(ServerLevel level, Animal partner, CallbackInfo ci) {
        if (this.mobmod$adapted() && this.getSex() == Sex.MALE && ModCreature.of(partner) != null && partner instanceof Frog) {
            partner.spawnChildFromBreeding(level, this);
            ci.cancel();
        }
    }

    @Inject(method = "getBreedOffspring", at = @At("RETURN"))
    private void mobmod$offspringGenes(ServerLevel level, AgeableMob partner, CallbackInfoReturnable<AgeableMob> cir) {
        ModCreature offspring = ModCreature.of(cir.getReturnValue());
        if (this.mobmod$adapted() && offspring != null) {
            this.mobmod$traits().giveGenesTo(offspring, partner);
        }
    }

    /*==========*/
    /*   FOOD   */
    /*==========*/

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.mobmod$adapted() && this.mobmod$traits().feedWhileInjured(player, hand)) {
            if (!this.level().isClientSide()) {
                this.mobmod$self().playEatingSound();
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }
}
