package com.kragnoth.kskillsperks.worldgen;

import com.google.common.base.Suppliers;
import com.kragnoth.kskillsperks.KSkillsPerks;
import com.kragnoth.kskillsperks.config.PerksConfig;
import com.kragnoth.kskillsperks.mixin.ChunkGeneratorAccessor;
import com.kragnoth.kskillsperks.mixin.MultiNoiseBiomeSourceAccessor;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.FeatureSorter;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.LevelStem;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Replaces biomes in the Nether's biome source after other mods have injected theirs (Incision adds its Eroded Yard
 * at ServerAboutToStart, which Biome Replacer runs too early to catch). Config: worldgen.nether_biome_swaps,
 * entries "from=to". The replaced biome keeps its climate slot, so the layout is unchanged; only new chunks see it.
 */
public final class NetherBiomeSwap {
    private NetherBiomeSwap() { }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, NetherBiomeSwap::onServerAboutToStart);
    }

    static void onServerAboutToStart(ServerAboutToStartEvent event) {
        MinecraftServer server = event.getServer();
        Registry<Biome> biomes = server.registryAccess().registryOrThrow(Registries.BIOME);
        Map<ResourceKey<Biome>, Holder<Biome>> swaps = new HashMap<>();
        for (String entry : PerksConfig.NETHER_BIOME_SWAPS.get()) {
            String[] parts = entry.split("=", 2);
            ResourceLocation from = parts.length == 2 ? ResourceLocation.tryParse(parts[0].trim()) : null;
            ResourceLocation to = parts.length == 2 ? ResourceLocation.tryParse(parts[1].trim()) : null;
            if (from == null || to == null) {
                KSkillsPerks.LOGGER.warn("worldgen.nether_biome_swaps: ignoring bad entry '{}' (want from=to)", entry);
                continue;
            }
            ResourceKey<Biome> toKey = ResourceKey.create(Registries.BIOME, to);
            biomes.getHolder(toKey).ifPresentOrElse(
                    h -> swaps.put(ResourceKey.create(Registries.BIOME, from), h),
                    () -> KSkillsPerks.LOGGER.warn("worldgen.nether_biome_swaps: unknown biome {}", to));
        }
        if (swaps.isEmpty()) return;

        LevelStem nether = server.registryAccess().registryOrThrow(Registries.LEVEL_STEM).get(LevelStem.NETHER);
        if (nether == null) return;
        ChunkGenerator generator = nether.generator();
        if (!(generator.getBiomeSource() instanceof MultiNoiseBiomeSource source)) return;

        List<Pair<Climate.ParameterPoint, Holder<Biome>>> points = new ArrayList<>();
        int changed = 0;
        for (Pair<Climate.ParameterPoint, Holder<Biome>> p : ((MultiNoiseBiomeSourceAccessor) source).kskillsperks$parameters().values()) {
            Holder<Biome> to = p.getSecond().unwrapKey().map(swaps::get).orElse(null);
            if (to != null) {
                points.add(Pair.of(p.getFirst(), to));
                changed++;
            } else {
                points.add(p);
            }
        }
        if (changed == 0) return;

        MultiNoiseBiomeSource replaced = MultiNoiseBiomeSource.createFromList(new Climate.ParameterList<>(points));
        ChunkGeneratorAccessor access = (ChunkGeneratorAccessor) generator;
        Function<Holder<Biome>, BiomeGenerationSettings> settings = access.kskillsperks$getGenerationSettingsGetter();
        access.kskillsperks$setBiomeSource(replaced);
        access.kskillsperks$setFeaturesPerStep(Suppliers.memoize(() -> FeatureSorter.buildFeaturesPerStep(
                List.copyOf(replaced.possibleBiomes()), h -> settings.apply(h).features(), true)));
        KSkillsPerks.LOGGER.info("Nether biome swaps: replaced {} climate point(s) ({})", changed, swaps.keySet());
    }
}
