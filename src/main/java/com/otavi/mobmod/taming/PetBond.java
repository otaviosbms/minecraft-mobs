package com.otavi.mobmod.taming;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.otavi.mobmod.MobMod;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.UUIDUtil;

import java.util.UUID;

/**
 * Who an animal was tamed by with the amulet, and whether it is following them. Saved with the entity.
 */
public record PetBond(UUID owner, boolean following) {
    private static final Codec<PetBond> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.fieldOf("owner").forGetter(PetBond::owner),
            Codec.BOOL.fieldOf("following").forGetter(PetBond::following)
    ).apply(instance, PetBond::new));

    public static final AttachmentType<PetBond> TYPE = AttachmentRegistry.createPersistent(MobMod.id("pet_bond"), CODEC);
}
