package com.kragnoth.kskillsperks.visions;

import com.kragnoth.kskillsperks.KSkillsPerks;
import com.kragnoth.kskillsperks.config.PerksConfig;
import com.kragnoth.kskillsperks.perk.ModAttachments;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.lang.reflect.Method;
import java.util.UUID;

/**
 * Corruption visions (1.5.0): Thaumaturge and NeoVitae progression changes what a player sees through Wasteland Vision.
 * Every few seconds each player's levels are read and, past a threshold, the player is locked into that mod's vision
 * (Wasteland Vision's per-player lock); below the lower "off" threshold the lock is lifted and the vision switches off.
 *   thaumic: Thaumaturge warp (permanent + normal + temporary), + flux_boost x the flux saturation of the player's chunk
 *            once their own warp is at least flux_min_warp (chunk flux never triggers it alone)
 *   vitae:   NeoVitae soul network LP
 * Both on: the one further past its threshold wins (the current one keeps it unless the other leads by 20%).
 * A lock this mod didn't set (an op's /wastelandvision lock or release) is never touched.
 * Everything is reflection: Thaumaturge, NeoVitae and Wasteland Vision are all optional. [corruption_visions], off by default.
 */
public final class CorruptionVisions {
    private CorruptionVisions() { }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(CorruptionVisions::onTick);
    }

    private static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        try {
            if (!PerksConfig.CV_ENABLED.get() || sp.tickCount % Math.max(20, PerksConfig.CV_INTERVAL.get()) != 0) return;
        } catch (IllegalStateException e) {
            return;
        }
        if (!Wv.resolve()) return;
        try {
            update(sp);
        } catch (Throwable t) {
            KSkillsPerks.LOGGER.debug("Corruption visions failed for {}", sp.getGameProfile().getName(), t);
        }
    }

    /** Current levels as fractions of their "on" thresholds (>= 1 means past it). */
    public static double thaumicRatio(ServerPlayer sp) {
        double on = PerksConfig.CV_THAUMIC_ON.get();
        return on <= 0 ? 0 : thaumicLevel(sp) / on;
    }

    public static double thaumicLevel(ServerPlayer sp) {
        if (!Thaum.resolve()) return 0;
        double warp = Thaum.warp(sp);
        if (warp <= 0 || warp < PerksConfig.CV_FLUX_MIN_WARP.get()) return warp;     // flux alone never triggers it
        double sat = Math.min(2.0, Thaum.fluxSaturation(sp.level(), sp.blockPosition()));
        return warp + PerksConfig.CV_FLUX_BOOST.get() * sat;
    }

    public static double vitaeLevel(ServerPlayer sp) {
        return Vitae.resolve() ? Vitae.lp(sp.getUUID()) : 0;
    }

    private static void update(ServerPlayer sp) throws Exception {
        String auto = sp.getData(ModAttachments.AUTO_VISION);
        String lock = Wv.getLock(sp);
        if (lock != null && !lock.isEmpty() && !lock.equals(auto)) return;      // someone else's lock (or released)
        if (lock != null && lock.isEmpty() && !auto.isEmpty()) {                // lifted by someone else: forget ours
            sp.setData(ModAttachments.AUTO_VISION, "");
            auto = "";
        }
        String thaumV = PerksConfig.CV_THAUMIC_VISION.get(), vitaeV = PerksConfig.CV_VITAE_VISION.get();
        double t = thaumicLevel(sp), v = vitaeLevel(sp);
        double tOn = PerksConfig.CV_THAUMIC_ON.get(), tOff = PerksConfig.CV_THAUMIC_OFF.get();
        double vOn = PerksConfig.CV_VITAE_ON.get(), vOff = PerksConfig.CV_VITAE_OFF.get();
        boolean thaum = !thaumV.isEmpty() && tOn > 0 && t >= (auto.equals(thaumV) ? tOff : tOn);
        boolean vitae = !vitaeV.isEmpty() && vOn > 0 && v >= (auto.equals(vitaeV) ? vOff : vOn);
        String want = "";
        if (thaum && vitae) {
            double rt = t / tOn, rv = v / vOn;
            if (auto.equals(thaumV)) want = rv > rt * 1.2 ? vitaeV : thaumV;
            else if (auto.equals(vitaeV)) want = rt > rv * 1.2 ? thaumV : vitaeV;
            else want = rt >= rv ? thaumV : vitaeV;
        } else if (thaum) want = thaumV;
        else if (vitae) want = vitaeV;
        if (want.equals(auto)) return;
        Wv.lock(sp, want);
        sp.setData(ModAttachments.AUTO_VISION, want);
        KSkillsPerks.LOGGER.debug("Corruption vision for {}: '{}' -> '{}' (thaumic {}, vitae {})",
                sp.getGameProfile().getName(), auto, want, t, v);
    }

    // ---------------------------------------------------------------- soft links

    private static final class Wv {
        static boolean done, ok;
        static Method getLock, lock;

        static boolean resolve() {
            if (done) return ok;
            done = true;
            if (!ModList.get().isLoaded("wastelandvision")) return false;
            try {
                Class<?> c = Class.forName("com.kragnoth.wastelandvision.net.VisionServer");
                lock = c.getMethod("lock", ServerPlayer.class, String.class);
                try { getLock = c.getMethod("getLock", ServerPlayer.class); } catch (NoSuchMethodException e) { getLock = null; }
                ok = true;
            } catch (Throwable t) {
                KSkillsPerks.LOGGER.warn("Corruption visions: Wasteland Vision API not found ({})", t.toString());
            }
            return ok;
        }

        /** null if this Wasteland Vision is older than 0.24.5 (then only our own locks are assumed). */
        static String getLock(ServerPlayer sp) throws Exception {
            return getLock == null ? null : (String) getLock.invoke(null, sp);
        }

        static void lock(ServerPlayer sp, String vision) throws Exception {
            lock.invoke(null, sp, vision);
        }
    }

    private static final class Thaum {
        static boolean done, ok;
        static Method actual, getWarp, get, flux;
        static Object temporary;

        static boolean resolve() {
            if (done) return ok;
            done = true;
            if (!ModList.get().isLoaded("thaumaturge")) return false;
            try {
                Class<?> wh = Class.forName("com.leclowndu93150.thaumaturge.api.warp.WarpHelper");
                actual = wh.getMethod("getActualWarp", Player.class);
                getWarp = wh.getMethod("getWarp", Player.class);
                Class<?> type = Class.forName("com.leclowndu93150.thaumaturge.api.warp.WarpType");
                for (Object o : type.getEnumConstants()) if (((Enum<?>) o).name().equals("TEMPORARY")) temporary = o;
                get = Class.forName("com.leclowndu93150.thaumaturge.api.warp.IPlayerWarp").getMethod("get", type);
                flux = Class.forName("com.leclowndu93150.thaumaturge.api.aura.AuraHelper")
                        .getMethod("getFluxSaturation", Level.class, BlockPos.class);
                ok = true;
            } catch (Throwable t) {
                KSkillsPerks.LOGGER.warn("Corruption visions: Thaumaturge API not found ({})", t.toString());
            }
            return ok;
        }

        static double warp(Player p) {
            try {
                int w = (Integer) actual.invoke(null, p);
                if (temporary != null) w += (Integer) get.invoke(getWarp.invoke(null, p), temporary);
                return w;
            } catch (Throwable t) {
                return 0;
            }
        }

        static double fluxSaturation(Level level, BlockPos pos) {
            try {
                return ((Number) flux.invoke(null, level, pos)).doubleValue();
            } catch (Throwable t) {
                return 0;
            }
        }
    }

    private static final class Vitae {
        static boolean done, ok;
        static Method getInstance, getAnima, currentEV;

        static boolean resolve() {
            if (done) return ok;
            done = true;
            if (!ModList.get().isLoaded("neovitae")) return false;
            try {
                getInstance = Class.forName("com.breakinblocks.neovitae.api.NeoVitaeAPI").getMethod("getInstance");
                getAnima = Class.forName("com.breakinblocks.neovitae.api.INeoVitaeAPI").getMethod("getAnima", UUID.class);
                currentEV = Class.forName("com.breakinblocks.neovitae.api.soul.IAnima").getMethod("getCurrentEV");
                ok = true;
            } catch (Throwable t) {
                KSkillsPerks.LOGGER.warn("Corruption visions: NeoVitae API not found ({})", t.toString());
            }
            return ok;
        }

        static double lp(UUID id) {
            try {
                Object anima = getAnima.invoke(getInstance.invoke(null), id);
                return anima == null ? 0 : ((Number) currentEV.invoke(anima)).doubleValue();
            } catch (Throwable t) {
                return 0;
            }
        }
    }
}
