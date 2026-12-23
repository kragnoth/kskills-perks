package com.kragnoth.kskillsperks.perk;

import com.kragnoth.kskillsperks.KSkillsPerks;
import com.kragnoth.kskillsperks.compat.NeoVitaeCompat;
import com.kragnoth.kskillsperks.compat.ThaumaturgeCompat;
import com.kragnoth.kskillsperks.config.PerksConfig;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Blood and Thaumaturgy perks (2.0.0). */
@EventBusSubscriber(modid = KSkillsPerks.MOD_ID)
public final class OccultPerks {
    private OccultPerks() { }

    private static final Map<UUID, Long> HEART_READY = new HashMap<>();
    /** Warp effects Clear Head shakes off. */
    private static final Set<Identifier> WARPED = Set.of(Identifier.parse("thaumaturge:blurred_vision"),
            Identifier.parse("thaumaturge:unnatural_hunger"), Identifier.parse("thaumaturge:death_gaze"));

    static void forget(UUID id) {
        HEART_READY.remove(id);
    }

    @SubscribeEvent
    public static void onIncoming(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) return;
        var source = event.getSource();
        if (target instanceof ServerPlayer p && source.is(Tags.DamageTypes.IS_MAGIC) && PerkManager.has(p, Perk.GROUNDING)) {
            event.setAmount((float) (event.getAmount() * (1 - PerksConfig.GROUNDING_REDUCTION.get())));
        }
        if (!(source.getEntity() instanceof ServerPlayer attacker) || attacker == target) return;
        if (source.getDirectEntity() != attacker && !(source.getDirectEntity() instanceof Projectile)) return;
        double bonus = 0;
        if (attacker.getHealth() < attacker.getMaxHealth() * PerksConfig.DEBT_BELOW.get() && PerkManager.has(attacker, Perk.DEBT)) {
            bonus += PerksConfig.DEBT_BONUS.get();
        }
        if (attacker.getHealth() >= attacker.getMaxHealth() && PerkManager.has(attacker, Perk.TOLL)) {
            bonus += PerksConfig.TOLL_BONUS.get();
            attacker.setHealth(Math.max(1f, attacker.getHealth() - PerksConfig.TOLL_COST.get().floatValue()));
        }
        if (bonus > 0) event.setAmount((float) (event.getAmount() * (1 + bonus)));
    }

    @SubscribeEvent
    public static void onDamagePost(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || event.getHealthDamage() <= 0) return;
        if (PerkManager.has(p, Perk.OPEN_VEIN)) {
            NeoVitaeCompat.addEV(p, (int) (event.getHealthDamage() * PerksConfig.OPEN_VEIN_EV.get()), PerksConfig.OPEN_VEIN_CAP.get());
        }
        if (p.isAlive() && p.getHealth() < p.getMaxHealth() * PerksConfig.SECOND_HEART_BELOW.get() && PerkManager.has(p, Perk.SECOND_HEART)) {
            long now = p.level().getGameTime();
            if (now >= HEART_READY.getOrDefault(p.getUUID(), 0L)) {
                HEART_READY.put(p.getUUID(), now + PerksConfig.SECOND_HEART_COOLDOWN.get() * 20L);
                TradePerks.effect(p, MobEffects.REGENERATION, 160, 1);
                p.level().playSound(null, p.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1f, 1.2f);
            }
        }
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity dying = event.getEntity();
        if (dying.level().isClientSide() || dying instanceof Player || !(event.getSource().getEntity() instanceof ServerPlayer killer)) return;
        if (PerkManager.has(killer, Perk.GLEANER)) NeoVitaeCompat.addRawSpiritus(killer, PerksConfig.GLEANER_SPIRITUS.get());
        if (PerkManager.has(killer, Perk.WELLSPRING)) ThaumaturgeCompat.addVis(killer.level(), dying.blockPosition(), PerksConfig.WELLSPRING_VIS.get().floatValue());
    }

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.isSpectator()) return;
        int t = p.tickCount;
        if (t % 20 == 0 && PerkManager.has(p, Perk.CLEAR_HEAD)) {
            for (var e : List.copyOf(p.getActiveEffects())) {
                if (e.getEffect().unwrapKey().filter(k -> WARPED.contains(k.identifier())).isPresent()) p.removeEffect(e.getEffect());
            }
        }
        if (t % 100 == 0 && PerkManager.has(p, Perk.SCRUBBER)) ThaumaturgeCompat.drainFlux(p.level(), p.blockPosition(), PerksConfig.SCRUBBER_FLUX.get().floatValue());
        if (t % 60 == 0 && PerkManager.has(p, Perk.LEYBORN) && ThaumaturgeCompat.visShare(p.level(), p.blockPosition()) >= PerksConfig.LEYBORN_VIS.get()) {
            TradePerks.effect(p, MobEffects.REGENERATION, 80, 0);
            TradePerks.effect(p, MobEffects.SPEED, 80, 0);
        }
    }
}
