package com.kragnoth.kskillsperks.mixin.create;

import com.kragnoth.kskillsperks.compat.create.CreateFlux;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/** Every Create processing machine (directly or through RecipeApplier) rolls its outputs here: one call = one craft. */
@Mixin(value = ProcessingRecipe.class, remap = false)
public class ProcessingRecipeMixin {
    @Inject(method = "rollResults(Ljava/util/List;Lnet/minecraft/util/RandomSource;)Ljava/util/List;", at = @At("HEAD"))
    private void kskills$roll(List<ProcessingOutput> outputs, RandomSource random, CallbackInfoReturnable<List<ItemStack>> cir) {
        CreateFlux.onRoll(this);
    }
}
