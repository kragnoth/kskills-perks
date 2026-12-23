package com.kragnoth.kskillsperks.compat;

import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.fml.ModList;

/** Thaumaturge's aura, when it is installed. */
public final class ThaumaturgeCompat {
    private ThaumaturgeCompat() { }

    private static final boolean LOADED = ModList.get().isLoaded("thaumaturge");

    public static void addVis(ServerLevel level, BlockPos pos, float amount) {
        if (LOADED && amount > 0) Impl.addVis(level, pos, amount);
    }

    public static void drainFlux(ServerLevel level, BlockPos pos, float amount) {
        if (LOADED && amount > 0) Impl.drainFlux(level, pos, amount);
    }

    /** Vis in the chunk as a share of what is normal there; 0 without Thaumaturge or without an aura. */
    public static double visShare(ServerLevel level, BlockPos pos) {
        return LOADED ? Impl.visShare(level, pos) : 0;
    }

    /** Thaumaturge's classes are only touched from here. */
    private static final class Impl {
        static void addVis(ServerLevel level, BlockPos pos, float amount) {
            if (AuraHelper.canAcceptVis(level, pos, amount)) AuraHelper.addVis(level, pos, amount);
        }

        static void drainFlux(ServerLevel level, BlockPos pos, float amount) {
            AuraHelper.drainFlux(level, pos, amount, false);
        }

        static double visShare(ServerLevel level, BlockPos pos) {
            int base = AuraHelper.getAuraBase(level, pos);
            return base <= 0 ? 0 : AuraHelper.getVis(level, pos) / base;
        }
    }
}
