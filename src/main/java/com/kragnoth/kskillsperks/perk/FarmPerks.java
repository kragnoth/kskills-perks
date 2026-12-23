package com.kragnoth.kskillsperks.perk;

import com.kragnoth.kskillsperks.KSkillsPerks;
import com.kragnoth.kskillsperks.config.PerksConfig;
import com.kragnoth.kskillsperks.xp.Activities;
import com.kragnoth.kskillsperks.xp.Activity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Farmer perks (2.1.0) and what farming reports. Crop growth, Rancher and Auto-Replant are older and live elsewhere. */
@EventBusSubscriber(modid = KSkillsPerks.MOD_ID)
public final class FarmPerks {
    private FarmPerks() { }

    // ------------------------------------------------------------------ what counts as a ripe crop
    /** Fully grown farm crops. Stems, saplings and things that merely have an age (cane, cactus, kelp) are not. */
    public static boolean isRipe(BlockState state) {
        if (state.getBlock() instanceof CropBlock crop) return crop.isMaxAge(state);
        if (state.getBlock() instanceof StemBlock || !(state.is(BlockTags.CROPS) || state.is(Blocks.NETHER_WART) || state.is(Blocks.COCOA))) return false;
        for (Property<?> property : state.getProperties()) {
            if (property.getName().equals("upper") && Boolean.TRUE.equals(state.getValue(property))) return false; // Cultivar: the plant is rooted below
        }
        for (Property<?> property : state.getProperties()) {
            if (property instanceof IntegerProperty age && age.getName().equals("age")) {
                return state.getValue(age) == age.getPossibleValues().stream().mapToInt(i -> i).max().orElse(-1);
            }
        }
        return false;
    }

    public static String id(BlockState state) {
        return BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
    }

    public static boolean isSeed(ItemStack stack) {
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return stack.is(Tags.Items.SEEDS) || id.getNamespace().equals("cultivar") && id.getPath().contains("seed");
    }

    /** The part of a harvest that is worth having twice: everything but the seeds. */
    public static List<ItemStack> produce(BlockState state, ServerLevel level, BlockPos pos, List<ItemStack> drops) {
        return drops.stream().filter(s -> !s.isEmpty() && !isSeed(s)).map(ItemStack::copy).toList();
    }

    // ------------------------------------------------------------------ experience: the same thing over and over is worth less
    private static final double HALF_LIFE = 12000; // ten minutes
    private record Recent(double count, long at) { }
    private static final Map<UUID, Map<String, Recent>> RECENT = new HashMap<>();

    /** 1 for something new, half after some 64 of it, never under 0.2; forgotten by half every ten minutes. */
    private static double freshness(ServerPlayer p, String what, double weight) {
        var mine = RECENT.computeIfAbsent(p.getUUID(), u -> new HashMap<>());
        long now = p.level().getServer().getTickCount();
        Recent r = mine.get(what);
        double count = r == null ? 0 : r.count() * Math.pow(0.5, (now - r.at()) / HALF_LIFE);
        mine.put(what, new Recent(count + weight, now));
        return Math.max(0.2, 1 / (1 + count / 64));
    }

    /** For the tests: what this many harvests, taking turns between this many kinds, add up to. */
    public static double worth(ServerPlayer p, int harvests, int kinds) {
        double sum = 0;
        for (int i = 0; i < harvests; i++) sum += freshness(p, "test:" + i % kinds, 1);
        return sum;
    }

    /** A ripe crop was harvested: pays for it, and says (non-empty) when Bumper Crop gives the produce again. */
    public static Optional<Integer> harvested(ServerPlayer p, String crop) {
        if (p instanceof FakePlayer || p.hasInfiniteMaterials()) return Optional.empty();
        Activities.report(p, Activity.CROP_HARVESTED, crop, freshness(p, crop, 1));
        return PerkManager.has(p, Perk.BUMPER_CROP) && p.getRandom().nextDouble() < PerksConfig.BUMPER_CHANCE.get() ? Optional.of(2) : Optional.empty();
    }

    @SubscribeEvent(priority = EventPriority.HIGH) // before Auto-Replant takes its seed
    public static void onDrops(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof ServerPlayer p) || !isRipe(event.getState())) return;
        ServerLevel level = event.getLevel();
        BlockPos pos = event.getPos();
        harvested(p, id(event.getState())).ifPresent(times -> {
            List<ItemStack> drops = event.getDrops().stream().map(ItemEntity::getItem).toList();
            for (ItemStack extra : produce(event.getState(), level, pos, drops)) {
                event.getDrops().add(new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, extra));
            }
        });
    }

    /** Melons and pumpkins only count on their stem: one put down by hand is not a harvest. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBreak(BreakBlockEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer p) || !(event.getState().is(Blocks.MELON) || event.getState().is(Blocks.PUMPKIN))) return;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockState stem = event.getLevel().getBlockState(event.getPos().relative(d));
            if (stem.getBlock() instanceof AttachedStemBlock && stem.getValue(AttachedStemBlock.FACING) == d.getOpposite()) {
                harvested(p, id(event.getState())).ifPresent(times -> LATER.add(() -> // the block's own drops, once more
                        Block.getDrops(event.getState(), p.level(), event.getPos(), null, p, p.getMainHandItem())
                                .forEach(s -> Block.popResource(p.level(), event.getPos(), s))));
                return;
            }
        }
    }

    // ------------------------------------------------------------------ sowing
    private static final Deque<Runnable> LATER = new ArrayDeque<>();

    /** The age a crop this player sows starts at. */
    public static int startAge(Player p, int maxAge) {
        return PerkManager.has(p, Perk.GOOD_START) ? (int) Math.min(maxAge - 1, Math.round(maxAge * PerksConfig.GOOD_START_SHARE.get())) : 0;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !PerkManager.has(p, Perk.GOOD_START)
                || !(event.getLevel() instanceof ServerLevel level) || !(level.getBlockState(event.getPos()).getBlock() instanceof CropBlock)) return;
        BlockPos pos = event.getPos().immutable();
        LATER.add(() -> { // also after a harvest in place, which replants once this event is over
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof CropBlock crop && crop.getAge(state) == 0) {
                level.setBlock(pos, crop.getStateForAge(startAge(p, crop.getMaxAge())), Block.UPDATE_CLIENTS);
            }
        });
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBonemeal(BonemealEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer p) || p.hasInfiniteMaterials() || event.isCanceled() || !event.isValidBonemealTarget()) return;
        if (PerkManager.has(p, Perk.THRIFT) && p.getRandom().nextDouble() < PerksConfig.THRIFT_CHANCE.get()) {
            ItemStack back = event.getStack().copyWithCount(1);
            LATER.add(() -> p.getInventory().placeItemBackInInventory(back));
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        for (int n = LATER.size(); n > 0; n--) LATER.poll().run();
    }

    @SubscribeEvent
    public static void onStopped(ServerStoppedEvent event) {
        LATER.clear();
        RECENT.clear();
    }

    // ------------------------------------------------------------------ farmland
    /** Neither the farmer nor any animal near them tramples the field. */
    @SubscribeEvent
    public static void onTrample(BlockEvent.FarmlandTrampleEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        for (ServerPlayer p : level.players()) {
            if (p.blockPosition().closerThan(event.getPos(), 16) && PerkManager.has(p, Perk.SOFT_STEP)) {
                event.setCanceled(true);
                return;
            }
        }
    }

    /** Farmland within 7 blocks stays wet. */
    static void water(ServerPlayer p) {
        ServerLevel level = p.level();
        for (BlockPos pos : BlockPos.betweenClosed(p.blockPosition().offset(-7, -2, -7), p.blockPosition().offset(7, 1, 7))) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof FarmlandBlock && state.getValue(FarmlandBlock.MOISTURE) < FarmlandBlock.MAX_MOISTURE) {
                level.setBlock(pos, state.setValue(FarmlandBlock.MOISTURE, FarmlandBlock.MAX_MOISTURE), Block.UPDATE_CLIENTS);
            }
        }
    }

    // ------------------------------------------------------------------ animals
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBaby(BabyEntitySpawnEvent event) {
        if (event.isCanceled() || event.getChild() == null || !(event.getCausedByPlayer() instanceof ServerPlayer p)) return;
        String kind = BuiltInRegistries.ENTITY_TYPE.getKey(event.getChild().getType()).toString();
        Activities.report(p, Activity.ANIMAL_BRED, kind, freshness(p, kind, 4));
        if (PerkManager.has(p, Perk.TWINS) && p.getRandom().nextDouble() < PerksConfig.TWINS_CHANCE.get()
                && event.getParentA() instanceof AgeableMob a && event.getParentB() instanceof AgeableMob b && a.level() instanceof ServerLevel level) {
            AgeableMob twin = a.getBreedOffspring(level, b);
            if (twin != null) {
                twin.setBaby(true);
                twin.snapTo(a.getX(), a.getY(), a.getZ(), 0, 0);
                level.addFreshEntityWithPassengers(twin);
            }
        }
    }
}
