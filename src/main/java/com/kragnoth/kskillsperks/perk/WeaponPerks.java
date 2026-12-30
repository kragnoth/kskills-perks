package com.kragnoth.kskillsperks.perk;

import com.kragnoth.kskillsperks.KSkillsPerks;
import com.kragnoth.kskillsperks.config.PerksConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.arrow.SpectralArrow;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Melee and Ranged perks (2.0.0). */
@EventBusSubscriber(modid = KSkillsPerks.MOD_ID)
public final class WeaponPerks {
    private WeaponPerks() { }

    /** What each player has been doing lately. Lost on relog on purpose: nothing here outlives a fight. */
    private static final class State {
        long hurtAt = Long.MIN_VALUE / 2, unbrokenReady = 0, grudgeAt = 0;
        int sprintTicks = 0, stillTicks = 0, grudge = 0, grudgeTarget = -1, volley = 0, volleyTarget = -1;
        Vec3 lastPos = Vec3.ZERO;
    }

    private static final Map<UUID, State> STATES = new HashMap<>();

    private static State state(Player p) {
        return STATES.computeIfAbsent(p.getUUID(), u -> new State());
    }

    static void forget(UUID id) {
        STATES.remove(id);
    }

    /** Something a splash effect may hit: not players, not the attacker's pets or team. */
    static boolean isFoe(LivingEntity e, Player attacker) {
        return e != attacker && e.isAlive() && !(e instanceof Player) && !e.isAlliedTo(attacker)
                && !(e instanceof OwnableEntity own && own.getOwnerReference() != null);
    }

    @SubscribeEvent
    public static void onIncoming(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) return;
        var source = event.getSource();
        long now = target.level().getGameTime();
        if (target instanceof ServerPlayer victim && source.getEntity() instanceof LivingEntity by && by != victim) state(victim).hurtAt = now;

        if (!(source.getEntity() instanceof ServerPlayer attacker) || attacker == target) return;
        State s = state(attacker);
        double bonus = 0;
        if (source.getDirectEntity() == attacker) {
            if (PerkManager.has(attacker, Perk.CHARGE) && s.sprintTicks >= PerksConfig.CHARGE_TICKS.get()) {
                bonus += PerksConfig.CHARGE_BONUS.get();
                s.sprintTicks = 0;
                target.knockback(0.6, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
            }
            if (PerkManager.has(attacker, Perk.RIPOSTE) && now - s.hurtAt <= PerksConfig.RIPOSTE_TICKS.get()) {
                bonus += PerksConfig.RIPOSTE_BONUS.get();
                s.hurtAt = Long.MIN_VALUE / 2;
                attacker.level().playSound(null, attacker.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.8f, 0.8f);
            }
            if (PerkManager.has(attacker, Perk.GRUDGE)) {
                if (s.grudgeTarget != target.getId() || now - s.grudgeAt > 120) s.grudge = 0;
                bonus += Math.min(PerksConfig.GRUDGE_MAX.get(), s.grudge * PerksConfig.GRUDGE_PER_HIT.get());
                s.grudge++;
                s.grudgeTarget = target.getId();
                s.grudgeAt = now;
            }
        } else if (source.getDirectEntity() instanceof Projectile) {
            if (PerkManager.has(attacker, Perk.HIGH_GROUND) && attacker.getY() - target.getY() >= PerksConfig.HIGH_GROUND_BLOCKS.get()) {
                bonus += PerksConfig.HIGH_GROUND_BONUS.get();
            }
            if (PerkManager.has(attacker, Perk.STILLNESS) && s.stillTicks >= PerksConfig.STILL_TICKS.get()) bonus += PerksConfig.STILL_BONUS.get();
            if (PerkManager.has(attacker, Perk.THREEFOLD)) {
                // Every pellet of a blast counts as a hit; the bonus is for the pellets that were a third one
                int pellets = CombatEvents.pellets(source);
                int hits = (s.volleyTarget == target.getId() ? s.volley : 0) + pellets;
                s.volley = hits % 3;
                s.volleyTarget = target.getId();
                if (hits >= 3) {
                    bonus += PerksConfig.THREEFOLD_BONUS.get() * (hits / 3) / pellets;
                    ((ServerLevel) target.level()).sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(0.6), target.getZ(), 12, 0.3, 0.3, 0.3, 0.2);
                }
            }
        }
        if (bonus > 0) event.setAmount((float) (event.getAmount() * (1 + bonus)));
    }

    /** Unbroken: after armor, one hit that would take more than half your health is halved. */
    @SubscribeEvent
    public static void onDamagePre(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !PerkManager.has(p, Perk.UNBROKEN)) return;
        if (event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        State s = state(p);
        long now = p.level().getGameTime();
        if (now < s.unbrokenReady || event.getNewDamage() <= p.getMaxHealth() / 2) return;
        s.unbrokenReady = now + PerksConfig.UNBROKEN_COOLDOWN.get() * 20L;
        event.setNewDamage(event.getNewDamage() / 2);
        p.level().playSound(null, p.blockPosition(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.PLAYERS, 1f, 0.7f);
    }

    @SubscribeEvent
    public static void onDamagePost(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide() || event.getInflictedDamage() <= 0) return;
        var source = event.getSource();
        if (!(source.getEntity() instanceof ServerPlayer attacker) || attacker == target || !(source.getDirectEntity() instanceof Projectile shot)) return;
        if (PerkManager.has(attacker, Perk.PIN)) {
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, PerksConfig.PIN_TICKS.get(), 1), attacker);
        }
        // Recover: plain and spectral arrows that could have been picked up; never tridents, Infinity or piercing shots.
        if ((shot instanceof Arrow || shot instanceof SpectralArrow) && shot instanceof AbstractArrow arrow && arrow.pickup == AbstractArrow.Pickup.ALLOWED
                && arrow.getPierceLevel() == 0 && PerkManager.has(attacker, Perk.RECOVER)
                && attacker.getRandom().nextDouble() < PerksConfig.RECOVER_CHANCE.get()) {
            attacker.getInventory().placeItemBackInInventory(arrow.getPickupItemStackOrigin().copyWithCount(1));
        }
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !PerkManager.has(p, Perk.SHOCKWAVE) || p.isShiftKeyDown()) return;
        double fell = event.getDistance();
        if (fell < PerksConfig.SHOCKWAVE_FALL.get()) return;
        ServerLevel level = p.level();
        float damage = (float) Math.min(PerksConfig.SHOCKWAVE_MAX_DAMAGE.get(), 2 + fell);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(PerksConfig.SHOCKWAVE_RADIUS.get(), 1.5, PerksConfig.SHOCKWAVE_RADIUS.get()), e -> isFoe(e, p))) {
            e.hurtServer(level, level.damageSources().mobAttack(p), damage);
            e.knockback(1.0, p.getX() - e.getX(), p.getZ() - e.getZ());
        }
        level.sendParticles(ParticleTypes.EXPLOSION, p.getX(), p.getY() + 0.2, p.getZ(), 4, 1.2, 0.1, 1.2, 0);
        level.playSound(null, p.blockPosition(), SoundEvents.MACE_SMASH_GROUND, SoundSource.PLAYERS, 1f, 1f);
        event.setDamageMultiplier(event.getDamageMultiplier() * 0.5f);
    }

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        State s = state(p);
        s.sprintTicks = p.isSprinting() ? s.sprintTicks + 1 : 0;
        Vec3 pos = p.position();
        s.stillTicks = pos.distanceToSqr(s.lastPos) < 1.0e-4 ? s.stillTicks + 1 : 0;
        s.lastPos = pos;
    }
}
