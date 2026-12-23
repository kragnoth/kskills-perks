package com.kragnoth.kskillsperks.compat;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.fml.ModList;

/** Create, when it is installed. */
public final class CreateCompat {
    private CreateCompat() { }

    private static final boolean LOADED = ModList.get().isLoaded("create");

    public static boolean machineTurningNear(ServerPlayer p, int radius) {
        return LOADED && Impl.machineTurningNear(p, radius);
    }

    /** Create's classes are only touched from here. */
    private static final class Impl {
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
