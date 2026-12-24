package com.kragnoth.kskillsperks.xp;

import com.kragnoth.kskillsperks.KSkillsPerks;
import com.kragnoth.kskillsperks.perk.ModAttachments;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.LongStream;

/** Where a player has been. Saved with the player, so everything pays once only. */
public final class Discoveries {
    private static final Codec<LongOpenHashSet> AREAS = Codec.LONG_STREAM.xmap(s -> new LongOpenHashSet(s.toArray()), set -> LongStream.of(set.toLongArray()));
    public static final MapCodec<Discoveries> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.STRING.listOf().optionalFieldOf("known", List.of()).forGetter(d -> List.copyOf(d.known)),
            Codec.unboundedMap(Codec.STRING, AREAS).optionalFieldOf("areas", Map.of()).forGetter(d -> d.areas)
    ).apply(i, Discoveries::new));

    /** "biome/id", "dimension/id", "structure/id" and, for one building, "structure/id@dimension@chunk". */
    private final Set<String> known;
    /** dimension -> visited squares of 64x64 blocks */
    private final Map<String, LongOpenHashSet> areas;

    public Discoveries() {
        this(List.of(), Map.of());
    }

    private Discoveries(List<String> known, Map<String, LongOpenHashSet> areas) {
        this.known = new HashSet<>(known);
        this.areas = new HashMap<>(areas);
    }

    /** Looks around: called once a second for everyone who plays in survival. */
    public static void look(ServerPlayer p) {
        ServerLevel level = p.level();
        BlockPos at = p.blockPosition();
        if (!level.isLoaded(at)) return;
        Discoveries d = p.getData(ModAttachments.DISCOVERIES);
        String dimension = level.dimension().identifier().toString();
        if (d.known.add("dimension/" + dimension)) Activities.report(p, Activity.DIMENSION_DISCOVERED, dimension);
        if (d.areas.computeIfAbsent(dimension, k -> new LongOpenHashSet()).add(ChunkPos.pack(at.getX() >> 6, at.getZ() >> 6))) {
            Activities.report(p, Activity.AREA_EXPLORED, dimension);
        }
        level.getBiome(at).unwrapKey().map(k -> k.identifier().toString()).ifPresent(biome -> {
            if (d.known.add("biome/" + biome)) Activities.report(p, Activity.BIOME_DISCOVERED, biome);
        });
        var manager = level.structureManager();
        var here = manager.getAllStructuresAt(at);
        if (here.isEmpty()) return;
        var ids = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        for (var structure : here.keySet()) {
            var start = manager.getStructureWithPieceAt(at, structure); // really inside, not just in the same chunk
            if (!start.isValid()) continue;
            String id = String.valueOf(ids.getKey(structure));
            if (!d.known.add("structure/" + id + "@" + dimension + "@" + start.getChunkPos().pack())) continue;
            Activities.report(p, Activity.STRUCTURE_DISCOVERED, id, d.known.add("structure/" + id) ? 1 : 0.3);
        }
    }

    @EventBusSubscriber(modid = KSkillsPerks.MOD_ID)
    public static final class Events {
        private Events() { }

        @SubscribeEvent
        public static void onTick(PlayerTickEvent.Post event) {
            if (event.getEntity() instanceof ServerPlayer p && p.tickCount % 20 == 7 && p.isAlive() && !p.isSpectator() && !p.hasInfiniteMaterials()) look(p);
        }
    }
}
