package com.kragnoth.kskillsperks.compat;

import com.kragnoth.kskillsperks.perk.HomePerks;
import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.fml.ModList;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** Create, when it is installed. */
public final class CreateCompat {
    private CreateCompat() { }

    private static final boolean LOADED = ModList.get().isLoaded("create");

    public static boolean machineTurningNear(ServerPlayer p, int radius) {
        return LOADED && Impl.machineTurningNear(p, radius);
    }

    /** Networks that are overstressed or have less than 1 - warnAt left, and millstones stopped by a full output; the nearest machine of each. */
    public static List<HomePerks.Trouble> troubleNear(ServerPlayer p, int radius, double warnAt) {
        return LOADED ? Impl.troubleNear(p, radius, warnAt) : List.of();
    }

    /** Create's classes are only touched from here. */
    private static final class Impl {
        static List<HomePerks.Trouble> troubleNear(ServerPlayer p, int radius, double warnAt) {
            Map<KineticNetwork, KineticBlockEntity> networks = new IdentityHashMap<>();
            List<HomePerks.Trouble> out = new ArrayList<>();
            BlockPos at = p.blockPosition();
            for (int cx = (at.getX() - radius) >> 4; cx <= (at.getX() + radius) >> 4; cx++) {
                for (int cz = (at.getZ() - radius) >> 4; cz <= (at.getZ() + radius) >> 4; cz++) {
                    LevelChunk chunk = p.level().getChunkSource().getChunkNow(cx, cz);
                    if (chunk == null) continue;
                    for (var be : chunk.getBlockEntities().values()) {
                        if (!(be instanceof KineticBlockEntity machine) || be.getBlockPos().distSqr(at) > (double) radius * radius) continue;
                        if (machine.hasNetwork()) networks.merge(machine.getOrCreateNetwork(), machine,
                                (a, b) -> a.getBlockPos().distSqr(at) <= b.getBlockPos().distSqr(at) ? a : b);
                        if (be instanceof MillstoneBlockEntity mill && mill.getSpeed() != 0 && full(mill)) {
                            out.add(new HomePerks.Trouble(be.getBlockPos(), be.getBlockPos(), Component.translatable("kskills_perks.hum.full", name(machine), blocks(machine, at))));
                        }
                    }
                }
            }
            networks.forEach((network, machine) -> {
                float stress = network.calculateStress(), capacity = network.calculateCapacity();
                if (stress <= 0 || !IRotate.StressImpact.isEnabled()) return;
                boolean over = stress > capacity;
                if (!over && stress < capacity * warnAt) return;
                Component text = over ? Component.translatable("kskills_perks.hum.overstressed", name(machine), blocks(machine, at))
                        : Component.translatable("kskills_perks.hum.nearly", Math.round(100 * stress / capacity), name(machine), blocks(machine, at));
                out.add(new HomePerks.Trouble(List.of(machine.network, over), machine.getBlockPos(), text));
            });
            return out;
        }

        private static boolean full(MillstoneBlockEntity mill) {
            for (int i = 0; i < mill.outputInv.size(); i++) if (mill.outputInv.getAmountAsInt(i) >= 64) return true;
            return false;
        }

        private static Component name(KineticBlockEntity machine) {
            return machine.getBlockState().getBlock().getName();
        }

        private static int blocks(KineticBlockEntity machine, BlockPos from) {
            return (int) Math.round(Math.sqrt(machine.getBlockPos().distSqr(from)));
        }

        static boolean machineTurningNear(ServerPlayer p, int radius) {
            BlockPos at = p.blockPosition();
            for (int cx = (at.getX() - radius) >> 4; cx <= (at.getX() + radius) >> 4; cx++) {
                for (int cz = (at.getZ() - radius) >> 4; cz <= (at.getZ() + radius) >> 4; cz++) {
                    LevelChunk chunk = p.level().getChunkSource().getChunkNow(cx, cz);
                    if (chunk == null) continue;
                    for (var be : chunk.getBlockEntities().values()) {
                        if (be instanceof KineticBlockEntity machine && machine.getSpeed() != 0
                                && be.getBlockPos().distSqr(at) <= (double) radius * radius) return true;
                    }
                }
            }
            return false;
        }
    }
}
