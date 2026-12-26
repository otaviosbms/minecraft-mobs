package com.otavi.mobmod.taming;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.DyeColor;

/**
 * Registers everything behind the taming amulet.
 */
public final class ModTaming {
    private ModTaming() {
    }

    public static void init() {
        // Loads the attachment type before any entity is read from disk
        Object attachment = PetBond.TYPE;
        PayloadTypeRegistry.clientboundPlay().register(OpenPetNamePayload.TYPE, OpenPetNamePayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RenamePetPayload.TYPE, RenamePetPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(RenamePetPayload.TYPE, (payload, context) -> {
            if (context.player().level().getEntity(payload.entityId()) instanceof Mob mob) {
                AmuletTaming.rename(context.player(), mob, payload.name(), DyeColor.byId(payload.color()));
            }
        });
        AmuletTaming.init();
    }
}
