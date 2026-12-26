package com.otavi.mobmod.taming;

import com.otavi.mobmod.MobMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server: the name and dye color chosen in the name screen.
 */
public record RenamePetPayload(int entityId, String name, int color) implements CustomPacketPayload {
    public static final Type<RenamePetPayload> TYPE = new Type<>(MobMod.id("rename_pet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RenamePetPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, RenamePetPayload::entityId,
            ByteBufCodecs.STRING_UTF8, RenamePetPayload::name,
            ByteBufCodecs.VAR_INT, RenamePetPayload::color,
            RenamePetPayload::new);

    @Override
    public Type<RenamePetPayload> type() {
        return TYPE;
    }
}
