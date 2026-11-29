package com.kragnoth.kskillsperks.mixin;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.FeatureSorter;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/** Lets {@link com.kragnoth.kskillsperks.worldgen.NetherBiomeSwap} swap a dimension's biome source after mods inject biomes. */
@Mixin(ChunkGenerator.class)
public interface ChunkGeneratorAccessor {
    @Mutable
    @Accessor("biomeSource")
    void kskillsperks$setBiomeSource(BiomeSource source);

    @Mutable
    @Accessor("featuresPerStep")
    void kskillsperks$setFeaturesPerStep(Supplier<List<FeatureSorter.StepFeatureData>> features);

    @Accessor("generationSettingsGetter")
    Function<Holder<Biome>, BiomeGenerationSettings> kskillsperks$getGenerationSettingsGetter();
}
