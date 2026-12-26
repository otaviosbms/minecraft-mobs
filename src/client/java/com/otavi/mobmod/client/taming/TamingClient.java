package com.otavi.mobmod.client.taming;

import com.otavi.mobmod.taming.OpenPetNamePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.world.item.DyeColor;

public final class TamingClient {
    private TamingClient() {
    }

    public static void init() {
        ClientPlayNetworking.registerGlobalReceiver(OpenPetNamePayload.TYPE, (payload, context) ->
                context.client().gui.setScreen(new PetNameScreen(payload.entityId(), payload.name(), DyeColor.byId(payload.color()))));
    }
}
