package com.kragnoth.kskillsperks.devtest;

import com.breakinblocks.neovitae.common.block.NVBlocks;
import com.breakinblocks.neovitae.common.blockentity.AraVitaeTile;
import com.breakinblocks.neovitae.common.datacomponent.Binding;
import com.breakinblocks.neovitae.common.datacomponent.NVDataComponents;
import com.breakinblocks.neovitae.common.datacomponent.SpiritusType;
import com.breakinblocks.neovitae.spiritus.PlayerSpiritusHandler;
import com.breakinblocks.neovitae.util.helper.AnimaHelper;
import com.kragnoth.kskillsperks.KSkillsPerks;
import com.kragnoth.kskillsperks.net.PerkActionPayload;
import com.kragnoth.kskillsperks.perk.IndustryTicker;
import com.kragnoth.kskillsperks.perk.Perk;
import com.kragnoth.kskillsperks.perk.PerkManager;
import com.kragnoth.kskillsperks.perk.ReachToggle;
import com.kragnoth.kskillsperks.perk.ServerActions;
import com.kragnoth.kskillsperks.perk.ThiefPerk;
import com.kragnoth.kskillsperks.perk.TradePerks;
import com.kragnoth.kskillsperks.xp.Activities;
import com.kragnoth.kskillsperks.xp.Activity;
import com.kragnoth.kskillsperks.xp.Discoveries;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.leclowndu93150.thaumaturge.api.warp.WarpHelper;
import com.leclowndu93150.thaumaturge.api.warp.WarpType;
import com.leclowndu93150.thaumaturge.content.research.pool.AspectPools;
import com.leclowndu93150.thaumaturge.content.research.scan.ScanBindings;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.puffish.skillsmod.api.Category;
import net.puffish.skillsmod.api.SkillsAPI;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/** Dev-only server tests (runPackGameTestServer), left out of the jar. They need the pack's mods and its kskills trees. */
public final class PerkTests {
    private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS = DeferredRegister.create(Registries.TEST_FUNCTION, KSkillsPerks.MOD_ID);
    private static final Map<String, Consumer<GameTestHelper>> TESTS = new LinkedHashMap<>();
    private static final List<String> TREES = List.of("melee", "ranged", "engineer", "builder", "farmer", "explorer", "blood", "thaumaturgy");

    public static void init(IEventBus modBus) {
        TESTS.put("trees_load", PerkTests::treesLoad);
        TESTS.put("bare_as_netherite", PerkTests::bareAsNetherite);
        TESTS.put("melee_perks", PerkTests::meleePerks);
        TESTS.put("ranged_perks", PerkTests::rangedPerks);
        TESTS.put("engineer_perks", PerkTests::engineerPerks);
        TESTS.put("furnace_perks", PerkTests::furnacePerks);
        TESTS.put("home_perks", PerkTests::homePerks);
        TESTS.put("builder_perks", PerkTests::builderPerks);
        TESTS.put("farmer_perks", PerkTests::farmerPerks);
        TESTS.put("farmer_experience", PerkTests::farmerExperience);
        TESTS.put("farmer_cultivar", PerkTests::farmerCultivar);
        TESTS.put("explorer_experience", PerkTests::explorerExperience);
        TESTS.put("fitting_experience", PerkTests::fittingExperience);
        TESTS.put("mining_experience", PerkTests::miningExperience);
        TESTS.put("newer_mods_pay", PerkTests::newerModsPay);
        TESTS.put("blood_perks", PerkTests::bloodPerks);
        TESTS.put("thaumaturgy_perks", PerkTests::thaumaturgyPerks);
        TESTS.put("hooks_apply", PerkTests::hooksApply);
        TESTS.put("reach_toggle", PerkTests::reachToggle);
        TESTS.put("guns_gain", PerkTests::gunsGain);
        TESTS.put("shotgun_gains", PerkTests::shotgunGains);
        TESTS.put("batch_and_net", PerkTests::batchAndNet);
        TESTS.put("dash_protects", PerkTests::dashProtects);
        TESTS.put("thief_steals", PerkTests::thiefSteals);
        TESTS.put("activities_pay", PerkTests::activitiesPay);
        TESTS.forEach((name, fn) -> FUNCTIONS.register(name, () -> h -> safely(h, () -> fn.accept(h))));
        FUNCTIONS.register(modBus);
        modBus.addListener((RegisterGameTestsEvent e) -> {
            var env = e.registerEnvironment(KSkillsPerks.id("default"), new TestEnvironmentDefinition.AllOf(List.of()));
            TESTS.forEach((name, fn) -> e.registerTest(KSkillsPerks.id(name), new FunctionGameTestInstance(
                    ResourceKey.create(Registries.TEST_FUNCTION, KSkillsPerks.id(name)), new TestData<>(env, KSkillsPerks.id("gametest/playground"), 300, 0, true))));
        });
    }

    // ------------------------------------------------------------------ helpers
    /** NeoForge can't tick a server with a fake client on it: they all leave before the tick ends, also when a check fails. */
    private static void safely(GameTestHelper h, Runnable test) {
        try {
            test.run();
        } finally {
            var list = h.getLevel().getServer().getPlayerList();
            List.copyOf(list.getPlayers()).forEach(list::remove);
        }
    }

    private static ServerPlayer player(GameTestHelper h) {
        var level = h.getLevel();
        var cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "t" + (System.nanoTime() % 100000000)), false);
        ServerPlayer p = new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation());
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        net.neoforged.neoforge.network.registration.NetworkRegistry.configureMockConnection(connection);
        level.getServer().getPlayerList().placeNewPlayer(connection, p, cookie);
        p.setGameMode(GameType.SURVIVAL);
        p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
        p.getInventory().clearContent();
        Vec3 at = h.absoluteVec(new Vec3(2.5, 2, 2.5));
        p.teleportTo(at.x, at.y, at.z);
        zero(p, "apothic_attributes:crit_chance");
        zero(p, "apothic_attributes:dodge_chance");
        return p;
    }

    private static void zero(LivingEntity e, String attribute) {
        BuiltInRegistries.ATTRIBUTE.get(Identifier.parse(attribute)).map(e::getAttribute).ifPresent(a -> a.setBaseValue(0));
    }

    /** Takes away what would make a measured hit random. */
    private static void noChance(ServerPlayer p) {
        for (String id : List.of("apothic_attributes:crit_chance", "apothic_attributes:dodge_chance")) {
            zero(p, id);
            var a = BuiltInRegistries.ATTRIBUTE.get(Identifier.parse(id)).map(p::getAttribute).orElse(null);
            if (a != null) List.copyOf(a.getModifiers()).forEach(m -> a.removeModifier(m.id()));
        }
    }

    private static Category tree(String name) {
        return SkillsAPI.getCategory(Identifier.fromNamespaceAndPath("kskills", name)).orElseThrow();
    }

    /** Learns the skill that gives this perk, as the trees define it. */
    private static ServerPlayer learn(GameTestHelper h, ServerPlayer p, Perk perk) {
        for (String t : TREES) {
            for (var skill : tree(t).streamSkills().toList()) {
                boolean before = PerkManager.has(p, perk);
                skill.unlock(p);
                if (!before && PerkManager.has(p, perk)) {
                    noChance(p); // some of these skills also give crit chance
                    return p;
                }
                skill.lock(p);
            }
        }
        h.fail("no skill gives " + perk);
        return p;
    }

    private static Mob cow(GameTestHelper h, ServerPlayer near, double dx, double dy) {
        Mob mob = EntityType.COW.create(h.getLevel(), EntitySpawnReason.COMMAND);
        mob.setPos(near.getX() + dx, near.getY() + dy, near.getZ());
        mob.setNoAi(true);
        mob.setNoGravity(true);
        mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
        mob.setHealth(1000);
        h.getLevel().addFreshEntity(mob);
        return mob;
    }

    private static float hit(LivingEntity target, DamageSource source, float amount) {
        target.invulnerableTime = 0;
        float before = target.getHealth();
        target.hurtServer((net.minecraft.server.level.ServerLevel) target.level(), source, amount);
        return before - target.getHealth();
    }

    private static float melee(ServerPlayer p, LivingEntity target) {
        return hit(target, p.damageSources().playerAttack(p), 10);
    }

    private static float shoot(ServerPlayer p, LivingEntity target) {
        Arrow arrow = new Arrow(p.level(), p, new ItemStack(Items.ARROW), new ItemStack(Items.BOW));
        arrow.pickup = net.minecraft.world.entity.projectile.arrow.AbstractArrow.Pickup.ALLOWED;
        return hit(target, p.damageSources().arrow(arrow, p), 10);
    }

    private static void near(GameTestHelper h, String what, double got, double want) {
        KSkillsPerks.LOGGER.info("[perktest] {}: {} (want {})", what, got, want);
        h.assertTrue(Math.abs(got - want) <= Math.max(0.02, Math.abs(want) * 0.03), what + ": got " + got + ", want " + want);
    }

    private static void yes(GameTestHelper h, String what, boolean ok) {
        KSkillsPerks.LOGGER.info("[perktest] {}: {}", what, ok);
        h.assertTrue(ok, what);
    }

    private static void done(GameTestHelper h) {
        h.succeed();
    }

    private static void ticks(ServerPlayer p, int n) {
        for (int i = 0; i < n; i++) {
            p.tickCount++; // the level does this for real players
            p.doTick();
        }
    }

    /** Puts a block down the way a player does, on top of the block at pos. */
    private static void place(ServerPlayer p, BlockPos on, Block block) {
        ItemStack stack = new ItemStack(block, 2);
        p.setItemInHand(InteractionHand.MAIN_HAND, stack);
        stack.useOn(new UseOnContext(p, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(on), Direction.UP, on, false)));
    }

    private static int xp(ServerPlayer p, String tree) {
        return tree(tree).getExperience().orElseThrow().getTotal(p);
    }

    // ------------------------------------------------------------------ tests
    private static void treesLoad(GameTestHelper h) {
        for (String t : TREES) near(h, t + " skills", tree(t).streamSkills().count(), 29);
        ServerPlayer p = player(h);
        for (String t : TREES) tree(t).streamSkills().toList().forEach(s -> s.unlock(p));
        List<Perk> missing = new ArrayList<>();
        for (Perk perk : Perk.values()) if (perk.ordinal() >= Perk.SHOCKWAVE.ordinal() && !List.of(Perk.TUNE_UP, Perk.TIGHT_TOLERANCES, Perk.SETTLED_IN, Perk.THIEF).contains(perk) && !PerkManager.has(p, perk)) missing.add(perk);
        for (Perk perk : List.of(Perk.DOUBLE_JUMP, Perk.WALL_CLING, Perk.MAGNET, Perk.HEARTH, Perk.DASH)) if (!PerkManager.has(p, perk)) missing.add(perk);
        yes(h, "every new perk is learned, missing " + missing, missing.isEmpty());
        for (String t : TREES) tree(t).resetSkills(p);
        yes(h, "reset takes them away", !PerkManager.has(p, Perk.SHOCKWAVE) && !PerkManager.has(p, Perk.LEYBORN));
        done(h);
    }

    /** All trees finished and no armor against a new player in full netherite. */
    private static void bareAsNetherite(GameTestHelper h) {
        ServerPlayer bare = player(h), knight = player(h);
        for (String t : TREES) tree(t).streamSkills().toList().forEach(s -> s.unlock(bare));
        noChance(bare);
        knight.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.NETHERITE_HELMET));
        knight.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
        knight.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.NETHERITE_LEGGINGS));
        knight.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.NETHERITE_BOOTS));
        ticks(knight, 2);
        ticks(bare, 2);
        for (var a : List.of(Attributes.ARMOR, Attributes.ARMOR_TOUGHNESS, Attributes.MAX_HEALTH, Attributes.KNOCKBACK_RESISTANCE)) {
            KSkillsPerks.LOGGER.info("[perktest] {}: bare {}, netherite {}", a.getRegisteredName(), bare.getAttributeValue(a), knight.getAttributeValue(a));
        }
        Mob zombie = EntityType.ZOMBIE.create(h.getLevel(), EntitySpawnReason.COMMAND);
        zero(zombie, "apothic_attributes:crit_chance");
        for (float dmg : new float[]{4, 8, 14, 25}) {
            bare.setHealth(bare.getMaxHealth());
            knight.setHealth(knight.getMaxHealth());
            float b = hit(bare, bare.damageSources().mobAttack(zombie), dmg) / bare.getMaxHealth(), k = hit(knight, knight.damageSources().mobAttack(zombie), dmg) / knight.getMaxHealth();
            KSkillsPerks.LOGGER.info("[perktest] a hit of {} takes {}% of the bare player, {}% of the netherite one", dmg, b * 100, k * 100);
            h.assertTrue(b > 0 && Math.abs(b - k) < k * 0.12, "hit of " + dmg + ": bare loses " + b + ", netherite " + k);
        }
        done(h);
    }

    private static void meleePerks(GameTestHelper h) {
        ServerPlayer p = learn(h, player(h), Perk.SHOCKWAVE);
        Mob cow = cow(h, p, 1.5, 0);
        float before = cow.getHealth();
        p.causeFallDamage(6, 1, p.damageSources().fall());
        near(h, "shockwave after 6 blocks", before - cow.getHealth(), 8);
        cow.discard();

        ServerPlayer c = learn(h, player(h), Perk.CHARGE);
        cow = cow(h, c, 1.5, 0);
        near(h, "charge standing", melee(c, cow), 10);
        for (int i = 0; i < 32; i++) { c.setSprinting(true); ticks(c, 1); }
        near(h, "charge running", melee(c, cow), 15);
        near(h, "charge is spent", melee(c, cow), 10);

        ServerPlayer r = learn(h, player(h), Perk.RIPOSTE);
        near(h, "riposte unhurt", melee(r, cow), 10);
        hit(r, r.damageSources().mobAttack(cow), 1);
        near(h, "riposte after a hit", melee(r, cow), 14);
        near(h, "riposte is spent", melee(r, cow), 10);

        ServerPlayer g = learn(h, player(h), Perk.GRUDGE);
        for (double want : new double[]{10, 10.5, 11, 11.5, 12, 12.5, 13, 13}) near(h, "grudge", melee(g, cow), want);

        ServerPlayer u = learn(h, player(h), Perk.UNBROKEN);
        float max = u.getMaxHealth();
        u.setHealth(max);
        near(h, "unbroken halves", hit(u, u.damageSources().magic(), max * 0.8f), max * 0.4);
        u.setHealth(max);
        near(h, "unbroken waits", hit(u, u.damageSources().magic(), max * 0.8f), max * 0.8);
        cow.discard();
        done(h);
    }

    private static void rangedPerks(GameTestHelper h) {
        ServerPlayer p = learn(h, player(h), Perk.PIN);
        Mob cow = cow(h, p, 2, 0);
        near(h, "arrow", shoot(p, cow), 10);
        yes(h, "pin slows", cow.hasEffect(MobEffects.SLOWNESS));
        ServerPlayer g = learn(h, player(h), Perk.HIGH_GROUND);
        near(h, "level ground", shoot(g, cow), 10);
        Mob low = cow(h, g, 2, -5);
        near(h, "high ground", shoot(g, low), 12.5);
        ServerPlayer s = learn(h, player(h), Perk.STILLNESS);
        s.setNoGravity(true);
        near(h, "stillness too soon", shoot(s, cow), 10);
        ticks(s, 45);
        near(h, "stillness", shoot(s, cow), 13.5);
        ServerPlayer r = learn(h, player(h), Perk.RECOVER);
        for (int i = 0; i < 200; i++) { cow.setHealth(1000); shoot(r, cow); }
        int back = r.getInventory().countItem(Items.ARROW);
        yes(h, "recover gives back about 70 of 200: " + back, back > 40 && back < 105);
        ServerPlayer t = learn(h, player(h), Perk.THREEFOLD);
        // the skill with this perk stands on one with more projectile damage
        double more = BuiltInRegistries.ATTRIBUTE.get(Identifier.parse("apothic_attributes:projectile_damage"))
                .filter(a -> t.getAttributes().hasAttribute(a)).map(t::getAttributeValue).orElse(1.0);
        for (double want : new double[]{10, 10, 17.5, 10, 10, 17.5}) near(h, "threefold", shoot(t, cow), want * more);
        cow.discard();
        low.discard();
        done(h);
    }

    private static void engineerPerks(GameTestHelper h) {
        ServerPlayer p = learn(h, player(h), Perk.CHUTE);
        BlockPos dirt = h.absolutePos(new BlockPos(4, 2, 4));
        h.getLevel().setBlockAndUpdate(dirt, Blocks.DIRT.defaultBlockState());
        p.gameMode.destroyBlock(dirt);
        near(h, "chute", p.getInventory().countItem(Items.DIRT), 1);

        ServerPlayer idle = learn(h, player(h), Perk.MACHINE_HUM);
        ServerPlayer hot = learn(h, player(h), Perk.HEATPROOF);
        near(h, "heatproof", hit(hot, hot.damageSources().lava(), 4), 2);
        ServerPlayer safe = learn(h, player(h), Perk.SAFETY_RATED);
        var crush = new DamageSource(h.getLevel().registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.parse("create:crush"))));
        near(h, "crushing wheels", hit(safe, crush, 6), 0);
        near(h, "crushing wheels without the perk", hit(hot, crush, 6), 6);
        near(h, "blast", hit(safe, safe.damageSources().explosion(null, null), 8), 4);
        ServerPlayer deep = learn(h, player(h), Perk.DEEP_SHIFT);
        double y = deep.getY();
        deep.setPos(deep.getX(), 10, deep.getZ());
        float slow = deep.getDestroySpeed(Blocks.STONE.defaultBlockState());
        deep.setPos(deep.getX(), -10, deep.getZ());
        near(h, "deep shift", deep.getDestroySpeed(Blocks.STONE.defaultBlockState()) / slow, 1.25);
        deep.setPos(deep.getX(), y, deep.getZ());

        ticks(idle, 45);
        yes(h, "no hum without a machine", !idle.hasEffect(MobEffects.HASTE));
        h.setBlock(new BlockPos(1, 2, 1), BuiltInRegistries.BLOCK.getValue(Identifier.parse("create:creative_motor")));
        h.runAfterDelay(10, () -> safely(h, () -> {
            ServerPlayer hum = learn(h, player(h), Perk.MACHINE_HUM);
            ServerPlayer tune = player(h);
            PerkManager.set(tune, Perk.TUNE_UP, "test", 1, false); // in no tree: this pack's tools don't wear
            ItemStack pick = new ItemStack(Items.IRON_PICKAXE);
            pick.setDamageValue(50);
            tune.setItemInHand(InteractionHand.MAIN_HAND, pick);
            ticks(hum, 45);
            ServerPlayer plain = player(h);
            plain.setItemInHand(InteractionHand.MAIN_HAND, pick.copy());
            ticks(plain, 205);
            int others = 50 - plain.getMainHandItem().getDamageValue(); // what other mods in the pack repair
            KSkillsPerks.LOGGER.info("[perktest] repaired without the perk: {}", others);
            ticks(tune, 205);
            yes(h, "machine hum gives no haste", !hum.hasEffect(MobEffects.HASTE));
            yes(h, "tune up repairs: " + tune.getMainHandItem().getDamageValue() + " " + tune.getMainHandItem() + ", alive " + tune.isAlive() + ", tick " + tune.tickCount, others > 0 || tune.getMainHandItem().getDamageValue() == 48);
            done(h);
        }));
    }

    private static AbstractFurnaceBlockEntity furnace(GameTestHelper h, BlockPos at, Item fuel, int count) {
        h.getLevel().setBlockAndUpdate(at, Blocks.AIR.defaultBlockState()); // a furnace that stood here would keep its items
        h.getLevel().setBlockAndUpdate(at, Blocks.FURNACE.defaultBlockState());
        var furnace = (AbstractFurnaceBlockEntity) h.getLevel().getBlockEntity(at);
        furnace.setItem(0, new ItemStack(Items.RAW_IRON, 16));
        furnace.setItem(1, new ItemStack(fuel, count));
        return furnace;
    }

    /** Ticks the perks and the furnaces together. Gives back how long each furnace burned. */
    private static int[] burn(GameTestHelper h, int ticks, AbstractFurnaceBlockEntity... furnaces) {
        int[] lit = new int[furnaces.length];
        for (int t = 0; t < ticks; t++) {
            IndustryTicker.tick(h.getLevel().getServer(), t);
            for (int i = 0; i < furnaces.length; i++) {
                BlockPos at = furnaces[i].getBlockPos();
                AbstractFurnaceBlockEntity.serverTick(h.getLevel(), at, h.getLevel().getBlockState(at), furnaces[i]);
                if (h.getLevel().getBlockState(at).getValue(AbstractFurnaceBlock.LIT)) lit[i]++;
            }
        }
        return lit;
    }

    private static void furnacePerks(GameTestHelper h) {
        BlockPos close = h.absolutePos(new BlockPos(4, 2, 4)), far = close.above(20);
        ServerPlayer stoker = learn(h, player(h), Perk.STOKER);
        yes(h, "stoker comes with heatproof", PerkManager.has(stoker, Perk.HEATPROOF));
        int[] lit = burn(h, 600, furnace(h, close, Items.OAK_PLANKS, 1), furnace(h, far, Items.OAK_PLANKS, 1));
        near(h, "a plank near a stoker", lit[0], 450);
        near(h, "a plank out of reach", lit[1], 300);

        ServerPlayer fast = learn(h, player(h), Perk.OVERCLOCK);
        near(h, "overclock level", PerkManager.level(fast, Perk.OVERCLOCK), 1);
        BlockPos chest = h.absolutePos(new BlockPos(1, 2, 1));
        h.getLevel().setBlockAndUpdate(chest, Blocks.CHEST.defaultBlockState());
        h.getLevel().setBlockAndUpdate(chest.above(), Blocks.HOPPER.defaultBlockState());
        ((Container) h.getLevel().getBlockEntity(chest.above())).setItem(0, new ItemStack(Items.DIRT, 64));
        var quick = furnace(h, close, Items.COAL, 1);
        var plain = furnace(h, far, Items.COAL, 1);
        burn(h, 401, quick, plain);
        near(h, "ingots near overclock", quick.getItem(2).getCount(), 4);
        near(h, "ingots out of reach", plain.getItem(2).getCount(), 2);
        yes(h, "other machines get extra ticks too", !((Container) h.getLevel().getBlockEntity(chest)).isEmpty());
        net.neoforged.neoforge.common.ModConfigSpec.ConfigValue<List<String>> blacklist = com.kragnoth.kskillsperks.config.PerksConfig.SPEC.getValues().get("industry.overclock_blacklist_blocks");
        List<String> before = blacklist.get();
        ((Container) h.getLevel().getBlockEntity(chest)).clearContent();
        try {
            blacklist.set(List.of("minecraft:hopper"));
            burn(h, 100);
            yes(h, "a hopper on the blacklist gets none", ((Container) h.getLevel().getBlockEntity(chest)).isEmpty());
            blacklist.set(List.of());
            burn(h, 100);
            yes(h, "off the list it does again", !((Container) h.getLevel().getBlockEntity(chest)).isEmpty());
        } finally {
            blacklist.set(before);
        }
        done(h);
    }

    private static void put(GameTestHelper h, BlockPos at, String block, java.util.function.UnaryOperator<net.minecraft.world.level.block.state.BlockState> state) {
        h.getLevel().setBlockAndUpdate(at, state.apply(BuiltInRegistries.BLOCK.getValue(Identifier.parse("create:" + block)).defaultBlockState()));
    }

    private static void motor(GameTestHelper h, BlockPos at, net.minecraft.core.Direction facing, int speed) {
        put(h, at, "creative_motor", s -> s.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING, facing));
        com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour.get(h.getLevel(), at,
                com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour.TYPE).setValue(speed);
    }

    /** Create machines near the player and out of reach, driven by hand so that both see the same ticks. */
    private static void homePerks(GameTestHelper h) {
        BlockPos[] base = {h.absolutePos(new BlockPos(1, 2, 1)), h.absolutePos(new BlockPos(1, 32, 1))};
        for (BlockPos b : base) {
            motor(h, b, net.minecraft.core.Direction.UP, 16);
            put(h, b.above(), "millstone", s -> s);
            motor(h, b.offset(3, 0, 0), net.minecraft.core.Direction.UP, 128);
            put(h, b.offset(3, 1, 0), "cogwheel", s -> s);
            put(h, b.offset(4, 1, 0), "mechanical_mixer", s -> s);
            put(h, b.offset(4, -1, 0), "basin", s -> s);
            motor(h, b.offset(1, 0, 3), net.minecraft.core.Direction.EAST, 64);
            put(h, b.offset(2, 0, 3), "mechanical_saw", s -> s.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING, net.minecraft.core.Direction.UP));
        }
        h.runAfterDelay(20, () -> safely(h, () -> machines(h, base)));
    }

    private static void machines(GameTestHelper h, BlockPos[] base) {
        var world = h.getLevel();
        var values = com.kragnoth.kskillsperks.config.PerksConfig.SPEC.getValues();
        net.neoforged.neoforge.common.ModConfigSpec.ConfigValue<Double> yield = values.get("engineer.good_yield_chance"), helping = values.get("farmer.second_helping_chance");
        ServerPlayer p = learn(h, player(h), Perk.GOOD_YIELD);
        double was = yield.get(), wasHelping = helping.get();
        int[] gravel = new int[2], crushed = new int[2], kinds = new int[2], left = new int[2], cut = new int[2], mix = new int[2], wheels = new int[2], meals = new int[2];
        try {
            yield.set(1.0);
            helping.set(1.0);
            for (int i = 0; i < 2; i++) {
                var mill = (com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity) world.getBlockEntity(base[i].above());
                yes(h, "the millstone turns", mill.getSpeed() != 0);
                mill.inputInv.setStack(0, new ItemStack(Items.COBBLESTONE, 4));
                for (int t = 0; t < 3000; t++) mill.tick();
                for (int s = 0; s < mill.outputInv.size(); s++) {
                    ItemStack out = mill.outputInv.getStack(s);
                    if (!out.isEmpty()) kinds[i]++;
                    gravel[i] += out.getCount();
                    mill.outputInv.setStack(s, ItemStack.EMPTY);
                }
            }
            near(h, "milled with good yield", gravel[0], 8);
            near(h, "milled out of reach", gravel[1], 4);
            near(h, "no other kind of item", kinds[0], kinds[1]);

            var server = world.getServer();
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "kskills_perks grant " + p.getScoreboardName() + " tight_tolerances");
            yes(h, "the command grants a perk", PerkManager.has(p, Perk.TIGHT_TOLERANCES));
            PerkManager.forget(p.getUUID());
            yes(h, "forgotten at logout", !PerkManager.has(p, Perk.TIGHT_TOLERANCES));
            com.kragnoth.kskillsperks.perk.LifecycleEvents.onLogin(new net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent(p));
            yes(h, "back at login", PerkManager.has(p, Perk.TIGHT_TOLERANCES));
            for (int i = 0; i < 2; i++) {
                var mill = (com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity) world.getBlockEntity(base[i].above());
                mill.inputInv.setStack(0, new ItemStack(Items.COBBLESTONE, 4));
                mill.timer = 1000;
                for (int t = 0; t < 100; t++) mill.tick();
                left[i] = 1000 - mill.timer;
                var saw = (com.simibubi.create.content.kinetics.saw.SawBlockEntity) world.getBlockEntity(base[i].offset(2, 0, 3));
                yes(h, "the saw turns", saw.getSpeed() != 0);
                saw.inventory.setStack(0, new ItemStack(Items.OAK_LOG));
                saw.inventory.appliedRecipe = false;
                saw.inventory.remainingTime = saw.inventory.recipeDuration = 1000;
                for (int t = 0; t < 100; t++) saw.tick();
                cut[i] = Math.round(1000 - saw.inventory.remainingTime);
                saw.inventory.clear();
                var mixer = (com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity) world.getBlockEntity(base[i].offset(4, 1, 0));
                yes(h, "the mixer turns", mixer.getSpeed() != 0);
                mixer.running = true;
                mixer.runningTicks = 20;
                mixer.processingTicks = -1;
                mixer.tick();
                mix[i] = mixer.processingTicks;
                mixer.running = false;
                mixer.runningTicks = 0;
                BlockPos at = base[i].offset(1, 4, 1);
                world.setBlock(at, BuiltInRegistries.BLOCK.getValue(Identifier.parse("create:crushing_wheel_controller")).defaultBlockState(), 2);
                var crusher = (com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity) world.getBlockEntity(at);
                crusher.crushingspeed = 1;
                crusher.inventory.setStack(0, new ItemStack(Items.RAW_IRON, 2));
                crusher.inventory.appliedRecipe = false;
                crusher.inventory.remainingTime = 1000;
                for (int t = 0; t < 100; t++) crusher.tick();
                wheels[i] = Math.round(1000 - crusher.inventory.remainingTime);
                crusher.inventory.remainingTime = 21;
                PerkManager.set(p, Perk.GOOD_YIELD, "test", 1, false);
                for (int t = 0; t < 5 && !crusher.inventory.appliedRecipe; t++) crusher.tick();
                for (int s = 0; s < crusher.inventory.size(); s++) if (BuiltInRegistries.ITEM.getKey(crusher.inventory.getStack(s).getItem()).getPath().equals("crushed_raw_iron")) crushed[i] += crusher.inventory.getStack(s).getCount();
                crusher.inventory.clear();
                world.setBlock(at, Blocks.AIR.defaultBlockState(), 2);
            }
            near(h, "milling with tight tolerances", left[0], 150);
            near(h, "milling out of reach", left[1], 100);
            near(h, "sawing", cut[0] / (double) cut[1], 1.5);
            near(h, "mixing out of reach", mix[1], 31);
            near(h, "mixing", mix[0], 21);
            near(h, "crushing", wheels[0] / (double) wheels[1], 1.5);
            near(h, "crushed with good yield", crushed[0], 4);
            near(h, "crushed out of reach", crushed[1], 2);

            learn(h, p, Perk.SECOND_HELPING);
            BlockPos close = h.absolutePos(new BlockPos(4, 2, 5));
            var stove = furnace(h, close, Items.COAL, 1);
            stove.setItem(0, new ItemStack(Items.BEEF, 16));
            var smelter = furnace(h, close.west(), Items.COAL, 1);
            for (int t = 0; t < 401; t++) for (var f : List.of(stove, smelter)) AbstractFurnaceBlockEntity.serverTick(world, f.getBlockPos(), world.getBlockState(f.getBlockPos()), f);
            near(h, "steaks with second helping", stove.getItem(2).getCount(), 4);
            near(h, "ingots aren't food", smelter.getItem(2).getCount(), 2);
            stove.setItem(2, new ItemStack(Items.COOKED_BEEF, 63));
            for (int t = 0; t < 400; t++) AbstractFurnaceBlockEntity.serverTick(world, close, world.getBlockState(close), stove);
            near(h, "never more than a stack", stove.getItem(2).getCount(), 64);
        } finally {
            yield.set(was);
            helping.set(wasHelping);
        }

        com.kragnoth.kskillsperks.perk.GrantedPerks.set(p, Perk.SETTLED_IN, 1);
        near(h, "newly settled", com.kragnoth.kskillsperks.perk.HomePerks.extraReach(p), 0);
        for (int t = 0; t < 300; t++) {
            p.tickCount = 40 * t;
            com.kragnoth.kskillsperks.perk.HomePerks.onTick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));
        }
        near(h, "settled in after ten minutes", com.kragnoth.kskillsperks.perk.HomePerks.extraReach(p), 8);

        near(h, "no trouble", com.kragnoth.kskillsperks.compat.CreateCompat.troubleNear(p, 16, 0.9).size(), 0);
        var mill = (com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity) world.getBlockEntity(base[0].above());
        mill.outputInv.setStack(0, new ItemStack(Items.GRAVEL, 64));
        near(h, "a full millstone", com.kragnoth.kskillsperks.compat.CreateCompat.troubleNear(p, 16, 0.9).size(), 1);
        mill.outputInv.setStack(0, ItemStack.EMPTY);
        var motor = (com.simibubi.create.content.kinetics.base.KineticBlockEntity) world.getBlockEntity(base[0]);
        float capacity = motor.getOrCreateNetwork().sources.get(motor), stress = motor.getOrCreateNetwork().calculateStress();
        motor.getOrCreateNetwork().sources.put(motor, stress / 16 * 1.05f);
        var nearly = com.kragnoth.kskillsperks.compat.CreateCompat.troubleNear(p, 16, 0.9);
        motor.getOrCreateNetwork().sources.put(motor, stress / 16 * 0.5f);
        var over = com.kragnoth.kskillsperks.compat.CreateCompat.troubleNear(p, 16, 0.9);
        motor.getOrCreateNetwork().sources.put(motor, capacity);
        KSkillsPerks.LOGGER.info("[perktest] {} | {}", nearly, over);
        near(h, "nearly overstressed", nearly.size(), 1);
        near(h, "overstressed", over.size(), 1);
        yes(h, "told apart", !nearly.getFirst().key().equals(over.getFirst().key()));
        done(h);
    }

    private static void builderPerks(GameTestHelper h) {
        ServerPlayer p = learn(h, player(h), Perk.RHYTHM);
        BlockPos floor = h.absolutePos(new BlockPos(4, 1, 1));
        int before = xp(p, "builder");
        for (int i = 0; i < 10; i++) {
            BlockPos on = floor.offset(i % 2, 0, i / 2);
            h.getLevel().setBlockAndUpdate(on, Blocks.STONE.defaultBlockState());
            h.getLevel().setBlockAndUpdate(on.above(), Blocks.AIR.defaultBlockState());
            place(p, on, Blocks.OAK_PLANKS);
        }
        yes(h, "rhythm", p.hasEffect(MobEffects.HASTE) && p.hasEffect(MobEffects.SPEED));
        near(h, "10 planks pay the builder tree", xp(p, "builder") - before, 5);
        h.getLevel().setBlockAndUpdate(floor.above(), Blocks.AIR.defaultBlockState());
        place(p, floor, Blocks.OAK_PLANKS);
        near(h, "the same spot again pays nothing", xp(p, "builder") - before, 5);

        ServerPlayer s = learn(h, player(h), Perk.SPARE_PARTS);
        int back = 0;
        for (int i = 0; i < 400; i++) {
            h.getLevel().setBlockAndUpdate(floor.above(), Blocks.AIR.defaultBlockState());
            s.getInventory().clearContent();
            place(s, floor, Blocks.OAK_PLANKS);
            ticks(s, 1);
            back += s.getInventory().countItem(Items.OAK_PLANKS) - 1;
        }
        yes(h, "spare parts gives back about 40 of 400: " + back, back > 15 && back < 75);

        ServerPlayer f = learn(h, player(h), Perk.SURE_HANDS);
        double safe = f.getAttributeValue(Attributes.SAFE_FALL_DISTANCE), mult = f.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER);
        f.getInventory().clearContent();
        float hp = f.getHealth();
        f.causeFallDamage(safe + 8, 1, f.damageSources().fall());
        float bare = hp - f.getHealth();
        f.setHealth(f.getMaxHealth());
        f.invulnerableTime = 0;
        hp = f.getHealth();
        f.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STONE));
        f.causeFallDamage(safe + 8, 1, f.damageSources().fall());
        yes(h, "sure hands: " + bare + " -> " + (hp - f.getHealth()) + " (multiplier " + mult + ")", hp - f.getHealth() <= bare * 0.4 && bare > 0);

        ServerPlayer l = learn(h, player(h), Perk.SITE_LAMP);
        l.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.LANTERN));
        ticks(l, 21);
        yes(h, "site lamp", l.hasEffect(MobEffects.NIGHT_VISION));
        ServerPlayer r = learn(h, player(h), Perk.RIGGING);
        r.setPos(r.getX(), r.getY() + 20, r.getZ());
        r.setOnGround(false);
        r.setShiftKeyDown(true);
        r.fallDistance = 5;
        ticks(r, 1);
        yes(h, "rigging", r.hasEffect(MobEffects.SLOW_FALLING));
        done(h);
    }

    /** A field of 25 wet farmland blocks around the middle, bare. Returns the crop positions. */
    private static List<BlockPos> field(GameTestHelper h) {
        List<BlockPos> spots = new ArrayList<>();
        for (int x = 0; x < 5; x++) for (int z = 0; z < 5; z++) {
            BlockPos at = h.absolutePos(new BlockPos(x, 2, z));
            h.getLevel().setBlockAndUpdate(at.below(), Blocks.FARMLAND.defaultBlockState().setValue(net.minecraft.world.level.block.FarmlandBlock.MOISTURE, 7));
            h.getLevel().setBlockAndUpdate(at, Blocks.AIR.defaultBlockState());
            spots.add(at);
        }
        return spots;
    }

    private static net.minecraft.world.level.block.state.BlockState wheat(int age) {
        return ((net.minecraft.world.level.block.CropBlock) Blocks.WHEAT).getStateForAge(age);
    }

    private static int lying(GameTestHelper h, net.minecraft.world.item.Item item) {
        var box = new net.minecraft.world.phys.AABB(h.absolutePos(new BlockPos(2, 2, 2))).inflate(5);
        var found = h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, box);
        int n = found.stream().filter(e -> e.getItem().is(item)).mapToInt(e -> e.getItem().getCount()).sum();
        found.forEach(net.minecraft.world.entity.Entity::discard);
        return n;
    }

    private static void nextTick() {
        com.kragnoth.kskillsperks.perk.FarmPerks.onServerTick(null);
        com.kragnoth.kskillsperks.perk.GatherEvents.onServerTick(null);
    }

    private static void farmerPerks(GameTestHelper h) {
        var level = h.getLevel();
        var spots = field(h);
        // growth: what one pass a pass gives, over many passes of the real ticker
        int[] grown = new int[3];
        for (int run = 0; run < 3; run++) {
            ServerPlayer p = player(h);
            if (run > 0) PerkManager.set(p, Perk.CROP_GROWTH, "test", run == 1 ? 1 : 3, false);
            for (int pass = 0; pass < 120; pass++) {
                spots.forEach(at -> { if (!level.getBlockState(at).is(Blocks.WHEAT) || !level.getBlockState(at).equals(wheat(0))) level.setBlock(at, wheat(0), 2); });
                com.kragnoth.kskillsperks.perk.IndustryTicker.growAround(p);
                for (BlockPos at : spots) if (!level.getBlockState(at).equals(wheat(0))) grown[run]++;
            }
            level.getServer().getPlayerList().remove(p);
        }
        yes(h, "crop growth none/I/III: " + Arrays.toString(grown), grown[0] == 0 && grown[1] > 0 && grown[2] > grown[1] * 2);

        // sowing, by hand
        ServerPlayer p = learn(h, player(h), Perk.GOOD_START);
        BlockPos sown = spots.get(0);
        spots.forEach(at -> level.setBlockAndUpdate(at, Blocks.AIR.defaultBlockState()));
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WHEAT_SEEDS, 5));
        p.getMainHandItem().useOn(new UseOnContext(p, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(sown.below()), Direction.UP, sown.below(), false)));
        nextTick();
        yes(h, "good start: " + level.getBlockState(sown), level.getBlockState(sown).equals(wheat(2)));

        // bone meal
        p = learn(h, player(h), Perk.THRIFT);
        int used = 0;
        for (int i = 0; i < 200; i++) {
            level.setBlock(sown, wheat(0), 2);
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BONE_MEAL, 2));
            p.getMainHandItem().useOn(new UseOnContext(p, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(sown), Direction.UP, sown, false)));
            nextTick();
            used += 2 - p.getInventory().countItem(Items.BONE_MEAL);
            p.getInventory().clearContent();
        }
        yes(h, "thrift: " + used + " of 200 bone meal used, about 130 wanted", used > 100 && used < 160);

        // the field
        p = learn(h, player(h), Perk.SOFT_STEP);
        BlockPos soil = sown.below();
        level.setBlock(soil, Blocks.FARMLAND.defaultBlockState(), 2);
        com.kragnoth.kskillsperks.perk.IndustryTicker.growAround(p);
        yes(h, "soft step waters", level.getBlockState(soil).getValue(net.minecraft.world.level.block.FarmlandBlock.MOISTURE) == 7);
        Mob heavy = cow(h, p, 0, 0);
        yes(h, "soft step stops trampling", !net.neoforged.neoforge.common.CommonHooks.onFarmlandTrample(level, soil, Blocks.DIRT.defaultBlockState(), 10, heavy));
        PerkManager.set(p, Perk.SOFT_STEP, "x", 0, false);
        tree("farmer").resetSkills(p);
        yes(h, "and is trampled without it", net.neoforged.neoforge.common.CommonHooks.onFarmlandTrample(level, soil, Blocks.DIRT.defaultBlockState(), 10, heavy));
        heavy.discard();

        // twins, through the animals' own breeding
        p = learn(h, player(h), Perk.TWINS);
        int before = xp(p, "farmer"), born = 0;
        for (int i = 0; i < 100; i++) {
            var a = (net.minecraft.world.entity.animal.Animal) cow(h, p, 0, 0);
            var b = (net.minecraft.world.entity.animal.Animal) cow(h, p, 0, 0);
            a.setInLove(p);
            b.setInLove(p);
            a.spawnChildFromBreeding(level, b);
            var herd = level.getEntitiesOfClass(net.minecraft.world.entity.animal.Animal.class, p.getBoundingBox().inflate(4));
            born += (int) herd.stream().filter(LivingEntity::isBaby).count();
            herd.forEach(net.minecraft.world.entity.Entity::discard);
        }
        yes(h, "twins: " + born + " born from 100 pairs, about 125 wanted", born > 108 && born < 145);
        near(h, "breeding stops paying at 60 a minute, and the first pair is an advancement", xp(p, "farmer") - before, 60 + 30);
        lying(h, Items.WHEAT);
        done(h);
    }

    private static void farmerExperience(GameTestHelper h) {
        var level = h.getLevel();
        var spots = field(h);
        ServerPlayer p = player(h);
        BlockPos at = spots.get(12);
        int was = xp(p, "farmer");
        for (int i = 0; i < 10; i++) {
            level.setBlock(at, wheat(6), 2);
            p.gameMode.destroyBlock(at);
        }
        near(h, "unripe wheat pays nothing", xp(p, "farmer") - was, 0);
        for (int i = 0; i < 10; i++) {
            level.setBlock(at, wheat(7), 2);
            p.gameMode.destroyBlock(at);
        }
        int broken = xp(p, "farmer") - was;
        yes(h, "10 ripe wheat broken pay " + broken + ", 13 to 15 wanted", broken >= 13 && broken <= 15);

        // harvested in place, through the pack's right click mod
        was = xp(p, "farmer");
        p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        for (int i = 0; i < 10; i++) {
            level.setBlock(at, wheat(7), 2);
            p.gameMode.useItemOn(p, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false));
        }
        yes(h, "right click replants: " + level.getBlockState(at), level.getBlockState(at).equals(wheat(0)));
        int clicked = xp(p, "farmer") - was;
        yes(h, "10 ripe wheat right-clicked pay " + clicked + ", 11 to 14 wanted", clicked >= 11 && clicked <= 14);

        // a mixed field pays more than one crop: 200 of one kind against 40 each of five
        ServerPlayer one = player(h), five = player(h);
        double[] sum = {com.kragnoth.kskillsperks.perk.FarmPerks.worth(one, 200, 1), com.kragnoth.kskillsperks.perk.FarmPerks.worth(five, 200, 5)};
        yes(h, "200 harvests of one crop are worth " + sum[0] + ", of five crops " + sum[1], sum[1] > sum[0] * 1.5);
        lying(h, Items.WHEAT);

        // melon: on its stem, and put down by hand
        ServerPlayer q = player(h);
        was = xp(q, "farmer");
        for (int i = 0; i < 5; i++) {
            level.setBlock(at, Blocks.MELON.defaultBlockState(), 2);
            q.gameMode.destroyBlock(at);
        }
        near(h, "loose melons pay nothing", xp(q, "farmer") - was, 0);
        for (int i = 0; i < 5; i++) {
            level.setBlock(at, Blocks.MELON.defaultBlockState(), 2);
            level.setBlock(at.north(), Blocks.ATTACHED_MELON_STEM.defaultBlockState().setValue(net.minecraft.world.level.block.AttachedStemBlock.FACING, Direction.SOUTH), 2);
            q.gameMode.destroyBlock(at);
        }
        near(h, "melons on the stem pay (5 x 1.5, falling a little)", xp(q, "farmer") - was, 7);

        // bumper crop, both ways of harvesting
        ServerPlayer lucky = learn(h, player(h), Perk.BUMPER_CROP);
        nextTick();
        lying(h, Items.WHEAT);
        for (int way = 0; way < 2; way++) {
            int got = 0;
            for (int i = 0; i < 400; i++) {
                level.setBlock(at, wheat(7), 2);
                if (way == 0) lucky.gameMode.destroyBlock(at);
                else lucky.gameMode.useItemOn(lucky, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false));
                got += lying(h, Items.WHEAT);
            }
            yes(h, "bumper crop, " + (way == 0 ? "broken" : "right-clicked") + ": " + got + " wheat from 400, about 480 wanted", got > 440 && got < 525);
        }
        done(h);
    }

    /** Cog & Cultivar's crops: sowing, harvesting by hand and breaking. Skipped in packs without it. */
    private static void farmerCultivar(GameTestHelper h) {
        if (!net.neoforged.fml.ModList.get().isLoaded("cultivar")) {
            done(h);
            return;
        }
        CultivarFarm.run(h, field(h), learn(h, player(h), Perk.GOOD_START));
        done(h);
    }

    private static final class CultivarFarm {
        static void run(GameTestHelper h, List<BlockPos> spots, ServerPlayer p) {
            var level = h.getLevel();
            BlockPos at = spots.get(12);
            var plants = level.registryAccess().lookupOrThrow(com.kragnoth.cultivar.api.CultivarRegistries.PLANT);
            var wheat = plants.getOrThrow(ResourceKey.create(com.kragnoth.cultivar.api.CultivarRegistries.PLANT, Identifier.parse("minecraft:wheat")));
            var seed = com.kragnoth.cultivar.content.crop.CultivarSeedItem.of(com.kragnoth.cultivar.api.genetics.Genome.base(wheat));
            com.kragnoth.cultivar.content.field.FieldPlanting.tryPlant(level, at.below(), seed, p);
            var crop = (com.kragnoth.cultivar.content.field.FieldCropBlockEntity) level.getBlockEntity(at);
            yes(h, "cultivar wheat starts at stage " + crop.stage() + " of " + wheat.value().matureStage(), crop.stage() > 0 && !crop.isMature());
            int was = xp(p, "farmer");
            for (int i = 0; i < 10; i++) {
                crop.plant().setStage(wheat.value().matureStage());
                p.gameMode.useItemOn(p, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false));
            }
            int paid = xp(p, "farmer") - was;
            yes(h, "10 cultivar harvests pay " + paid + ", 13 to 15 wanted", (paid >= 13 && paid <= 15) && !crop.isMature());
            was = xp(p, "farmer");
            for (int i = 0; i < 3; i++) {
                level.setBlockAndUpdate(at, Blocks.AIR.defaultBlockState());
                com.kragnoth.cultivar.content.field.FieldPlanting.tryPlant(level, at.below(),
                        com.kragnoth.cultivar.content.crop.CultivarSeedItem.of(com.kragnoth.cultivar.api.genetics.Genome.base(wheat)), p);
                ((com.kragnoth.cultivar.content.field.FieldCropBlockEntity) level.getBlockEntity(at)).plant().setStage(wheat.value().matureStage());
                p.gameMode.destroyBlock(at);
            }
            yes(h, "3 broken cultivar crops pay " + (xp(p, "farmer") - was), xp(p, "farmer") > was);
            was = xp(p, "farmer");
            var unknown = plants.listElements().map(net.minecraft.core.Holder.Reference::key).filter(k -> !com.kragnoth.cultivar.content.ledger.Knowledge.knows(p, k)).findFirst().orElseThrow();
            com.kragnoth.cultivar.content.ledger.Knowledge.learn(p, List.of(unknown));
            int first = xp(p, "farmer") - was;
            com.kragnoth.cultivar.content.ledger.Knowledge.learn(p, List.of(unknown));
            yes(h, "discovery pays once: " + first, first >= 15 && xp(p, "farmer") - was == first);
        }
    }

    private static void bloodPerks(GameTestHelper h) {
        ServerPlayer p = learn(h, player(h), Perk.OPEN_VEIN);
        int ev = AnimaHelper.getAnima(p).getCurrentEV();
        hit(p, p.damageSources().magic(), 4);
        near(h, "open vein", AnimaHelper.getAnima(p).getCurrentEV() - ev, 100);
        ServerPlayer g = learn(h, player(h), Perk.GLEANER);
        g.getInventory().add(new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse("neovitae:spiritus_gem_petty"))));
        Mob cow = cow(h, g, 2, 0);
        cow.setHealth(1);
        melee(g, cow);
        near(h, "gleaner", PlayerSpiritusHandler.getTotalSpiritus(SpiritusType.RAW, g), 2);
        cow = cow(h, g, 2, 0);
        ServerPlayer d = learn(h, player(h), Perk.DEBT);
        near(h, "debt healthy", melee(d, cow), 10);
        d.setHealth(d.getMaxHealth() * 0.3f);
        near(h, "debt", melee(d, cow), 12.5);
        ServerPlayer t = learn(h, player(h), Perk.TOLL);
        t.setHealth(t.getMaxHealth());
        near(h, "toll", melee(t, cow), 11.5);
        near(h, "toll costs", t.getMaxHealth() - t.getHealth(), 1);
        near(h, "toll only at full health", melee(t, cow), 10);
        ServerPlayer s = learn(h, player(h), Perk.SECOND_HEART);
        s.setHealth(s.getMaxHealth());
        hit(s, s.damageSources().magic(), s.getMaxHealth() * 0.8f);
        yes(h, "second heart", s.hasEffect(MobEffects.REGENERATION));
        cow.discard();
        done(h);
    }

    private static void thaumaturgyPerks(GameTestHelper h) {
        var level = h.getLevel();
        ServerPlayer p = learn(h, player(h), Perk.GROUNDING);
        near(h, "grounding", hit(p, p.damageSources().magic(), 4), 2);
        ServerPlayer c = learn(h, player(h), Perk.CLEAR_HEAD);
        c.addEffect(new net.minecraft.world.effect.MobEffectInstance(BuiltInRegistries.MOB_EFFECT.get(Identifier.parse("thaumaturge:unnatural_hunger")).orElseThrow(), 2000));
        c.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.POISON, 2000));
        ticks(c, 21);
        yes(h, "clear head leaves only the poison", c.getActiveEffects().size() == 1 && c.hasEffect(MobEffects.POISON));

        ServerPlayer s = learn(h, player(h), Perk.SCRUBBER);
        BlockPos at = s.blockPosition();
        if (AuraHelper.of(level, at) instanceof com.leclowndu93150.thaumaturge.content.aura.AuraData aura && aura.getBase() == 0) {
            aura.setBase((short) 100); // some spots in the test world have no aura of their own
        }
        AuraHelper.addFlux(level, at, 20);
        float flux = AuraHelper.getFlux(level, at);
        ticks(s, 105);
        yes(h, "scrubber: " + flux + " -> " + AuraHelper.getFlux(level, at), flux > 0 && Math.abs(AuraHelper.getFlux(level, at) - flux + 0.5) < 0.01);
        ServerPlayer w = learn(h, player(h), Perk.WELLSPRING);
        AuraHelper.drainVis(level, at, 1000, false);
        Mob cow = cow(h, w, 0, 0); // same chunk as the vis that is measured
        cow.setHealth(1);
        float vis = AuraHelper.getVis(level, at);
        ServerPlayer l = learn(h, player(h), Perk.LEYBORN);
        ticks(l, 65);
        yes(h, "leyborn needs a strong aura", !l.hasEffect(MobEffects.REGENERATION));
        melee(w, cow);
        KSkillsPerks.LOGGER.info("[perktest] cow alive {}, at {}, player at {}, room {}, base {}, vis {}", cow.isAlive(), cow.blockPosition(), at,
                AuraHelper.canAcceptVis(level, at, 2), AuraHelper.getAuraBase(level, at), vis);
        near(h, "wellspring", AuraHelper.getVis(level, at) - vis, 2);
        AuraHelper.addVis(level, at, AuraHelper.getAuraBase(level, at));
        ticks(l, 65);
        yes(h, "leyborn: base " + AuraHelper.getAuraBase(level, at), l.hasEffect(MobEffects.REGENERATION));
        done(h);
    }

    /** Every optional hook really is in the class it was written for; the config lets a mismatch pass silently in play. */
    /** The key takes the reach of skills away and gives it back, and leaves other reach alone. */
    private static void reachToggle(GameTestHelper h) {
        ServerPlayer p = player(h);
        var block = p.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
        double plain = block.getValue(), arm = p.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE);
        for (String t : TREES) tree(t).streamSkills().toList().forEach(s -> s.unlock(p));
        near(h, "block reach from every tree", block.getValue() - plain, 2.5);
        near(h, "attack reach from every tree", p.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE) - arm, 0.5);
        block.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(KSkillsPerks.id("test_gear"), 1, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
        ReachToggle.toggle(p);
        near(h, "switched off, gear stays", block.getValue(), plain + 1);
        near(h, "attack reach off", p.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE), arm);
        tree("builder").resetSkills(p);
        ticks(p, 12);
        near(h, "still right after a reset", block.getValue(), plain + 1);
        ReachToggle.toggle(p);
        near(h, "attack reach back on", p.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE), arm + 0.5);
        h.succeed();
    }

    /** A real gun, fired and reloaded with and without the ranged tree. */
    private static void gunsGain(GameTestHelper h) {
        var type = BuiltInRegistries.ITEM.stream().filter(i -> i.getClass().getName().endsWith("arsenal.GunItem")).toList();
        yes(h, "guns found: " + type.size(), !type.isEmpty());
        double[] dealt = new double[2], speed = new double[2];
        int[] reload = new int[2];
        try {
            Class<?> gunClass = type.getFirst().getClass();
            var stats = gunClass.getMethod("stats", ItemStack.class);
            Item gun = type.stream().filter(i -> BuiltInRegistries.ITEM.getKey(i).getPath().contains("revolver")).findFirst().orElse(type.getFirst());
            ItemStack stack = new ItemStack(gun);
            Object s = stats.invoke(null, stack);
            var ticksOf = gunClass.getDeclaredMethod("playerTicks", Player.class, int.class);
            ticksOf.setAccessible(true);
            var discharge = Arrays.stream(gunClass.getDeclaredMethods()).filter(m -> m.getName().equals("discharge")).findFirst().orElseThrow();
            for (int i = 0; i < 2; i++) {
                ServerPlayer p = player(h);
                if (i == 1) tree("ranged").streamSkills().filter(k -> !k.getId().startsWith("special_") && !k.getId().equals("point_5")).toList().forEach(k -> k.unlock(p));
                if (i == 1) tree("ranged").streamSkills().filter(k -> k.getId().equals("point_5")).toList().forEach(k -> k.unlock(p));
                noChance(p);
                reload[i] = (Integer) ticksOf.invoke(null, p, 100);
                Vec3 eye = p.getEyePosition();
                discharge.invoke(null, h.getLevel(), p, stack, s, eye, eye, 0f, 0f, 0f);
                var bullets = h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.projectile.Projectile.class, p.getBoundingBox().inflate(4), b -> b.getOwner() == p);
                yes(h, "a bullet left the barrel", !bullets.isEmpty());
                speed[i] = bullets.getFirst().getDeltaMovement().length();
                Mob cow = cow(h, p, 0, 0);
                var source = new DamageSource(h.getLevel().registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.parse("creative_arsenal:bullet"))), bullets.getFirst(), p);
                dealt[i] = hit(cow, source, 10);
                bullets.forEach(net.minecraft.world.entity.Entity::discard);
                cow.discard();
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        near(h, "bullet damage with the ranged tree", dealt[1] / dealt[0], 1.35);
        near(h, "bullet speed with the ranged tree", speed[1] / speed[0], 1.25);
        near(h, "100 ticks of reloading become", reload[1], 71);
        h.succeed();
    }

    /** Damage of a number of pump shotgun blasts from close by, every pellet on target. */
    private static double blasts(GameTestHelper h, ServerPlayer p, Mob target, int count) throws ReflectiveOperationException {
        Item gun = BuiltInRegistries.ITEM.getValue(Identifier.parse("creative_arsenal:pump_shotgun"));
        ItemStack stack = new ItemStack(gun);
        Object stats = gun.getClass().getMethod("stats", ItemStack.class).invoke(null, stack);
        var discharge = Arrays.stream(gun.getClass().getDeclaredMethods()).filter(m -> m.getName().equals("discharge")).findFirst().orElseThrow();
        Vec3 eye = p.getEyePosition();
        double dealt = 0;
        for (int i = 0; i < count; i++) {
            target.setHealth(1000);
            target.setDeltaMovement(Vec3.ZERO);
            discharge.invoke(null, h.getLevel(), p, stack, stats, eye, eye, 0f, 0f, 0f);
            for (var pellet : h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.projectile.Projectile.class, p.getBoundingBox().inflate(4), b -> b.getOwner() == p)) {
                pellet.tick();
                pellet.discard();
            }
            // the blast lands at the end of the tick, which this player doesn't live to see
            Class.forName("com.kragnoth.creativearsenal.content.arsenal.Blast").getMethod("land", net.neoforged.neoforge.event.tick.LevelTickEvent.Post.class)
                    .invoke(null, new net.neoforged.neoforge.event.tick.LevelTickEvent.Post(() -> true, h.getLevel()));
            dealt += 1000 - target.getHealth();
        }
        return dealt / count;
    }

    /** A shotgun blast is one hit, but the skills must gain as much from it as from its pellets. */
    private static void shotgunGains(GameTestHelper h) {
        try {
            for (int armor : new int[]{0, 15}) {
                ServerPlayer p = player(h);
                Mob cow = cow(h, p, 0, 0);
                cow.setPos(p.getX(), p.getY() + 0.6, p.getZ() + 2);
                cow.getAttribute(Attributes.ARMOR).setBaseValue(armor);
                double plain = blasts(h, p, cow, 30);
                PerkManager.set(p, Perk.THREEFOLD, "test", 1, false);
                near(h, "threefold on pellets, armor " + armor, blasts(h, p, cow, 30) / plain, 1.25);
                PerkManager.set(p, Perk.THREEFOLD, "test", 0, false);
                PerkManager.set(p, Perk.STILLNESS, "test", 1, false);
                p.setNoGravity(true);
                ticks(p, 45);
                near(h, "stillness on pellets, armor " + armor, blasts(h, p, cow, 30) / plain, 1.35);
                PerkManager.set(p, Perk.STILLNESS, "test", 0, false);
                PerkManager.set(p, Perk.HUNTERS_MARK, "test", 1, false);
                cow.getPersistentData().remove("kskills_perks:marked_until");
                near(h, "hunter's mark on the first blast, armor " + armor, blasts(h, p, cow, 1) / plain, 1 + com.kragnoth.kskillsperks.config.PerksConfig.MARK_BONUS.get() * 7 / 8);
                cow.getPersistentData().remove("kskills_perks:marked_until");
                cow.discard();
                ServerPlayer full = player(h);
                tree("ranged").streamSkills().toList().forEach(k -> k.unlock(full));
                Mob tank = cow(h, full, 0, 0);
                tank.setPos(full.getX(), full.getY() + 0.6, full.getZ() + 2);
                tank.getAttribute(Attributes.ARMOR).setBaseValue(armor);
                KSkillsPerks.LOGGER.info("[perktest] damage a blast, armor {}: plain {}, whole ranged tree {}", armor, plain, blasts(h, full, tank, 1500));
                tank.discard();
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        done(h);
    }

    private static void batchAndNet(GameTestHelper h) {
        ServerPlayer p = learn(h, player(h), Perk.BATCH_WORK);
        Item cog = BuiltInRegistries.ITEM.getValue(Identifier.parse("create:cogwheel"));
        for (int i = 0; i < 1000; i++) net.neoforged.neoforge.event.EventHooks.firePlayerCraftingEvent(p, new ItemStack(cog), new net.minecraft.world.SimpleContainer(9));
        ticks(p, 1);
        int extra = p.getInventory().countItem(cog);
        yes(h, "about 100 extra cogwheels from 1000: " + extra, extra > 65 && extra < 140);
        for (int i = 0; i < 300; i++) net.neoforged.neoforge.event.EventHooks.firePlayerCraftingEvent(p, new ItemStack(Items.IRON_INGOT), new net.minecraft.world.SimpleContainer(9));
        ticks(p, 1);
        near(h, "no extra ingots", p.getInventory().countItem(Items.IRON_INGOT), 0);

        ServerPlayer n = learn(h, player(h), Perk.SAFETY_NET);
        n.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COBBLESTONE, 5));
        hit(n, n.damageSources().fall(), 500);
        yes(h, "a deadly fall is survived with " + n.getHealth(), n.isAlive() && n.getHealth() >= 0.9f);
        near(h, "for one block", n.getMainHandItem().getCount(), 4);
        n.setHealth(n.getMaxHealth());
        hit(n, n.damageSources().fall(), 4);
        near(h, "a small fall costs none", n.getMainHandItem().getCount(), 4);
        n.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        hit(n, n.damageSources().fall(), 500);
        yes(h, "empty hands don't help", !n.isAlive());
        h.succeed();
    }

    /** A dash is "untouchable for half a second": no hit counts, however hard, then all of them do again. */
    private static void dashProtects(GameTestHelper h) {
        ServerPlayer p = player(h);
        PerkManager.set(p, Perk.DASH, "test", 1, false); // straight from the reward: needs no trees
        long now = p.level().getGameTime();
        ServerActions.handle(p, PerkActionPayload.DASH);
        for (int amount : new int[] {2, 6}) {
            p.hurtServer(p.level(), p.damageSources().generic(), amount);
            near(h, "health after a hit of " + amount + " while dashing", p.getHealth(), p.getMaxHealth());
        }
        yes(h, "safe for ten ticks", ServerActions.dashSafe(p.getUUID(), now + 9) && !ServerActions.dashSafe(p.getUUID(), now + 10));
        p.hurtServer(p.level(), p.damageSources().fellOutOfWorld(), 4);
        yes(h, "the void still hurts: " + p.getHealth(), p.getHealth() < p.getMaxHealth());
        p.setHealth(p.getMaxHealth());
        ServerActions.forget(p.getUUID());
        yes(h, "without a dash a hit counts", hit(p, p.damageSources().generic(), 6) > 0);
        h.succeed();
    }

    private static Mob dressed(GameTestHelper h, ServerPlayer near, EntityType<? extends Mob> type) {
        Mob mob = type.create(h.getLevel(), EntitySpawnReason.COMMAND);
        mob.setPos(near.getX() + 1, near.getY(), near.getZ());
        mob.setNoAi(true);
        ItemStack helmet = new ItemStack(Items.IRON_HELMET);
        helmet.setDamageValue(7);
        mob.setItemSlot(EquipmentSlot.HEAD, helmet);
        mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        return mob;
    }

    /** A sneaking click with an empty hand, as the server handles it. True when the perk took the click. */
    private static boolean pick(ServerPlayer p, Mob mob) {
        return net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(
                new net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract(p, net.minecraft.world.InteractionHand.MAIN_HAND, mob)).isCanceled();
    }

    private static int carried(ServerPlayer p) {
        return p.getInventory().countItem(Items.IRON_HELMET) + p.getInventory().countItem(Items.IRON_SWORD);
    }

    /** Thief: 20/60/90%, one thing per mob, and the mob loses exactly what the player gains. */
    private static void thiefSteals(GameTestHelper h) {
        ServerPlayer p = player(h);
        p.setShiftKeyDown(true);
        yes(h, "without the perk a click is a click", !pick(p, dressed(h, p, EntityType.ZOMBIE)));
        double[] want = {0.2, 0.6, 0.9};
        for (int level = 1; level <= 3; level++) {
            PerkManager.set(p, Perk.THIEF, "test", level, false);
            int got = 0, helmets = 0, tries = 4000;
            for (int i = 0; i < tries; i++) {
                p.getInventory().clearContent();
                p.getInventory().setSelectedSlot(8);
                ThiefPerk.forget(p.getUUID());
                Mob z = dressed(h, p, EntityType.ZOMBIE);
                pick(p, z);
                int left = (z.getItemBySlot(EquipmentSlot.HEAD).isEmpty() ? 0 : 1) + (z.getMainHandItem().isEmpty() ? 0 : 1), mine = carried(p);
                if (left + mine != 2 || mine > 1) h.fail("things made or lost: mob " + left + ", player " + mine);
                if (mine == 0 && z.getTarget() != p) h.fail("a mob that caught the thief does nothing");
                if (mine == 1 && z.getTarget() != null) h.fail("a robbed mob noticed");
                got += mine;
                helmets += p.getInventory().countItem(Items.IRON_HELMET);
            }
            double rate = got / (double) tries;
            KSkillsPerks.LOGGER.info("[perktest] thief {}: {} (want {}), helmets {} of {}", level, rate, want[level - 1], helmets, got);
            yes(h, "thief " + level + " works " + rate, Math.abs(rate - want[level - 1]) < 0.035);
            yes(h, "takes any piece", Math.abs(helmets / (double) got - 0.5) < 0.08);
        }
        // once per mob, wear kept
        Mob z = dressed(h, p, EntityType.ZOMBIE);
        z.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        ItemStack worn = z.getItemBySlot(EquipmentSlot.HEAD).copy();
        worn.enchant(h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(net.minecraft.world.item.enchantment.Enchantments.PROTECTION), 2);
        z.setItemSlot(EquipmentSlot.HEAD, worn.copy());
        p.getInventory().clearContent();
        p.getInventory().setSelectedSlot(8);
        for (int i = 0; i < 60 && carried(p) == 0; i++) { ThiefPerk.forget(p.getUUID()); pick(p, z); }
        ItemStack stolen = ItemStack.EMPTY;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (p.getInventory().getItem(i).is(Items.IRON_HELMET)) stolen = p.getInventory().getItem(i);
        KSkillsPerks.LOGGER.info("[perktest] thief got {} wear {}, the mob's had {}", stolen.getComponentsPatch(), stolen.getDamageValue(), worn.getDamageValue());
        yes(h, "the same helmet, wear and enchantments too", ItemStack.isSameItemSameComponents(stolen, worn) && stolen.isEnchanted());
        z.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        for (int i = 0; i < 60; i++) { ThiefPerk.forget(p.getUUID()); pick(p, z); }
        yes(h, "a mob is robbed once", carried(p) == 1);
        // the wait after getting caught
        PerkManager.set(p, Perk.THIEF, "test", 1, false);
        int caught = 0;
        for (int round = 0; round < 40; round++) {
            ThiefPerk.forget(p.getUUID());
            Mob first = dressed(h, p, EntityType.ZOMBIE);
            int before = carried(p);
            pick(p, first);
            if (carried(p) > before) continue;
            caught++;
            for (int i = 0; i < 20; i++) pick(p, dressed(h, p, EntityType.ZOMBIE));
            yes(h, "no second try while lying low", carried(p) == before);
        }
        yes(h, "got caught sometimes", caught > 10);
        // what is safe
        PerkManager.set(p, Perk.THIEF, "test", 3, false);
        Mob kept = dressed(h, p, EntityType.ZOMBIE);
        kept.setDropChance(EquipmentSlot.HEAD, 0);
        kept.setDropChance(EquipmentSlot.MAINHAND, 0);
        yes(h, "gear that never drops is safe", ThiefPerk.stealable(kept).isEmpty() && !pick(p, kept));
        yes(h, "bosses are safe", ThiefPerk.stealable(dressed(h, p, EntityType.WITHER)).isEmpty());
        p.getInventory().setItem(8, new ItemStack(Items.STICK));
        yes(h, "needs an empty hand", !pick(p, dressed(h, p, EntityType.ZOMBIE)));
        p.getInventory().setItem(8, ItemStack.EMPTY);
        p.setShiftKeyDown(false);
        yes(h, "needs sneaking", !pick(p, dressed(h, p, EntityType.ZOMBIE)));
        h.succeed();
    }

    private static void hooksApply(GameTestHelper h) {
        String t = "com.leclowndu93150.thaumaturge.content.", n = "com.breakinblocks.neovitae.";
        List<String> missing = new ArrayList<>();
        for (String c : List.of(t + "infusion.BlockEntityInfusionMatrix", t + "research.note.ItemResearchNote", t + "research.pool.AspectPools", t + "research.scan.ScanBindings",
                t + "workbench.ArcaneCraftingTransactions", t + "entity.EntityCausalityCollapser", t + "warp.WarpLedger", t + "golem.press.BlockEntityGolemBuilder",
                n + "common.item.BloodOrbItem", n + "common.block.AraVitaeBlock", n + "common.item.sigil.SigilItem", n + "common.menu.HellfireForgeMenu", n + "common.blockentity.TabulaVitaeBlockEntity",
                n + "spiritus.SpiritusEventHandler", n + "common.entity.projectile.AbstractEntityThrowingDagger", n + "common.blockentity.DungeonSealBlockEntity")) {
            try {
                if (Arrays.stream(Class.forName(c).getDeclaredMethods()).noneMatch(m -> m.getName().contains("kskills$"))) missing.add(c);
            } catch (ClassNotFoundException e) {
                missing.add(c + " (no class)");
            }
        }
        String he = "com.titammods.";
        java.util.Map.of("hephaestus", List.of(he + "common.blockentities.TableBlockEntity", he + "common.blockentities.BasinBlockEntity"),
                "hephaestus_tools", List.of(he + "hephaestus_tools.tables.menu.WorkbenchMenu", he + "hephaestus_tools.tables.menu.ArsenalTableMenu"),
                "creative_arsenal", List.of("com.kragnoth.creativearsenal.content.arsenal.GunItem"),
                "forbidden_arcanus", List.of("com.stal111.forbidden_arcanus.common.advancements.critereon.RitualCompletedTrigger")).forEach((mod, classes) -> {
            if (net.neoforged.fml.ModList.get().isLoaded(mod)) for (String c : classes) {
                try {
                    if (Arrays.stream(Class.forName(c).getDeclaredMethods()).noneMatch(m -> m.getName().contains("kskills$"))) missing.add(c);
                } catch (ClassNotFoundException e) {
                    missing.add(c + " (no class)");
                }
            }
        });
        yes(h, "hooks missing: " + missing, missing.isEmpty());
        h.succeed();
    }

    /** New places pay once, for good. */
    private static void explorerExperience(GameTestHelper h) {
        var level = h.getLevel();
        ServerPlayer p = player(h);
        int was = xp(p, "explorer");
        Discoveries.look(p);
        near(h, "first look: dimension 50, biome 15, area 1.5", xp(p, "explorer") - was, 66);
        Discoveries.look(p);
        near(h, "looking again", xp(p, "explorer") - was, 66);
        p.setPos(p.getX() + 64, p.getY(), p.getZ());
        level.getChunk(p.blockPosition());
        Discoveries.look(p);
        near(h, "64 blocks on: another 1.5", xp(p, "explorer") - was, 68);

        // a real structure, put into the chunks the way world generation does
        var ids = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        int[] want = {25, 8}; // first of its kind, then 0.3 of that for the next one (7.5, rounded by the saved-up rest)
        for (int i = 0; i < 2; i++) {
            var hut = ids.getOrThrow(ResourceKey.create(Registries.STRUCTURE, Identifier.parse("minecraft:swamp_hut")));
            var source = level.getChunkSource();
            var chunk = net.minecraft.world.level.ChunkPos.containing(p.blockPosition());
            chunk = new net.minecraft.world.level.ChunkPos(chunk.x() + 1, chunk.z());
            level.getChunk(chunk.x(), chunk.z());
            var start = hut.value().generate(hut, level.dimension(), level.registryAccess(), source.getGenerator(), source.getGenerator().getBiomeSource(), source.randomState(),
                    level.getStructureManager(), level.getSeed(), chunk, 0, level, b -> true);
            yes(h, "test structure generated", start.isValid());
            BlockPos middle = start.getPieces().getFirst().getBoundingBox().getCenter();
            level.getChunk(chunk.x(), chunk.z()).setStartForStructure(hut.value(), start);
            var there = level.getChunk(middle);
            there.addReferenceForStructure(hut.value(), chunk.pack());
            p.setPos(middle.getX() + 0.5, middle.getY() + 40, middle.getZ() + 0.5);
            Discoveries.look(p); // the area may be new
            was = xp(p, "explorer");
            Discoveries.look(p);
            near(h, "above the structure", xp(p, "explorer") - was, 0);
            p.setPos(middle.getX() + 0.5, middle.getY(), middle.getZ() + 0.5);
            Discoveries.look(p);
            Discoveries.look(p);
            int paid = xp(p, "explorer") - was;
            yes(h, "inside structure " + (i + 1) + " paid " + paid + ", about " + want[i] + " wanted", Math.abs(paid - want[i]) <= 1);
        }

        // saved and loaded, nothing is forgotten
        var ops = net.minecraft.nbt.NbtOps.INSTANCE;
        var data = p.getData(com.kragnoth.kskillsperks.perk.ModAttachments.DISCOVERIES);
        var saved = Discoveries.CODEC.codec().encodeStart(ops, data).getOrThrow();
        p.setData(com.kragnoth.kskillsperks.perk.ModAttachments.DISCOVERIES, Discoveries.CODEC.codec().parse(ops, saved).getOrThrow());
        was = xp(p, "explorer");
        Discoveries.look(p);
        near(h, "after saving and loading", xp(p, "explorer") - was, 0);

        // the stats other mods keep
        for (Object[] c : new Object[][]{{"lootr:looted_stat", 3}, {"waystones:waystone_activated", 8}, {"goblintraders:trade_with_goblin", 2}}) {
            var id = BuiltInRegistries.CUSTOM_STAT.getValue(Identifier.parse((String) c[0]));
            if (id == null) continue;
            was = xp(p, "explorer");
            p.awardStat(net.minecraft.stats.Stats.CUSTOM.get(id));
            near(h, (String) c[0], xp(p, "explorer") - was, (Integer) c[1]);
        }
        done(h);
    }

    /** A tree only learns from what belongs to it. */
    private static void fittingExperience(GameTestHelper h) {
        ServerPlayer p = player(h);
        Mob zombie = EntityType.ZOMBIE.create(h.getLevel(), EntitySpawnReason.COMMAND);
        int was = xp(p, "melee");
        hit(p, p.damageSources().fall(), 6);
        hit(p, p.damageSources().cactus(), 4);
        near(h, "falling and cactus teach no melee", xp(p, "melee") - was, 0);
        p.setHealth(p.getMaxHealth());
        hit(p, p.damageSources().mobAttack(zombie), 6);
        yes(h, "a zombie's blow pays melee " + (xp(p, "melee") - was), xp(p, "melee") > was);
        was = xp(p, "melee");
        p.awardStat(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.DAMAGE_BLOCKED_BY_SHIELD), 60);
        near(h, "6 damage blocked", xp(p, "melee") - was, 3);

        was = xp(p, "blood");
        p.setHealth(4);
        p.heal(10);
        hit(p, p.damageSources().fall(), 4);
        near(h, "healing and falling teach no blood magic", xp(p, "blood") - was, 0);

        Mob cow = cow(h, p, 1, 0);
        int ranged = xp(p, "ranged"), thaum = xp(p, "thaumaturgy");
        var fire = h.getLevel().registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.parse("thaumaturge:focus_fire")));
        hit(cow, new DamageSource(fire, p), 10);
        near(h, "a fire focus is not archery", xp(p, "ranged") - ranged, 0);
        yes(h, "but thaumaturgy, " + (xp(p, "thaumaturgy") - thaum), xp(p, "thaumaturgy") > thaum);
        shoot(p, cow);
        yes(h, "an arrow pays ranged " + (xp(p, "ranged") - ranged), xp(p, "ranged") > ranged);
        done(h);
    }

    private static void miningExperience(GameTestHelper h) {
        var level = h.getLevel();
        ServerPlayer p = player(h);
        BlockPos at = h.absolutePos(new BlockPos(3, 3, 3));
        Object[][] cases = {{Blocks.STONE, Items.NETHERITE_PICKAXE, 20, 3}, {Blocks.DEEPSLATE, Items.NETHERITE_PICKAXE, 20, 6}, {Blocks.OBSIDIAN, Items.NETHERITE_PICKAXE, 5, 5},
                {Blocks.STONE, Items.AIR, 20, 0}, {Blocks.TORCH, Items.AIR, 20, 0}};
        for (Object[] c : cases) {
            int was = xp(p, "builder");
            for (int i = 0; i < (Integer) c[2]; i++) {
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack((net.minecraft.world.item.Item) c[1]));
                level.setBlock(at, ((Block) c[0]).defaultBlockState(), 2);
                p.gameMode.destroyBlock(at);
            }
            int paid = xp(p, "builder") - was;
            yes(h, c[2] + " x " + c[0] + " with " + c[1] + " paid " + paid + ", about " + c[3] + " wanted", Math.abs(paid - (Integer) c[3]) <= 1);
        }
        // 5 diamond ores: 1.5 for hardness, 7.5 to 17.5 for the 3 to 7 experience each drops
        int was = xp(p, "builder");
        for (int i = 0; i < 5; i++) {
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.NETHERITE_PICKAXE));
            level.setBlock(at, Blocks.DIAMOND_ORE.defaultBlockState(), 2);
            p.gameMode.destroyBlock(at);
        }
        int ore = xp(p, "builder") - was;
        yes(h, "5 diamond ores paid " + ore + ", 8 to 20 wanted", ore >= 8 && ore <= 20);

        // put down by hand, then mined
        ServerPlayer q = player(h);
        BlockPos on = h.absolutePos(new BlockPos(3, 1, 3));
        level.setBlock(on, Blocks.STONE.defaultBlockState(), 2);
        level.setBlock(on.above(), Blocks.AIR.defaultBlockState(), 2);
        place(q, on, Blocks.OBSIDIAN);
        yes(h, "obsidian placed", level.getBlockState(on.above()).is(Blocks.OBSIDIAN));
        was = xp(q, "builder");
        for (int i = 0; i < 5; i++) {
            q.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.NETHERITE_PICKAXE));
            level.setBlock(on.above(), Blocks.OBSIDIAN.defaultBlockState(), 2);
            q.gameMode.destroyBlock(on.above());
        }
        near(h, "mining where you just placed", xp(q, "builder") - was, 0);
        done(h);
    }

    private static void newerModsPay(GameTestHelper h) {
        ServerPlayer p = player(h);
        Object[][] cases = {{"engineer", Activity.TOOL_FORGED, "hephaestus_tools:pickaxe", 1.0, 10}, {"engineer", Activity.BLOCK_PLACED, "hephaestus:seared_bricks", 1.0, 1},
                {"engineer", Activity.BLOCK_PLACED, "minecraft:stone", 1.0, 0}, {"blood", Activity.ADVANCEMENT, "neovitae:neovitae/hellfire_forge", 1.0, 25},
                {"explorer", Activity.ADVANCEMENT, "minecraft:nether/root", 1.0, 25}, {"explorer", Activity.ADVANCEMENT, "create:root", 1.0, 0}};
        for (Object[] c : cases) {
            int before = xp(p, (String) c[0]);
            Activities.report(p, (Activity) c[1], c[2], (Double) c[3]);
            near(h, c[1] + " " + c[2], xp(p, (String) c[0]) - before, (Integer) c[4]);
        }
        if (net.neoforged.fml.ModList.get().isLoaded("hephaestus")) Castings.run(h, p);
        if (net.neoforged.fml.ModList.get().isLoaded("forbidden_arcanus")) ForgeRitual.run(h, p);
        done(h);
    }

    private static final class Castings {
        static void run(GameTestHelper h, ServerPlayer p) {
            // the first iron ingot is an advancement of Creative Engineering, which pays on its own
            p.getInventory().add(new ItemStack(Items.IRON_INGOT));
            p.getInventory().add(new ItemStack(Items.IRON_BLOCK));
            p.inventoryMenu.broadcastChanges();
            nextTick();
            for (String kind : List.of("seared_table", "seared_basin")) {
                BlockPos at = h.absolutePos(new BlockPos(3, 2, 3));
                h.getLevel().setBlockAndUpdate(at, BuiltInRegistries.BLOCK.getValue(Identifier.parse("hephaestus:" + kind)).defaultBlockState());
                var be = h.getLevel().getBlockEntity(at);
                int was = xp(p, "engineer");
                if (be instanceof com.titammods.common.blockentities.TableBlockEntity t) {
                    t.interact(p);
                    near(h, "empty table", xp(p, "engineer") - was, 0);
                    t.inventory.setStackInSlot(1, new ItemStack(Items.IRON_INGOT));
                    t.interact(p);
                } else if (be instanceof com.titammods.common.blockentities.BasinBlockEntity b) {
                    b.inventory.setStackInSlot(0, new ItemStack(Items.IRON_BLOCK));
                    b.interact(p);
                } else h.fail("no block entity for " + kind);
                near(h, "casting taken from " + kind, xp(p, "engineer") - was, 1);
            }
        }
    }

    private static final class ForgeRitual {
        static void run(GameTestHelper h, ServerPlayer p) {
            int was = xp(p, "thaumaturgy");
            for (var trigger : BuiltInRegistries.TRIGGER_TYPES) {
                if (trigger instanceof com.stal111.forbidden_arcanus.common.advancements.critereon.RitualCompletedTrigger t) t.trigger(p, Identifier.parse("forbidden_arcanus:eternal_stella"));
            }
            near(h, "forge ritual", xp(p, "thaumaturgy") - was, 25);
        }
    }

    /** Does the real thing in the other mods and checks the trees got paid. */
    private static void activitiesPay(GameTestHelper h) {
        var level = h.getLevel();
        ServerPlayer p = player(h);
        int was = xp(p, "thaumaturgy");
        var aspect = level.registryAccess().lookupOrThrow(IAspect.REGISTRY_KEY).listElements().filter(a -> !AspectPools.isDiscovered(p, a)).findFirst().orElseThrow();
        AspectPools.grant(p, aspect, 1);
        near(h, "new aspect " + aspect.key().identifier(), xp(p, "thaumaturgy") - was, 15);
        AspectPools.grant(p, aspect, 1);
        near(h, "known aspect", xp(p, "thaumaturgy") - was, 15);
        was = xp(p, "thaumaturgy");
        var scan = new ScanBindings();
        Identifier key = Identifier.parse("thaumaturge:scanned/item/kskills_test");
        scan.progressResearch(p, key);
        scan.progressResearch(p, key);
        near(h, "item scanned once", xp(p, "thaumaturgy") - was, 1);
        was = xp(p, "thaumaturgy");
        WarpHelper.addWarp(p, 1, WarpType.TEMPORARY);
        near(h, "temporary warp", xp(p, "thaumaturgy") - was, 0);
        WarpHelper.addWarp(p, 1, WarpType.PERMANENT);
        near(h, "permanent warp", xp(p, "thaumaturgy") - was, 10);

        was = xp(p, "blood");
        BlockPos altar = h.absolutePos(new BlockPos(3, 2, 3));
        level.setBlockAndUpdate(altar, NVBlocks.ARA_VITAE.block().get().defaultBlockState());
        ItemStack orb = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse("neovitae:blood_orb_weak")));
        orb.set(NVDataComponents.BINDING.get(), new Binding(p.getUUID(), p.getScoreboardName()));
        p.setItemInHand(InteractionHand.MAIN_HAND, orb);
        for (int i = 0; i < 3; i++) {
            p.setHealth(p.getMaxHealth());
            p.invulnerableTime = 0;
            orb.use(level, p, InteractionHand.MAIN_HAND);
        }
        AraVitaeTile tile = (AraVitaeTile) level.getBlockEntity(altar);
        yes(h, "self sacrifice: altar holds " + tile.getMainTank() + " EV, paid " + (xp(p, "blood") - was), tile.getMainTank() > 0 && xp(p, "blood") > was);

        // the rest through the reporting call, to check what the trees make of the numbers
        Object[][] cases = {{"engineer", Activity.ADVANCEMENT, "create:andesite_alloy", 1.0, 15}, {"engineer", Activity.ADVANCEMENT, "minecraft:story/root", 1.0, 0},
                {"thaumaturgy", Activity.RESEARCH_COMPLETED, "thaumaturge:x", 1.0, 30}, {"thaumaturgy", Activity.INFUSION_CRAFT, "a:b", 80.0, 25}, {"thaumaturgy", Activity.SPELL_CAST, null, 5.0, 1},
                {"blood", Activity.ALTAR_CRAFT, "a:b", 2.0, 10}, {"blood", Activity.RITUAL_ACTIVATED, "a", 10000.0, 35}, {"blood", Activity.DUNGEON_ROOM, null, 1.0, 20}};
        for (Object[] c : cases) {
            int before = xp(p, (String) c[0]);
            Activities.report(p, (Activity) c[1], c[2], (Double) c[3]);
            near(h, c[1] + " " + c[2], xp(p, (String) c[0]) - before, (Integer) c[4]);
        }
        int before = xp(p, "blood");
        for (int i = 0; i < 100; i++) Activities.report(p, Activity.SIGIL_USED, "a:b", 500);
        near(h, "sigil spam stops at 15 a minute", xp(p, "blood") - before, 15);
        done(h);
    }
}
