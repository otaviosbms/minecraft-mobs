package com.otavi.mobmod.taming;

import com.otavi.mobmod.MobMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server to client: open the name screen of an animal, filled with its current name and color.
 */
public record OpenPetNamePayload(int entityId, String name, int color) implements CustomPacketPayload {
    public static final Type<OpenPetNamePayload> TYPE = new Type<>(MobMod.id("open_pet_name"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenPetNamePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, OpenPetNamePayload::entityId,
            ByteBufCodecs.STRING_UTF8, OpenPetNamePayload::name,
            ByteBufCodecs.VAR_INT, OpenPetNamePayload::color,
            OpenPetNamePayload::new);

    @Override
    public Type<OpenPetNamePayload> type() {
        return TYPE;
    }
}
