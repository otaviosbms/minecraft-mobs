package com.otavi.mobmod.mixin;

import com.otavi.mobmod.taming.AmuletFollow;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Animals tamed with the amulet follow their owner. At the end of the AI step, so it wins over goals and Brain.
 */
@Mixin(Mob.class)
public abstract class MobFollowMixin {
    @Inject(method = "serverAiStep", at = @At("TAIL"))
    private void mobmod$followOwner(CallbackInfo ci) {
        AmuletFollow.tick((Mob) (Object) this);
    }
}
