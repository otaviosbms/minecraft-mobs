package com.otavi.mobmod.taming;

import com.otavi.mobmod.MobMod;
import com.otavi.mobmod.item.amulet.TamingAmuletItem;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringUtil;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * What the amulet does when used on an animal, and the renaming of a tamed one.
 * <ul>
 *     <li>An animal without an owner is tamed: one charge, and it starts following.</li>
 *     <li>On one's own animal it turns following on and off.</li>
 *     <li>Sneaking on one's own animal opens the name screen again.</li>
 * </ul>
 */
public final class AmuletTaming {
    public static final TagKey<EntityType<?>> TAMEABLE = TagKey.create(Registries.ENTITY_TYPE, MobMod.id("amulet_tameable"));
    public static final int MAX_NAME_LENGTH = 50;

    public static final String MESSAGE_NOT_YOURS = "message.mobmod.amulet.not_yours";
    public static final String MESSAGE_NO_CHARGES = "message.mobmod.amulet.no_charges";
    public static final String MESSAGE_FOLLOWING = "message.mobmod.amulet.following";
    public static final String MESSAGE_STAYING = "message.mobmod.amulet.staying";

    /**
     * How far from the animal the name screen can still confirm, on top of the interaction range.
     */
    private static final double RENAME_EXTRA_RANGE = 4.0;

    private AmuletTaming() {
    }

    public static void init() {
        // Runs before the vanilla interaction, so the amulet does not mount the horse nor sit the wolf down
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (player.isSpectator() || !(entity instanceof Mob mob) || !canUseOn(player.getItemInHand(hand), mob)) {
                return InteractionResult.PASS;
            }
            if (!level.isClientSide()) {
                use(player, hand, mob);
            }
            return InteractionResult.SUCCESS;
        });
    }

    private static boolean canUseOn(ItemStack stack, Mob mob) {
        return stack.getItem() instanceof TamingAmuletItem && mob.isAlive() && mob.is(TAMEABLE);
    }

    /**
     * Server side of using the amulet held in {@code hand} on {@code mob}.
     */
    public static void use(Player player, InteractionHand hand, Mob mob) {
        ItemStack stack = player.getItemInHand(hand);
        if (!canUseOn(stack, mob)) {
            return;
        }
        PetBond bond = mob.getAttached(PetBond.TYPE);
        UUID owner = bond != null ? bond.owner() : vanillaOwner(mob);
        if (owner != null && !owner.equals(player.getUUID())) {
            player.sendOverlayMessage(Component.translatable(MESSAGE_NOT_YOURS));
            return;
        }
        if (owner == null) {
            tame(player, stack, mob);
        } else if (player.isSecondaryUseActive()) {
            // Tamed by the game (bones, fish...) and never by the amulet: renaming it makes it known to the amulet
            if (bond == null) {
                mob.setAttached(PetBond.TYPE, new PetBond(owner, false));
            }
            openNameScreen(player, mob);
        } else {
            setFollowing(player, mob, bond == null || !bond.following());
        }
    }

    private static void tame(Player player, ItemStack stack, Mob mob) {
        int charges = TamingAmuletItem.charges(stack);
        if (charges <= 0) {
            player.sendOverlayMessage(Component.translatable(MESSAGE_NO_CHARGES));
            return;
        }
        if (!player.hasInfiniteMaterials()) {
            stack.set(TamingAmuletItem.CHARGES, charges - 1);
        }
        mob.setAttached(PetBond.TYPE, new PetBond(player.getUUID(), true));
        mob.setPersistenceRequired();
        tameAsTheGameDoes(player, mob);
        calmDown(mob);

        if (mob.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.HEART, mob.getX(), mob.getY() + mob.getBbHeight(), mob.getZ(),
                    7, mob.getBbWidth() * 0.5, 0.3, mob.getBbWidth() * 0.5, 0.0);
            level.playSound(null, mob.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 1.0F, 1.0F);
        }
        openNameScreen(player, mob);
    }

    private static void setFollowing(Player player, Mob mob, boolean following) {
        mob.setAttached(PetBond.TYPE, new PetBond(player.getUUID(), following));
        mob.setPersistenceRequired();
        if (!following) {
            mob.getNavigation().stop();
        }
        player.sendOverlayMessage(Component.translatable(following ? MESSAGE_FOLLOWING : MESSAGE_STAYING, mob.getDisplayName()));
    }

    /**
     * Animals the game can already tame also become tamed for it, so their own behaviour (riding, sitting, defending
     * the owner) works.
     */
    private static void tameAsTheGameDoes(Player player, Mob mob) {
        if (mob instanceof TamableAnimal tamable) {
            tamable.tame(player);
        } else if (mob instanceof AbstractHorse horse) {
            horse.setTamed(true);
            horse.setOwner(player);
        }
    }

    @Nullable
    private static UUID vanillaOwner(Mob mob) {
        EntityReference<LivingEntity> owner = switch (mob) {
            case TamableAnimal tamable -> tamable.getOwnerReference();
            case AbstractHorse horse -> horse.getOwnerReference();
            default -> null;
        };
        return owner == null ? null : owner.getUUID();
    }

    private static void calmDown(Mob mob) {
        mob.setTarget(null);
        mob.setLastHurtByMob(null);
        mob.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
        if (mob instanceof NeutralMob neutral) {
            neutral.stopBeingAngry();
        }
    }

    private static void openNameScreen(Player player, Mob mob) {
        if (player instanceof ServerPlayer serverPlayer && ServerPlayNetworking.canSend(serverPlayer, OpenPetNamePayload.TYPE)) {
            var name = mob.getCustomName();
            ServerPlayNetworking.send(serverPlayer,
                    new OpenPetNamePayload(mob.getId(), name == null ? "" : name.getString(), nameColor(name).getId()));
        }
    }

    private static DyeColor nameColor(@Nullable Component name) {
        TextColor color = name == null ? null : name.getStyle().getColor();
        if (color != null) {
            for (DyeColor dye : DyeColor.values()) {
                if (rgb(dye) == color.getValue()) {
                    return dye;
                }
            }
        }
        return DyeColor.WHITE;
    }

    /**
     * The color of a name in that dye. The same colors the game writes on signs, which it no longer exposes.
     */
    public static int rgb(DyeColor color) {
        return switch (color) {
            case WHITE -> 0xFFFFFF;
            case ORANGE -> 0xFF681F;
            case MAGENTA -> 0xFF00FF;
            case LIGHT_BLUE -> 0x9AC0CD;
            case YELLOW -> 0xFFFF00;
            case LIME -> 0xBFFF00;
            case PINK -> 0xFF69B4;
            case GRAY -> 0x808080;
            case LIGHT_GRAY -> 0xD3D3D3;
            case CYAN -> 0x00FFFF;
            case PURPLE -> 0xA020F0;
            case BLUE -> 0x0000FF;
            case BROWN -> 0x8B4513;
            case GREEN -> 0x00FF00;
            case RED -> 0xFF0000;
            case BLACK -> 0x000000;
        };
    }

    /**
     * Names an animal, as asked by the name screen. Checks everything again, as the request comes from the client. A
     * blank name keeps the current one.
     */
    public static void rename(Player player, Mob mob, String name, DyeColor color) {
        PetBond bond = mob.getAttached(PetBond.TYPE);
        boolean holdingAmulet = player.getMainHandItem().getItem() instanceof TamingAmuletItem
                || player.getOffhandItem().getItem() instanceof TamingAmuletItem;
        if (bond == null || !bond.owner().equals(player.getUUID()) || !holdingAmulet || !mob.isAlive()
                || !player.isWithinEntityInteractionRange(mob, RENAME_EXTRA_RANGE)) {
            return;
        }
        String clean = StringUtil.filterText(name).strip();
        if (clean.length() > MAX_NAME_LENGTH) {
            clean = clean.substring(0, MAX_NAME_LENGTH);
        }
        if (clean.isEmpty()) {
            return;
        }
        mob.setCustomName(Component.literal(clean).withColor(rgb(color)));
        mob.setCustomNameVisible(true);
    }
}
