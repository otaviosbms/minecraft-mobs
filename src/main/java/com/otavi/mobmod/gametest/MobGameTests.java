package com.otavi.mobmod.gametest;

import com.otavi.mobmod.core.ModEntityTypes;
import com.otavi.mobmod.core.ModMobs;
import com.otavi.mobmod.entity.genetics.Sex;
import com.otavi.mobmod.entity.genetics.SkinVariant;
import com.otavi.mobmod.entity.traits.ModCreature;
import com.otavi.mobmod.mob.chimpanzee.ChimpanzeeMob;
import com.otavi.mobmod.mob.kangaroo.Kangaroo;
import com.otavi.mobmod.mob.kangaroo.KangarooMob;
import com.otavi.mobmod.mob.lion.Lion;
import com.otavi.mobmod.mob.lion.LionMob;
import com.otavi.mobmod.mob.meerkat.Meerkat;
import com.otavi.mobmod.mob.meerkat.MeerkatMob;
import com.otavi.mobmod.mob.sealion.SeaLion;
import com.otavi.mobmod.mob.sealion.SeaLionMob;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Smoke tests that cover every mob in {@link ModMobs#ALL} and every adapted vanilla animal in {@link ModMobs#ADAPTED},
 * so a new mob is tested without writing any test code.
 * Run with {@code ./gradlew runGameTestServer}; only loaded when Fabric's game test system is enabled.
 */
public class MobGameTests {
    @GameTest(maxTicks = 100)
    public void everyMobSpawnsAndSurvives(GameTestHelper helper) {
        var spawned = new ArrayList<Mob>();
        for (var type : ModMobs.allAnimalTypes()) {
            var entity = (Mob) helper.spawn(type, new BlockPos(1, 2, 1));
            helper.assertTrue(entity.getHealth() > 0, type.toShortString() + " spawned without health");
            helper.assertTrue(ModCreature.of(entity) != null, type.toShortString() + " does not follow the rules of the mod");
            spawned.add(entity);
        }
        helper.runAfterDelay(40, () -> {
            for (var entity : spawned) {
                helper.assertTrue(entity.isAlive(), entity.getType().toShortString() + " died right after spawning");
            }
            helper.succeed();
        });
    }

    @GameTest
    public void everyMobWithLootHasALootTable(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        for (var mob : ModMobs.ALL) {
            if (mob.loot() == null) {
                continue;
            }
            var key = mob.type().getDefaultLootTable().orElseThrow();
            var table = server.reloadableRegistries().getLootTable(key);
            helper.assertTrue(table != LootTable.EMPTY, mob.name() + " has no generated loot table, run ./gradlew runDatagen");
        }
        helper.succeed();
    }

    @GameTest
    public void malesAreBiggerThanFemales(GameTestHelper helper) {
        for (var animal : spawnAnimals(helper)) {
            var male = animal[0];
            var female = animal[1];
            creature(male).setSex(Sex.MALE);
            creature(female).setSex(Sex.FEMALE);
            helper.assertTrue(male.getScale() > female.getScale(), male.getType().toShortString() + " males should be bigger than females");
        }
        helper.succeed();
    }

    @GameTest
    public void onlyMaleAndFemaleCanMate(GameTestHelper helper) {
        for (var animal : spawnAnimals(helper)) {
            var first = animal[0];
            var second = animal[1];
            first.setInLove(null);
            second.setInLove(null);

            creature(first).setSex(Sex.MALE);
            creature(second).setSex(Sex.MALE);
            helper.assertTrue(!first.canMate(second), "two " + first.getType().toShortString() + " males should not mate");

            creature(second).setSex(Sex.FEMALE);
            helper.assertTrue(first.canMate(second) && second.canMate(first), first.getType().toShortString() + " male and female should mate");
        }
        helper.succeed();
    }

    @GameTest
    public void calvesInheritRareSkinVariants(GameTestHelper helper) {
        for (var animal : spawnAnimals(helper)) {
            var father = animal[0];
            var mother = animal[1];
            creature(father).setSkinVariant(SkinVariant.ALBINO);
            creature(mother).setSkinVariant(SkinVariant.ALBINO);
            // Two albino parents never have a normal calf: it is albino, or a mutation (albino/melanistic)
            for (int i = 0; i < 20; i++) {
                var calf = ModCreature.of(father.getBreedOffspring(helper.getLevel(), mother));
                helper.assertTrue(calf != null && calf.getSkinVariant() != SkinVariant.NORMAL, father.getType().toShortString() + " calf lost its parents' variant");
            }
        }
        helper.succeed();
    }

    @GameTest(maxTicks = 100)
    public void injuredMobsRegenerateOutOfCombat(GameTestHelper helper) {
        var injured = new ArrayList<Animal>();
        for (var animal : spawnAnimals(helper)) {
            var mob = animal[0];
            animal[1].discard();
            mob.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), mob.getMaxHealth() / 2);
            // Skip the delay after the damage
            creature(mob).setTicksSinceDamage(Integer.MAX_VALUE / 2);
            injured.add(mob);
        }
        float[] before = new float[injured.size()];
        for (int i = 0; i < injured.size(); i++) {
            before[i] = injured.get(i).getHealth();
        }
        // Three regeneration steps (one per second)
        helper.runAfterDelay(65, () -> {
            for (int i = 0; i < injured.size(); i++) {
                var mob = injured.get(i);
                float expected = mob.getMaxHealth() / 120.0F * 3.0F;
                helper.assertTrue(mob.getHealth() - before[i] >= expected * 0.99F,
                        mob.getType().toShortString() + " regenerated " + (mob.getHealth() - before[i]) + " instead of " + expected);
            }
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 100)
    public void mobsDoNotRegenerateRightAfterDamage(GameTestHelper helper) {
        var injured = new ArrayList<Animal>();
        for (var animal : spawnAnimals(helper)) {
            animal[1].discard();
            animal[0].hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), animal[0].getMaxHealth() / 2);
            injured.add(animal[0]);
        }
        float[] before = new float[injured.size()];
        for (int i = 0; i < injured.size(); i++) {
            before[i] = injured.get(i).getHealth();
        }
        // 3 s later: still inside the 10 s delay
        helper.runAfterDelay(60, () -> {
            for (int i = 0; i < injured.size(); i++) {
                helper.assertTrue(injured.get(i).getHealth() == before[i], injured.get(i).getType().toShortString() + " regenerated right after being hurt");
            }
            helper.succeed();
        });
    }

    @GameTest
    public void foodHealsInjuredMobs(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var foods = new ArrayList<Map.Entry<EntityType<?>, Item>>();
        for (var definition : ModMobs.ALL) {
            if (definition.food() != null && !definition.food().items().isEmpty()) {
                foods.add(Map.entry(definition.type(), definition.food().items().getFirst()));
            }
        }
        for (var adapted : ModMobs.ADAPTED) {
            foods.add(Map.entry(adapted.type(), adapted.sampleFood()));
        }
        for (var food : foods) {
            var name = food.getKey().toShortString();
            if (!(helper.spawn(food.getKey(), new BlockPos(1, 0, 1)) instanceof Animal animal)) {
                continue;
            }
            animal.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), animal.getMaxHealth() / 2);
            float before = animal.getHealth();
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(food.getValue(), 2));
            animal.mobInteract(player, InteractionHand.MAIN_HAND);
            float expected = animal.getMaxHealth() * 0.1F;
            helper.assertTrue(Math.abs(animal.getHealth() - before - expected) < 0.01F,
                    name + " healed " + (animal.getHealth() - before) + " instead of " + expected);
            helper.assertTrue(!animal.isInLove(), name + " fell in love instead of just eating");
            helper.assertTrue(player.getMainHandItem().getCount() == 1, name + " did not eat exactly one item");
        }
        helper.succeed();
    }

    @GameTest(maxTicks = 400)
    public void everyAnimalSleepsAndWakesUpWhenHurt(GameTestHelper helper) {
        // Sand, so the meerkat sleeps in its burrow
        sandFloor(helper);
        sleepInTurn(helper, ModMobs.allAnimalTypes(), 0);
    }

    /**
     * One animal at a time: spawned together they shove each other off the sand, and the fall wakes them up.
     */
    private static void sleepInTurn(GameTestHelper helper, List<EntityType<?>> types, int index) {
        if (index == types.size()) {
            helper.succeed();
            return;
        }
        if (!(helper.spawn(types.get(index), new BlockPos(2, 1, 2)) instanceof Animal animal)) {
            sleepInTurn(helper, types, index + 1);
            return;
        }
        var name = animal.getType().toShortString();
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(creature(animal).fallAsleep(), name + " could not fall asleep");
            // Long enough for the meerkat to dig in
            helper.runAfterDelay(Meerkat.DIG_LENGTH + 5, () -> {
                helper.assertTrue(creature(animal).isAsleep(), name + " is not asleep");
                // An animal hidden in its burrow cannot be hurt, so it sleeps on
                if (animal.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 1.0F)) {
                    helper.assertFalse(creature(animal).isAsleep(), name + " kept sleeping after being hurt");
                }
                animal.discard();
                sleepInTurn(helper, types, index + 1);
            });
        });
    }

    @GameTest(maxTicks = 100)
    public void chimpanzeeDoesNotWalkOffHighLedges(GameTestHelper helper) {
        // A single block 5 high: walking off it would be a fall far higher than Chimpanzee.SAFE_DROP
        var platform = new BlockPos(3, 5, 3);
        helper.setBlock(platform, Blocks.STONE);
        var chimpanzee = helper.spawn(ChimpanzeeMob.TYPE, platform.above());
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(chimpanzee.onGround(), "chimpanzee should be standing on the platform");
            double y = chimpanzee.getY();
            // Try to walk two blocks off the edge in one go
            chimpanzee.move(MoverType.SELF, new Vec3(2.0, 0.0, 0.0));
            helper.runAfterDelay(20, () -> {
                helper.assertTrue(Math.abs(chimpanzee.getY() - y) < 0.01, "chimpanzee walked off the ledge and fell");
                helper.succeed();
            });
        });
    }

    @GameTest(maxTicks = 600)
    public void chimpanzeeClimbsUpAndDownTrees(GameTestHelper helper) {
        // A small tree: a trunk 5 logs high with two layers of leaves around its top
        for (int y = 0; y < 5; y++) {
            helper.setBlock(new BlockPos(5, y, 5), Blocks.JUNGLE_LOG);
        }
        for (int x = 4; x <= 6; x++) {
            for (int z = 4; z <= 6; z++) {
                for (int y = 4; y <= 5; y++) {
                    if (x != 5 || z != 5 || y == 5) {
                        helper.setBlock(new BlockPos(x, y, z), Blocks.JUNGLE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
                    }
                }
            }
        }
        var chimpanzee = helper.spawn(ChimpanzeeMob.TYPE, new BlockPos(1, 0, 5));
        double groundY = chimpanzee.getY();
        chimpanzee.requestTreeClimb();
        // The client plays the climbing animation when the chimpanzee is climbable and off the ground
        boolean[] animated = {false};
        helper.succeedWhen(() -> {
            if (chimpanzee.isSlidingOnTrunk() && chimpanzee.onClimbable() && !chimpanzee.onGround()) {
                animated[0] = true;
            }
            if (chimpanzee.getY() < groundY + 5.5) {
                // Still on its way up: keep waiting
                helper.assertTrue(false, "chimpanzee did not reach the canopy");
            }
            helper.assertTrue(chimpanzee.isInTree(), "chimpanzee is up but not standing on the canopy");
            helper.assertTrue(animated[0], "chimpanzee climbed the trunk without the climbing animation state");
        });
    }

    /**
     * A chimpanzee that climbs a trunk like a spider (walking into it) used to get stuck under the first layer of
     * leaves, right where the trunk meets the canopy.
     */
    @GameTest(maxTicks = 400)
    public void chimpanzeeDoesNotGetStuckUnderTheCanopy(GameTestHelper helper) {
        buildTree(helper);
        // Right next to the trunk, under the leaves, pushing towards the top of the trunk
        var chimpanzee = helper.spawn(ChimpanzeeMob.TYPE, new BlockPos(5, 0, 4));
        var trunkTop = helper.absoluteVec(new Vec3(5.5, 6.0, 5.5));
        helper.succeedWhen(() -> {
            if (!chimpanzee.isInTree()) {
                chimpanzee.getNavigation().moveTo(trunkTop.x, trunkTop.y, trunkTop.z, 1.0);
            }
            helper.assertTrue(chimpanzee.isInTree(), "chimpanzee is stuck at " + chimpanzee.position().subtract(helper.absoluteVec(Vec3.ZERO)));
        });
    }

    /**
     * The trunk slide is not saved: a chimpanzee reloaded in the middle of the foliage must still get out on top.
     */
    @GameTest(maxTicks = 200)
    public void chimpanzeeInsideTheFoliageClimbsOut(GameTestHelper helper) {
        buildTree(helper);
        var chimpanzee = helper.spawn(ChimpanzeeMob.TYPE, new Vec3(4.5, 4.2, 4.5));
        helper.succeedWhen(() -> helper.assertTrue(chimpanzee.isInTree(), "chimpanzee is stuck at " + chimpanzee.position().subtract(helper.absoluteVec(Vec3.ZERO))));
    }

    /**
     * Jungle-like tree: a trunk 5 logs high, with two layers of leaves around its top that overhang the trunk sides.
     */
    private static void buildTree(GameTestHelper helper) {
        for (int y = 0; y < 5; y++) {
            helper.setBlock(new BlockPos(5, y, 5), Blocks.JUNGLE_LOG);
        }
        for (int x = 4; x <= 6; x++) {
            for (int z = 4; z <= 6; z++) {
                for (int y = 4; y <= 5; y++) {
                    if (x != 5 || z != 5 || y == 5) {
                        helper.setBlock(new BlockPos(x, y, z), Blocks.JUNGLE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
                    }
                }
            }
        }
    }

    @GameTest(maxTicks = 400)
    public void chimpanzeeClimbsDownWhenItsStayEnds(GameTestHelper helper) {
        for (int y = 0; y < 5; y++) {
            helper.setBlock(new BlockPos(5, y, 5), Blocks.JUNGLE_LOG);
        }
        for (int x = 4; x <= 6; x++) {
            for (int z = 4; z <= 6; z++) {
                helper.setBlock(new BlockPos(x, 5, z), Blocks.JUNGLE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
            }
        }
        // On top of the canopy, with its stay already over
        var chimpanzee = helper.spawn(ChimpanzeeMob.TYPE, new BlockPos(4, 6, 5));
        chimpanzee.endTreeStay();
        helper.succeedWhen(() -> {
            helper.assertTrue(chimpanzee.onGround() && chimpanzee.getY() < helper.absoluteVec(Vec3.ZERO).y + 1.0, "chimpanzee is still up the tree");
            helper.assertTrue(chimpanzee.getHealth() == chimpanzee.getMaxHealth(), "chimpanzee got hurt climbing down");
        });
    }

    @GameTest
    public void chimpanzeeThrowsFecesAtPlayers(GameTestHelper helper) {
        var chimpanzee = helper.spawn(ChimpanzeeMob.TYPE, new BlockPos(1, 0, 1));
        var target = helper.spawn(EntityTypes.PIG, new BlockPos(6, 0, 6));
        chimpanzee.throwFecesAt(target);
        helper.assertEntityPresent(ModEntityTypes.FECES);
        helper.succeed();
    }

    @GameTest(maxTicks = 100)
    public void meerkatStandsUpToKeepWatch(GameTestHelper helper) {
        var meerkat = helper.spawn(MeerkatMob.TYPE, new BlockPos(1, 0, 1));
        meerkat.requestWatch();
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(meerkat.isStanding(), "meerkat should be standing up on watch");
            helper.assertTrue(meerkat.getStandAmount(1.0F) == 1.0F, "meerkat should be fully up after a second");
            // Getting hurt drops it back on all fours to fight
            meerkat.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 1.0F);
            meerkat.setLastHurtByMob(helper.spawn(EntityTypes.PIG, new BlockPos(3, 0, 3)));
            helper.runAfterDelay(10, () -> {
                helper.assertFalse(meerkat.isStanding(), "a hurt meerkat should stop keeping watch");
                helper.succeed();
            });
        });
    }

    @GameTest(maxTicks = 100)
    public void meerkatsHuntSilverfish(GameTestHelper helper) {
        var meerkat = helper.spawn(MeerkatMob.TYPE, new BlockPos(1, 0, 1));
        var silverfish = helper.spawn(EntityTypes.SILVERFISH, new BlockPos(4, 0, 4));
        helper.succeedWhen(() -> helper.assertTrue(meerkat.getTarget() == silverfish, "meerkat is not hunting the silverfish"));
    }

    @GameTest(maxTicks = 200)
    public void meerkatDigsInAndComesBackOut(GameTestHelper helper) {
        sandFloor(helper);
        var meerkat = helper.spawn(MeerkatMob.TYPE, new BlockPos(2, 1, 2));
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(meerkat.burrow(Meerkat.HideReason.REST, 40), "meerkat could not dig into sand");
            helper.runAfterDelay(Meerkat.DIG_LENGTH + 2, () -> {
                helper.assertTrue(meerkat.isHidden(), "meerkat should be underground after digging");
                helper.assertFalse(meerkat.isPickable(), "an underground meerkat should not be hittable");
                float health = meerkat.getHealth();
                meerkat.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 4.0F);
                helper.assertTrue(meerkat.getHealth() == health, "an underground meerkat should not get hurt");
                // Comes back up on its own once the rest is over
                helper.succeedWhen(() -> helper.assertTrue(meerkat.getBurrowState() == Meerkat.BurrowState.SURFACE, "meerkat is still underground"));
            });
        });
    }

    @GameTest
    public void meerkatCannotDigIntoStone(GameTestHelper helper) {
        for (int x = 0; x < 5; x++) {
            for (int z = 0; z < 5; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
            }
        }
        var meerkat = helper.spawn(MeerkatMob.TYPE, new BlockPos(2, 1, 2));
        helper.runAfterDelay(5, () -> {
            helper.assertFalse(meerkat.burrow(Meerkat.HideReason.REST, 40), "meerkat dug into stone");
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 100)
    public void meerkatsHideFromMonsters(GameTestHelper helper) {
        sandFloor(helper);
        var first = helper.spawn(MeerkatMob.TYPE, new BlockPos(1, 1, 1));
        var second = helper.spawn(MeerkatMob.TYPE, new BlockPos(3, 1, 1));
        var husk = helper.spawn(EntityTypes.HUSK, new BlockPos(2, 1, 4));
        husk.setNoAi(true);
        helper.succeedWhen(() -> {
            helper.assertTrue(first.isBurrowed(), "meerkat did not hide from the husk");
            helper.assertTrue(second.isBurrowed(), "meerkat did not hide from the husk");
        });
    }

    /*==============*/
    /*   SEA LION   */
    /*==============*/

    @GameTest(maxTicks = 200)
    public void seaLionSitsUpAndClaps(GameTestHelper helper) {
        var seaLion = helper.spawn(SeaLionMob.TYPE, new BlockPos(2, 0, 2));
        // Lets it land first: it only claps on the ground
        helper.runAfterDelay(20, () -> {
            seaLion.requestClap();
            helper.runAfterDelay(SeaLion.SIT_LENGTH + SeaLion.CLAP_PERIOD + 5, () -> {
                helper.assertTrue(seaLion.isClapping(), "sea lion should be clapping");
                helper.assertTrue(seaLion.getSitAmount(1.0F) == 1.0F, "sea lion should be fully sitting up");
                helper.assertTrue(seaLion.getClapTicks() > 0, "sea lion is sitting up but its flippers are not moving");
                helper.assertTrue(seaLion.getNavigation().isDone(), "sea lion should stay still while it claps");
                // Getting hurt ends the show
                seaLion.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 1.0F);
                seaLion.setLastHurtByMob(helper.spawn(EntityTypes.PIG, new BlockPos(5, 0, 5)));
                helper.runAfterDelay(10, () -> {
                    helper.assertFalse(seaLion.isClapping(), "a hurt sea lion should stop clapping");
                    helper.succeed();
                });
            });
        });
    }

    @GameTest(maxTicks = 100)
    public void seaLionDoesNotClapInTheWater(GameTestHelper helper) {
        seaLionBeach(helper);
        var seaLion = helper.spawn(SeaLionMob.TYPE, new BlockPos(5, 0, 3));
        seaLion.requestClap();
        helper.runAfterDelay(40, () -> {
            helper.assertTrue(seaLion.isInWater(), "sea lion should be in the pool");
            helper.assertFalse(seaLion.isClapping(), "sea lion should not clap while swimming");
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 400)
    public void seaLionComesUpForAir(GameTestHelper helper) {
        seaLionBeach(helper);
        var seaLion = helper.spawn(SeaLionMob.TYPE, new BlockPos(5, 0, 3));
        seaLion.setAirSupply(100);
        helper.succeedWhen(() -> helper.assertTrue(seaLion.getAirSupply() > 200, "sea lion did not come up to breathe, air " + seaLion.getAirSupply()));
    }

    @GameTest(maxTicks = 400)
    public void seaLionGoesToTheWaterAndBackAshore(GameTestHelper helper) {
        seaLionBeach(helper);
        var seaLion = helper.spawn(SeaLionMob.TYPE, new BlockPos(1, 2, 3));
        helper.runAfterDelay(20, () -> {
            helper.assertFalse(seaLion.isInWater(), "sea lion should start on the sand");
            seaLion.requestCommute();
            boolean[] swam = {false};
            helper.succeedWhen(() -> {
                if (!swam[0]) {
                    swam[0] = seaLion.isUnderWater();
                    if (swam[0]) {
                        seaLion.requestCommute();
                    }
                    helper.assertTrue(swam[0], "sea lion did not get in the water");
                }
                helper.assertTrue(seaLion.onGround() && !seaLion.isInWater(), "sea lion did not come back ashore");
            });
        });
    }

    /**
     * Sand two blocks high on the low x side, a pool two blocks deep on the other, walled in so the water stays.
     */
    private static void seaLionBeach(GameTestHelper helper) {
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 7; z++) {
                for (int y = 0; y < 2; y++) {
                    boolean wall = x == 7 || z == 0 || z == 6;
                    helper.setBlock(new BlockPos(x, y, z), wall ? Blocks.STONE : x < 3 ? Blocks.SAND : Blocks.WATER);
                }
            }
        }
    }

    /*===========*/
    /*   CAMEL   */
    /*===========*/

    @GameTest(maxTicks = 200)
    public void camelKneelsToSleepAndGetsUpWhenItWakes(GameTestHelper helper) {
        sandFloor(helper);
        var camel = helper.spawn(EntityTypes.CAMEL, new BlockPos(2, 1, 2));
        // Lets it land first: it only sleeps on the ground
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(creature(camel).fallAsleep(), "camel could not fall asleep");
            helper.assertTrue(camel.isCamelSitting(), "a sleeping camel should kneel");
            // The vanilla AI sits and stands at random: asleep, it must stay down
            helper.runAfterDelay(80, () -> {
                helper.assertTrue(creature(camel).isAsleep() && camel.isCamelSitting(), "the camel got up in its sleep");
                creature(camel).wakeUp();
                helper.succeedWhen(() -> helper.assertFalse(camel.isCamelSitting(), "the camel stayed down after waking up"));
            });
        });
    }

    @GameTest
    public void camelHuskIsNotAdapted(GameTestHelper helper) {
        var husk = helper.spawn(EntityTypes.CAMEL_HUSK, new BlockPos(2, 1, 2));
        helper.assertTrue(ModCreature.of(husk) == null, "the camel husk should keep its vanilla behavior");
        helper.assertTrue(ModCreature.of(helper.spawn(EntityTypes.CAMEL, new BlockPos(2, 1, 2))) != null, "the camel should be adapted");
        helper.succeed();
    }

    /*===============*/
    /*   ARMADILLO   */
    /*===============*/

    @GameTest(maxTicks = 200)
    public void armadilloRollsUpToSleepAndRollsOutWhenItWakes(GameTestHelper helper) {
        sandFloor(helper);
        var armadillo = helper.spawn(EntityTypes.ARMADILLO, new BlockPos(2, 1, 2));
        // Lets it land first: it only sleeps on the ground
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(creature(armadillo).fallAsleep(), "armadillo could not fall asleep");
            helper.assertTrue(armadillo.isScared(), "a sleeping armadillo should roll up");
            // Past the roll-up animation it is fully in its shell, and stays there while it sleeps
            helper.runAfterDelay(60, () -> {
                helper.assertTrue(creature(armadillo).isAsleep(), "the armadillo woke up in its shell");
                helper.assertTrue(armadillo.getState() == Armadillo.ArmadilloState.SCARED, "the sleeping armadillo is not rolled up: " + armadillo.getState());
                creature(armadillo).wakeUp();
                helper.succeedWhen(() -> helper.assertFalse(armadillo.isScared(), "the armadillo stayed rolled up after waking up"));
            });
        });
    }

    /*=========*/
    /*   FOX   */
    /*=========*/

    @GameTest(maxTicks = 200)
    public void foxSleepFollowsTheGameFlag(GameTestHelper helper) {
        var fox = helper.spawn(EntityTypes.FOX, new BlockPos(2, 0, 2));
        // Lets it land first: it only sleeps on the ground
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(creature(fox).fallAsleep(), "fox could not fall asleep");
            helper.assertTrue(fox.isSleeping(), "a sleeping fox should be in the vanilla sleeping state");
            helper.runAfterDelay(10, () -> {
                helper.assertTrue(creature(fox).isAsleep() && fox.isSleeping(), "the fox woke up on its own");
                // Vanilla wakes it up when it gets a target: the mod follows
                fox.setTarget(helper.spawn(EntityTypes.PIG, new BlockPos(5, 0, 5)));
                helper.runAfterDelay(5, () -> {
                    helper.assertFalse(fox.isSleeping(), "vanilla should wake up a fox with a target");
                    helper.assertFalse(creature(fox).isAsleep(), "the mod should follow when vanilla wakes the fox up");
                    fox.setTarget(null);
                    helper.assertTrue(creature(fox).fallAsleep(), "fox could not fall back asleep");
                    // The mod wakes it up when it gets hurt: vanilla follows
                    fox.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 1.0F);
                    helper.assertFalse(creature(fox).isAsleep(), "a hurt fox should wake up");
                    helper.runAfterDelay(3, () -> {
                        helper.assertFalse(fox.isSleeping(), "vanilla should follow when the mod wakes the fox up");
                        helper.succeed();
                    });
                });
            });
        });
    }

    @GameTest
    public void foxKeepsItsVanillaCoat(GameTestHelper helper) {
        var father = helper.spawn(EntityTypes.FOX, new BlockPos(1, 2, 1));
        var mother = helper.spawn(EntityTypes.FOX, new BlockPos(1, 2, 1));
        father.setComponent(DataComponents.FOX_VARIANT, Fox.Variant.SNOW);
        mother.setComponent(DataComponents.FOX_VARIANT, Fox.Variant.SNOW);
        creature(father).setSkinVariant(SkinVariant.ALBINO);
        creature(mother).setSkinVariant(SkinVariant.ALBINO);
        var cub = father.getBreedOffspring(helper.getLevel(), mother);
        helper.assertTrue(cub != null && cub.getVariant() == Fox.Variant.SNOW, "the cub of two snow foxes should be a snow fox");
        helper.assertTrue(creature(cub).getSkinVariant() != SkinVariant.NORMAL, "the cub should get the genes of the mod too");
        helper.succeed();
    }

    /*==========*/
    /*   FROG   */
    /*==========*/

    @GameTest(maxTicks = 100)
    public void frogsAndTadpolesAreSmall(GameTestHelper helper) {
        var frog = helper.spawn(EntityTypes.FROG, new BlockPos(1, 0, 1));
        var tadpole = helper.spawn(EntityTypes.TADPOLE, new BlockPos(3, 0, 3));
        creature(frog).setSex(Sex.FEMALE);
        // The hitbox follows the scale attribute on the next tick
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(frog.getBbWidth() < 0.2F && frog.getBbHeight() < 0.2F, "frog should be small, its hitbox is " + frog.getBbWidth() + " x " + frog.getBbHeight());
            helper.assertTrue(tadpole.getScale() == frog.getScale(), "tadpoles should shrink with the frogs");
            creature(frog).setSex(Sex.MALE);
            helper.runAfterDelay(2, () -> {
                helper.assertTrue(frog.getBbWidth() < 0.25F, "a male frog should be small too, its hitbox is " + frog.getBbWidth());
                helper.succeed();
            });
        });
    }

    @GameTest(maxTicks = 200)
    public void frogStaysPutWhileAsleep(GameTestHelper helper) {
        var frog = helper.spawn(EntityTypes.FROG, new BlockPos(2, 0, 2));
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(creature(frog).fallAsleep(), "frog could not fall asleep");
            // Lets it finish sliding from whatever it was doing
            helper.runAfterDelay(20, () -> {
                var position = frog.position();
                helper.runAfterDelay(80, () -> {
                    helper.assertTrue(creature(frog).isAsleep(), "the frog woke up on its own");
                    helper.assertTrue(frog.position().distanceTo(position) < 0.01, "a sleeping frog should not move, it went " + frog.position().distanceTo(position));
                    creature(frog).wakeUp();
                    helper.succeed();
                });
            });
        });
    }

    @GameTest
    public void femaleFrogLaysTheEggs(GameTestHelper helper) {
        var male = helper.spawn(EntityTypes.FROG, new BlockPos(1, 0, 1));
        var female = helper.spawn(EntityTypes.FROG, new BlockPos(1, 0, 1));
        creature(male).setSex(Sex.MALE);
        creature(female).setSex(Sex.FEMALE);
        male.spawnChildFromBreeding(helper.getLevel(), female);
        helper.assertTrue(female.getBrain().hasMemoryValue(MemoryModuleType.IS_PREGNANT), "the female should be the one to lay the eggs");
        helper.assertFalse(male.getBrain().hasMemoryValue(MemoryModuleType.IS_PREGNANT), "a male should not lay eggs");
        helper.succeed();
    }

    /*==========*/
    /*   LION   */
    /*==========*/

    @GameTest
    public void lionessesDefendTheMaleOfThePride(GameTestHelper helper) {
        var male = lion(helper, Sex.MALE, 1);
        var lioness = lion(helper, Sex.FEMALE, 3);
        var otherLioness = lion(helper, Sex.FEMALE, 4);
        var otherMale = lion(helper, Sex.MALE, 5);
        var attacker = helper.spawn(EntityTypes.PIG, new BlockPos(6, 0, 6));
        male.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(attacker), 1.0F);
        helper.assertTrue(lioness.getTarget() == attacker, "a lioness did not defend the male");
        helper.assertTrue(otherLioness.getTarget() == attacker, "a lioness did not defend the male");
        helper.assertTrue(otherMale.getTarget() == null, "only lionesses should defend the pride");
        helper.succeed();
    }

    @GameTest
    public void lionessesDefendTheCubs(GameTestHelper helper) {
        var cub = lion(helper, Sex.FEMALE, 1);
        cub.setAge(-24000);
        var male = lion(helper, Sex.MALE, 3);
        var lioness = lion(helper, Sex.FEMALE, 4);
        var attacker = helper.spawn(EntityTypes.PIG, new BlockPos(6, 0, 6));
        cub.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(attacker), 1.0F);
        helper.assertTrue(lioness.getTarget() == attacker, "the lioness did not defend the cub");
        helper.assertTrue(male.getTarget() == null, "only lionesses should defend the pride");
        helper.succeed();
    }

    @GameTest
    public void lionessesHuntTogetherAndMalesDoNot(GameTestHelper helper) {
        var lioness = lion(helper, Sex.FEMALE, 1);
        var otherLioness = lion(helper, Sex.FEMALE, 2);
        var male = lion(helper, Sex.MALE, 3);
        helper.assertFalse(male.isHungry(), "males should not hunt");
        var sheep = helper.spawn(EntityTypes.SHEEP, new BlockPos(6, 0, 6));
        lioness.setTarget(sheep);
        helper.assertTrue(otherLioness.getTarget() == sheep, "the other lioness did not join the hunt");
        helper.assertTrue(male.getTarget() == null, "the male joined the hunt");
        helper.succeed();
    }

    @GameTest
    public void thePrideSharesTheKill(GameTestHelper helper) {
        var lioness = lion(helper, Sex.FEMALE, 1);
        var male = lion(helper, Sex.MALE, 2);
        var sheep = helper.spawn(EntityTypes.SHEEP, new BlockPos(1, 0, 2));
        sheep.setHealth(1.0F);
        lioness.doHurtTarget(helper.getLevel(), sheep);
        helper.assertFalse(sheep.isAlive(), "the sheep survived the bite");
        helper.assertTrue(lioness.isFed() && male.isFed(), "the pride did not eat the kill");
        helper.assertFalse(lioness.isHungry(), "a fed lioness should not hunt");
        helper.succeed();
    }

    /*==============*/
    /*   KANGAROO   */
    /*==============*/

    @GameTest
    public void kangarooMalesDefendTheMobAndFemalesDoNotFight(GameTestHelper helper) {
        var female = kangaroo(helper, Sex.FEMALE, 1);
        var male = kangaroo(helper, Sex.MALE, 3);
        var otherFemale = kangaroo(helper, Sex.FEMALE, 4);
        var attacker = helper.spawn(EntityTypes.PIG, new BlockPos(6, 0, 6));
        // Not on the tick it spawns: the game ignores damage taken on tick 0 when picking who to fight back
        helper.runAfterDelay(5, () -> {
            female.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(attacker), 1.0F);
            helper.succeedWhen(() -> {
                helper.assertTrue(male.getTarget() == attacker, "the male did not defend the female");
                helper.assertTrue(female.getTarget() == null && otherFemale.getTarget() == null, "females should flee, not fight");
            });
        });
    }

    @GameTest(maxTicks = 100)
    public void kangarooStandsUpToKeepWatch(GameTestHelper helper) {
        var kangaroo = kangaroo(helper, Sex.FEMALE, 1);
        kangaroo.requestWatch();
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(kangaroo.isStanding(), "kangaroo should be standing up on watch");
            helper.assertTrue(kangaroo.getStandAmount(1.0F) == 1.0F, "kangaroo should be fully up after a second");
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 100)
    public void kangarooHopsWhenItMoves(GameTestHelper helper) {
        var kangaroo = kangaroo(helper, Sex.FEMALE, 1);
        var target = helper.absoluteVec(new Vec3(1.5, 0.0, 6.5));
        helper.succeedWhen(() -> {
            // Kept on its way, in case another goal (a stroll, a watch) takes over the navigation
            if (!kangaroo.getNavigation().isInProgress()) {
                kangaroo.getNavigation().moveTo(target.x, target.y, target.z, 1.0);
            }
            helper.assertTrue(kangaroo.tickCount > 5 && !kangaroo.onGround(), "kangaroo did not hop");
        });
    }

    private static Kangaroo kangaroo(GameTestHelper helper, Sex sex, int x) {
        var kangaroo = helper.spawn(KangarooMob.TYPE, new BlockPos(x, 0, 1));
        kangaroo.setSex(sex);
        return kangaroo;
    }

    private static Lion lion(GameTestHelper helper, Sex sex, int x) {
        var lion = helper.spawn(LionMob.TYPE, new BlockPos(x, 0, 1));
        lion.setSex(sex);
        return lion;
    }

    private static void sandFloor(GameTestHelper helper) {
        for (int x = 0; x < 5; x++) {
            for (int z = 0; z < 6; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.SAND);
            }
        }
    }

    /**
     * Two adults of every animal that follows the rules of the mod, made from scratch or adapted.
     */
    private static List<Animal[]> spawnAnimals(GameTestHelper helper) {
        var pairs = new ArrayList<Animal[]>();
        for (var type : ModMobs.allAnimalTypes()) {
            var first = helper.spawn(type, new BlockPos(1, 2, 1));
            var second = helper.spawn(type, new BlockPos(1, 2, 1));
            if (first instanceof Animal a && second instanceof Animal b && ModCreature.of(a) != null && ModCreature.of(b) != null) {
                pairs.add(new Animal[]{a, b});
            }
        }
        return pairs;
    }

    private static ModCreature creature(Animal animal) {
        return Objects.requireNonNull(ModCreature.of(animal), animal.getType().toShortString() + " is not a mod creature");
    }
}
