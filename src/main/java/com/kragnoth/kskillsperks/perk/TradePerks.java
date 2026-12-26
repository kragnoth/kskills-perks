package com.kragnoth.kskillsperks.perk;

import com.kragnoth.kskillsperks.KSkillsPerks;
import com.kragnoth.kskillsperks.compat.CreateCompat;
import com.kragnoth.kskillsperks.config.PerksConfig;
import com.kragnoth.kskillsperks.xp.Activities;
import com.kragnoth.kskillsperks.xp.Activity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.UUID;

/** Engineer and Builder perks (2.0.0). */
@EventBusSubscriber(modid = KSkillsPerks.MOD_ID)
public final class TradePerks {
    private TradePerks() { }

    /** Cheap blocks Spare Parts may give back; storage blocks and anything valuable stay out. */
    public static final TagKey<Block> SPARE = TagKey.create(Registries.BLOCK, KSkillsPerks.id("spare_parts"));

    /** Dug up or packed rather than built with: placing these counts for a quarter. */
    public static final TagKey<Block> PLAIN = TagKey.create(Registries.BLOCK, KSkillsPerks.id("plain_blocks"));

    private static final class State {
        int streak = 0;
        long placedAt = 0;
        final java.util.List<ItemStack> spare = new java.util.ArrayList<>();
        /** Where this player placed lately: placing there again pays nothing. */
        final LinkedHashSet<Long> spots = new LinkedHashSet<>();
    }

    private static final Map<UUID, State> STATES = new HashMap<>();

    static void forget(UUID id) {
        STATES.remove(id);
    }

    static void effect(Player p, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect, int ticks, int amplifier) {
        p.addEffect(new MobEffectInstance(effect, ticks, amplifier, true, false, true));
    }

    // ------------------------------------------------------------------ mining
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDrops(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof ServerPlayer p) || !PerkManager.has(p, Perk.CHUTE)) return;
        for (ItemEntity drop : event.getDrops()) {
            ItemStack stack = drop.getItem().copy();
            p.getInventory().add(stack); // leaves what doesn't fit
            drop.setItem(stack);
        }
        event.getDrops().removeIf(e -> e.getItem().isEmpty());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onMined(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof ServerPlayer p)) return;
        State s = STATES.get(p.getUUID());
        if (s != null && s.spots.contains(event.getPos().asLong())) return; // placing and breaking the same block teaches nothing
        var id = BuiltInRegistries.BLOCK.getKey(event.getState().getBlock());
        if (event.getState().is(net.neoforged.neoforge.common.Tags.Blocks.ORES)) Activities.report(p, Activity.ORE_MINED, id);
        Activities.report(p, Activity.BLOCK_MINED, id, event.getState().getDestroySpeed(event.getLevel(), event.getPos()));
        Activities.report(p, Activity.BLOCK_EXPERIENCE, id, event.getDroppedExperience());
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        if (event.getEntity().getY() < 0 && PerkManager.has(event.getEntity(), Perk.DEEP_SHIFT)) {
            event.setNewSpeed((float) (event.getNewSpeed() * (1 + PerksConfig.DEEP_SHIFT_BONUS.get())));
        }
    }

    @SubscribeEvent
    public static void onIncoming(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        if (event.getSource().is(DamageTypeTags.IS_FIRE) && PerkManager.has(p, Perk.HEATPROOF)) {
            event.setAmount((float) (event.getAmount() * (1 - PerksConfig.HEATPROOF_REDUCTION.get())));
        }
        if (PerkManager.has(p, Perk.SAFETY_RATED)) {
            // crushing wheels, drills, saws, fans, trains
            if (event.getSource().typeHolder().unwrapKey().filter(k -> k.identifier().getNamespace().equals("create")).isPresent()) event.setCanceled(true);
            else if (event.getSource().is(DamageTypeTags.IS_EXPLOSION)) event.setAmount((float) (event.getAmount() * (1 - PerksConfig.SAFETY_BLAST_REDUCTION.get())));
        }
    }

    /** Machine parts and the like, never ingots, gems or anything that turns back into what it was made of. */
    public static final TagKey<net.minecraft.world.item.Item> BATCH = TagKey.create(Registries.ITEM, KSkillsPerks.id("batch_work"));

    @SubscribeEvent
    public static void onCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p instanceof net.neoforged.neoforge.common.util.FakePlayer || p.hasInfiniteMaterials()) return;
        ItemStack made = event.getCrafting();
        if (made.isEmpty() || made.getMaxStackSize() == 1 || !made.is(BATCH)
                || made.is(net.neoforged.neoforge.common.Tags.Items.INGOTS) || made.is(net.neoforged.neoforge.common.Tags.Items.NUGGETS) || made.is(net.neoforged.neoforge.common.Tags.Items.STORAGE_BLOCKS)
                || made.is(net.neoforged.neoforge.common.Tags.Items.GEMS) || made.is(net.neoforged.neoforge.common.Tags.Items.RAW_MATERIALS) || !PerkManager.has(p, Perk.BATCH_WORK)
                || p.getRandom().nextDouble() >= PerksConfig.BATCH_CHANCE.get()) return;
        ItemStack extra = made.copyWithCount(1);
        STATES.computeIfAbsent(p.getUUID(), u -> new State()).spare.add(extra); // next tick, once the crafting grid is settled
        p.level().playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.ITEM_PICKUP, net.minecraft.sounds.SoundSource.PLAYERS, 0.4f, 1.4f);
    }

    /** Safety Net: a block in hand is spent on a fall that would have killed. */
    @SubscribeEvent
    public static void onDeadlyFall(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !event.getSource().is(DamageTypeTags.IS_FALL)
                || event.getNewDamage() < p.getHealth() || !PerkManager.has(p, Perk.SAFETY_NET)) return;
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack held = p.getItemInHand(hand);
            if (!(held.getItem() instanceof BlockItem)) continue;
            held.consume(1, p);
            event.setNewDamage(Math.max(0, p.getHealth() - 1));
            p.level().playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.WOOL_FALL, net.minecraft.sounds.SoundSource.PLAYERS, 1f, 0.8f);
            return;
        }
    }

    // ------------------------------------------------------------------ building
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.hasInfiniteMaterials()) return;
        BlockState placed = event.getPlacedBlock();
        State s = STATES.computeIfAbsent(p.getUUID(), u -> new State());
        long now = p.level().getGameTime();

        s.streak = now - s.placedAt <= 40 ? s.streak + 1 : 1;
        s.placedAt = now;
        if (s.streak % PerksConfig.RHYTHM_BLOCKS.get() == 0 && PerkManager.has(p, Perk.RHYTHM)) {
            effect(p, MobEffects.SPEED, 200, 0);
            effect(p, MobEffects.HASTE, 200, 0);
        }
        if (placed.is(SPARE) && PerkManager.has(p, Perk.SPARE_PARTS) && p.getRandom().nextDouble() < PerksConfig.SPARE_CHANCE.get()) {
            ItemStack back = new ItemStack(placed.getBlock());
            if (!back.isEmpty()) s.spare.add(back); // not now: the game still has to take the placed block out of the hand
        }
        if (s.spots.add(event.getPos().asLong())) {
            if (s.spots.size() > 512) s.spots.removeFirst();
            Activities.report(p, Activity.BLOCK_PLACED, BuiltInRegistries.BLOCK.getKey(placed.getBlock()), placed.is(PLAIN) ? 0.25 : 1);
        }
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && PerkManager.has(p, Perk.SURE_HANDS)
                && (p.getMainHandItem().getItem() instanceof BlockItem || p.getOffhandItem().getItem() instanceof BlockItem)) {
            event.setDamageMultiplier((float) (event.getDamageMultiplier() * (1 - PerksConfig.SURE_HANDS_REDUCTION.get())));
        }
    }

    private static boolean holdsLight(Player p) {
        for (InteractionHand hand : InteractionHand.values()) {
            if (p.getItemInHand(hand).getItem() instanceof BlockItem b && b.getBlock().defaultBlockState().getLightEmission(p.level(), BlockPos.ZERO) >= 7) return true;
        }
        return false;
    }

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.isSpectator()) return;
        if (p.isShiftKeyDown() && !p.onGround() && p.fallDistance > 2 && !p.getAbilities().flying && PerkManager.has(p, Perk.RIGGING)) {
            effect(p, MobEffects.SLOW_FALLING, 15, 0);
        }
        State s = STATES.get(p.getUUID());
        if (s != null && !s.spare.isEmpty()) {
            s.spare.forEach(p.getInventory()::placeItemBackInInventory);
            s.spare.clear();
        }
        int t = p.tickCount;
        if (t % 20 == 0 && PerkManager.has(p, Perk.SITE_LAMP) && holdsLight(p)) effect(p, MobEffects.NIGHT_VISION, 260, 0);
        if (t % 40 == 0) {
            boolean hum = PerkManager.has(p, Perk.MACHINE_HUM), tune = t % 200 == 0 && PerkManager.has(p, Perk.TUNE_UP);
            if ((hum || tune) && CreateCompat.machineTurningNear(p, PerksConfig.HUM_RADIUS.get())) {
                if (hum) effect(p, MobEffects.HASTE, 60, 0);
                if (tune) for (InteractionHand hand : InteractionHand.values()) {
                    ItemStack tool = p.getItemInHand(hand);
                    if (tool.isDamaged()) tool.setDamageValue(Math.max(0, tool.getDamageValue() - PerksConfig.TUNE_UP_POINTS.get()));
                }
            }
        }
    }
}
