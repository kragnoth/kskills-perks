package com.kragnoth.kskillsperks.perk;

import com.kragnoth.kskillsperks.KSkillsPerks;
import com.kragnoth.kskillsperks.compat.CreateCompat;
import com.kragnoth.kskillsperks.config.PerksConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Perks that work on the machines around a player: Machine Hum, Good Yield, Second Helping, Tight Tolerances, Settled In (2.4.0). */
@EventBusSubscriber(modid = KSkillsPerks.MOD_ID)
public final class HomePerks {
    private HomePerks() { }

    /** What each player's Machine Hum has already told them about. */
    private static final Map<UUID, Set<Object>> HEARD = new HashMap<>();

    /** Something wrong with a Create machine. The key stays the same for as long as the trouble lasts. */
    public record Trouble(Object key, BlockPos pos, Component text) { }

    static void forget(UUID id) {
        HEARD.remove(id);
    }

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.isSpectator() || p.tickCount % 40 != 0) return;
        if (PerkManager.has(p, Perk.SETTLED_IN)) settle(p);
        if (PerkManager.has(p, Perk.MACHINE_HUM)) listen(p);
        else HEARD.remove(p.getUUID());
    }

    // ------------------------------------------------------------------ machine hum
    private static void listen(ServerPlayer p) {
        Set<Object> before = HEARD.getOrDefault(p.getUUID(), Set.of()), now = new HashSet<>();
        Trouble news = null;
        for (Trouble t : CreateCompat.troubleNear(p, PerksConfig.HUM_LISTEN_RADIUS.get(), PerksConfig.HUM_WARN_AT.get())) {
            now.add(t.key());
            if (news == null && !before.contains(t.key())) news = t;
            BlockPos at = t.pos();
            p.level().sendParticles(p, ParticleTypes.ANGRY_VILLAGER, true, false, at.getX() + 0.5, at.getY() + 1.1, at.getZ() + 0.5, 1, 0.2, 0.1, 0.2, 0);
        }
        HEARD.put(p.getUUID(), now);
        if (news != null) p.sendOverlayMessage(news.text().copy().withStyle(ChatFormatting.GOLD));
    }

    // ------------------------------------------------------------------ settled in
    private static void settle(ServerPlayer p) {
        int full = PerksConfig.SETTLED_MINUTES.get() * 60, now = p.getData(ModAttachments.SETTLED);
        int next = Math.clamp(now + (CreateCompat.machineTurningNear(p, 16) ? 2 : -2), 0, full);
        if (next != now) p.setData(ModAttachments.SETTLED, next);
    }

    /** Blocks Settled In adds to the reach of this player's machine perks. */
    public static int extraReach(ServerPlayer p) {
        if (!PerkManager.has(p, Perk.SETTLED_IN)) return 0;
        return Math.min(PerksConfig.SETTLED_BLOCKS.get(), PerksConfig.SETTLED_BLOCKS.get() * p.getData(ModAttachments.SETTLED) / (PerksConfig.SETTLED_MINUTES.get() * 60));
    }

    // ------------------------------------------------------------------ what machines ask
    private static boolean near(Level level, BlockPos pos, Perk perk, int radius) {
        if (!(level instanceof ServerLevel world)) return false;
        for (ServerPlayer p : world.players()) {
            if (p.isSpectator() || !PerkManager.has(p, perk)) continue;
            double r = radius + (perk == Perk.SECOND_HELPING ? 0 : extraReach(p));
            if (pos.distToCenterSqr(p.position()) <= r * r) return true;
        }
        return false;
    }

    /** Good Yield: sometimes one more of the first result. Never another kind of item, so filters and full slots behave as before. */
    public static List<ItemStack> yield(Level level, BlockPos pos, List<ItemStack> results) {
        if (results.isEmpty() || !near(level, pos, Perk.GOOD_YIELD, PerksConfig.YIELD_RADIUS.get())) return results;
        ItemStack main = results.getFirst();
        if (main.getCount() < main.getMaxStackSize() && level.getRandom().nextDouble() < PerksConfig.YIELD_CHANCE.get()
                && !PerksConfig.YIELD_BLACKLIST.get().contains(BuiltInRegistries.ITEM.getKey(main.getItem()).toString())) main.grow(1);
        return results;
    }

    /** Second Helping: sometimes one more of the food a furnace just finished, when it fits. */
    public static void helping(Level level, BlockPos pos, ItemStack output) {
        if (output.isEmpty() || output.getCount() >= output.getMaxStackSize() || !output.has(DataComponents.FOOD)) return;
        if (near(level, pos, Perk.SECOND_HELPING, PerksConfig.HELPING_RADIUS.get()) && level.getRandom().nextDouble() < PerksConfig.HELPING_CHANCE.get()) output.grow(1);
    }

    /** Tight Tolerances: 1, or how many times faster this machine works. */
    public static float workSpeed(Level level, BlockPos pos) {
        return near(level, pos, Perk.TIGHT_TOLERANCES, PerksConfig.TOLERANCES_RADIUS.get()) ? 1 + PerksConfig.TOLERANCES_SPEED.get().floatValue() : 1;
    }
}
