package com.otavi.mobmod.gametest;

import com.otavi.mobmod.core.ModItems;
import com.otavi.mobmod.core.ModMobs;
import com.otavi.mobmod.item.amulet.TamingAmuletItem;
import com.otavi.mobmod.taming.AmuletTaming;
import com.otavi.mobmod.taming.PetBond;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * The taming amulet: taming, charges, ownership, names, following and recipes.
 */
public class AmuletGameTests {
    @GameTest
    public void amuletWorksOnEveryListedAnimal(GameTestHelper helper) {
        var types = new java.util.ArrayList<EntityType<?>>(ModMobs.allAnimalTypes());
        types.addAll(List.of(EntityTypes.AXOLOTL, EntityTypes.BAT, EntityTypes.CAT, EntityTypes.CHICKEN, EntityTypes.COW,
                EntityTypes.DOLPHIN, EntityTypes.DONKEY, EntityTypes.SQUID, EntityTypes.GLOW_SQUID, EntityTypes.GOAT,
                EntityTypes.HORSE, EntityTypes.LLAMA, EntityTypes.MULE, EntityTypes.NAUTILUS, EntityTypes.OCELOT,
                EntityTypes.PANDA, EntityTypes.PARROT, EntityTypes.PIG, EntityTypes.POLAR_BEAR, EntityTypes.RABBIT,
                EntityTypes.SHEEP, EntityTypes.TURTLE, EntityTypes.WOLF));
        var player = playerWithAmulet(helper);
        for (var type : types) {
            var mob = (Mob) helper.spawn(type, new BlockPos(1, 2, 1));
            // A fresh amulet each time: one only tames five
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.TAMING_AMULET));
            AmuletTaming.use(player, InteractionHand.MAIN_HAND, mob);
            var bond = mob.getAttached(PetBond.TYPE);
            helper.assertTrue(bond != null && bond.owner().equals(player.getUUID()) && bond.following(),
                    type.toShortString() + " was not tamed");
            mob.discard();
        }
        for (var type : List.of(EntityTypes.MOOSHROOM, EntityTypes.TRADER_LLAMA, EntityTypes.ZOMBIE_NAUTILUS)) {
            var mob = helper.spawn(type, new BlockPos(1, 2, 1));
            helper.assertTrue(!mob.is(AmuletTaming.TAMEABLE), type.toShortString() + " should not be tameable");
            mob.discard();
        }
        helper.succeed();
    }

    @GameTest
    public void eachNewAnimalSpendsACharge(GameTestHelper helper) {
        var player = playerWithAmulet(helper);
        var amulet = player.getMainHandItem();
        var first = helper.spawn(EntityTypes.COW, new BlockPos(1, 2, 1));
        AmuletTaming.use(player, InteractionHand.MAIN_HAND, first);
        helper.assertTrue(TamingAmuletItem.charges(amulet) == 4, "taming should spend one charge");
        AmuletTaming.use(player, InteractionHand.MAIN_HAND, first);
        helper.assertTrue(!first.getAttached(PetBond.TYPE).following(), "the second click should stop it");
        AmuletTaming.use(player, InteractionHand.MAIN_HAND, first);
        helper.assertTrue(first.getAttached(PetBond.TYPE).following(), "the third click should call it again");
        helper.assertTrue(TamingAmuletItem.charges(amulet) == 4, "clicking one's own animal should not spend charges");

        for (int i = 0; i < 4; i++) {
            AmuletTaming.use(player, InteractionHand.MAIN_HAND, helper.spawn(EntityTypes.PIG, new BlockPos(1, 2, 1)));
        }
        var sixth = helper.spawn(EntityTypes.SHEEP, new BlockPos(1, 2, 1));
        AmuletTaming.use(player, InteractionHand.MAIN_HAND, sixth);
        helper.assertTrue(TamingAmuletItem.charges(amulet) == 0 && !amulet.isEmpty(), "a spent amulet stays, with no charges");
        helper.assertTrue(sixth.getAttached(PetBond.TYPE) == null, "a spent amulet should not tame");
        AmuletTaming.use(player, InteractionHand.MAIN_HAND, first);
        helper.assertTrue(!first.getAttached(PetBond.TYPE).following(), "a spent amulet should still command tamed animals");
        helper.succeed();
    }

    @GameTest
    public void anotherPlayersAnimalIsRefused(GameTestHelper helper) {
        var owner = playerWithAmulet(helper);
        var thief = playerWithAmulet(helper);
        var cow = helper.spawn(EntityTypes.COW, new BlockPos(1, 2, 1));
        AmuletTaming.use(owner, InteractionHand.MAIN_HAND, cow);
        var wolf = helper.spawn(EntityTypes.WOLF, new BlockPos(1, 2, 1));
        wolf.tame(owner);
        for (Mob mob : List.of(cow, wolf)) {
            var before = mob.getAttached(PetBond.TYPE);
            thief.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.TAMING_AMULET));
            // The mock players must be two different people for this to mean anything
            helper.assertTrue(!thief.getUUID().equals(owner.getUUID()), "mock players share an id");
            AmuletTaming.use(thief, InteractionHand.MAIN_HAND, mob);
            helper.assertTrue(java.util.Objects.equals(before, mob.getAttached(PetBond.TYPE)), "another player took the animal");
            helper.assertTrue(TamingAmuletItem.charges(thief.getMainHandItem()) == 5, "a refusal spent a charge");
        }
        helper.succeed();
    }

    @GameTest
    public void ownerNamesTheAnimalInColor(GameTestHelper helper) {
        var player = playerWithAmulet(helper);
        var lion = helper.spawn(ModMobs.ALL.get(4).type(), new BlockPos(1, 2, 1));
        var mob = (Mob) lion;
        AmuletTaming.use(player, InteractionHand.MAIN_HAND, mob);
        player.snapTo(mob.position());
        AmuletTaming.rename(player, mob, "  Simba  ", DyeColor.RED);
        var name = mob.getCustomName();
        helper.assertTrue(name != null && name.getString().equals("Simba"), "wrong name: " + name);
        helper.assertTrue(name.getStyle().getColor().getValue() == AmuletTaming.rgb(DyeColor.RED), "wrong name color");
        helper.assertTrue(mob.isCustomNameVisible(), "the name should be shown");

        AmuletTaming.rename(player, mob, "   ", DyeColor.BLUE);
        helper.assertTrue(mob.getCustomName().getString().equals("Simba"), "a blank name should keep the current one");
        AmuletTaming.rename(player, mob, "x".repeat(200), DyeColor.BLUE);
        helper.assertTrue(mob.getCustomName().getString().length() == AmuletTaming.MAX_NAME_LENGTH, "name not limited");

        var stranger = playerWithAmulet(helper);
        stranger.snapTo(mob.position());
        AmuletTaming.rename(stranger, mob, "Scar", DyeColor.BLACK);
        helper.assertTrue(!mob.getCustomName().getString().equals("Scar"), "a stranger renamed the animal");
        helper.succeed();
    }

    @GameTest(maxTicks = 200)
    public void cowFollowsTheAmulet(GameTestHelper helper) {
        followsOnLand(helper, EntityTypes.COW);
    }

    /**
     * A Brain mob, unlike the cow.
     */
    @GameTest(maxTicks = 200)
    public void camelFollowsTheAmulet(GameTestHelper helper) {
        followsOnLand(helper, EntityTypes.CAMEL);
    }

    @GameTest(maxTicks = 200)
    public void batFollowsTheAmulet(GameTestHelper helper) {
        follows(helper, EntityTypes.BAT);
    }

    @GameTest(maxTicks = 200)
    public void squidFollowsTheAmulet(GameTestHelper helper) {
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 8; z++) {
                for (int y = 0; y < 4; y++) {
                    boolean wall = x == 0 || z == 0 || x == 7 || z == 7 || y == 0;
                    helper.setBlock(new BlockPos(x, y, z), wall ? Blocks.GLASS : Blocks.WATER);
                }
            }
        }
        follows(helper, EntityTypes.SQUID);
    }

    @GameTest(maxTicks = 100)
    public void withoutTheAmuletInHandNothingFollows(GameTestHelper helper) {
        floor(helper);
        var player = playerInLevel(helper);
        var cow = helper.spawn(EntityTypes.COW, new BlockPos(1, 1, 1));
        // No goals of its own, so no random stroll: any path it takes comes from the amulet
        cow.getGoalSelector().removeAllGoals(goal -> true);
        cow.setAttached(PetBond.TYPE, new PetBond(player.getUUID(), true));
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(cow.getNavigation().isDone(), "walked to an owner with empty hands");
            leave(helper, player);
            helper.succeed();
        });
    }

    @GameTest
    public void amuletRecipesCraftAndRefill(GameTestHelper helper) {
        var gold = new ItemStack(Blocks.GOLD_BLOCK);
        var shard = new ItemStack(Items.AMETHYST_SHARD);
        var crafted = craft(helper, 3, List.of(
                gold, new ItemStack(Items.HEART_OF_THE_SEA), gold,
                shard, new ItemStack(Items.TOTEM_OF_UNDYING), shard,
                gold, new ItemStack(Items.DIAMOND), gold));
        helper.assertTrue(crafted.is(ModItems.TAMING_AMULET), "the amulet recipe gave " + crafted);

        var spent = new ItemStack(ModItems.TAMING_AMULET);
        spent.set(TamingAmuletItem.CHARGES, 0);
        var refilled = craft(helper, 2, List.of(spent, new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.GOLD_INGOT), shard));
        helper.assertTrue(refilled.is(ModItems.TAMING_AMULET) && TamingAmuletItem.charges(refilled) == 5,
                "the refill recipe gave " + refilled);
        helper.succeed();
    }

    private static ItemStack craft(GameTestHelper helper, int width, List<ItemStack> grid) {
        var input = CraftingInput.of(width, grid.size() / width, grid);
        var level = helper.getLevel();
        return level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, level)
                .map(recipe -> recipe.value().assemble(input))
                .orElse(ItemStack.EMPTY);
    }

    private static void followsOnLand(GameTestHelper helper, EntityType<? extends Mob> type) {
        floor(helper);
        follows(helper, type);
    }

    /**
     * The animal starts in one corner and the owner stands in the opposite one, holding the amulet.
     */
    private static void follows(GameTestHelper helper, EntityType<? extends Mob> type) {
        var player = playerInLevel(helper);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.TAMING_AMULET));
        var mob = helper.spawn(type, new BlockPos(1, 1, 1));
        AmuletTaming.use(player, InteractionHand.MAIN_HAND, mob);
        helper.succeedWhen(() -> {
            double distance = mob.distanceTo(player);
            helper.assertTrue(distance < 4.0, type.toShortString() + " is still " + distance + " blocks away");
            leave(helper, player);
        });
    }

    private static void floor(GameTestHelper helper) {
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 8; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
            }
        }
    }

    private static Player playerWithAmulet(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.TAMING_AMULET));
        return player;
    }

    /**
     * A player the animals can find, in the far corner of the test. Remove it with {@link #leave} before succeeding.
     */
    private static Player playerInLevel(GameTestHelper helper) {
        var player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        Vec3 spot = helper.absoluteVec(new Vec3(6.5, 1.0, 6.5));
        player.snapTo(spot);
        return player;
    }

    private static void leave(GameTestHelper helper, Player player) {
        helper.getLevel().getServer().getPlayerList().remove((net.minecraft.server.level.ServerPlayer) player);
    }
}
