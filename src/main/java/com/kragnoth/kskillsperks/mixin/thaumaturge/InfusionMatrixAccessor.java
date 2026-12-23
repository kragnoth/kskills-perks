package com.kragnoth.kskillsperks.mixin.thaumaturge;

import com.leclowndu93150.thaumaturge.content.infusion.BlockEntityInfusionMatrix;
import com.leclowndu93150.thaumaturge.content.infusion.InfusionCraftJob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The running infusion knows its essentia cost; the crafted event doesn't. */
@Mixin(BlockEntityInfusionMatrix.class)
public interface InfusionMatrixAccessor {
    @Accessor("job")
    InfusionCraftJob kskills$job();
}
