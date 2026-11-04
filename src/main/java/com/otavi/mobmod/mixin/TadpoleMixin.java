package com.otavi.mobmod.mixin;

import com.otavi.mobmod.mob.frog.FrogAdaptation;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tadpoles shrink with the frogs ({@link FrogAdaptation#SCALE}), or a frog would come out smaller than its own tadpole.
 * They are otherwise vanilla: no sex or skin variant until they grow up.
 */
@Mixin(Tadpole.class)
public abstract class TadpoleMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void mobmod$shrink(CallbackInfo ci) {
        FrogAdaptation.applyScale((Tadpole) (Object) this);
    }

    /**
     * Saved attributes overwrite it, and tadpoles from worlds saved before the mod are still full size.
     */
    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void mobmod$shrinkAfterLoading(ValueInput input, CallbackInfo ci) {
        FrogAdaptation.applyScale((Tadpole) (Object) this);
    }
}
