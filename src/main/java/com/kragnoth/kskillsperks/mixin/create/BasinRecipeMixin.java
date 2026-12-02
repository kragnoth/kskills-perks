package com.kragnoth.kskillsperks.mixin.create;

import com.kragnoth.kskillsperks.compat.create.CreateFlux;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.basin.BasinRecipe;
import net.minecraft.world.item.crafting.Recipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Basins roll their outputs on a simulated pass as well as the real one, so rolls inside BasinRecipe.apply are ignored
 * and the craft is counted once, at the basin, when the real apply succeeds.
 */
@Mixin(value = BasinRecipe.class, remap = false)
public class BasinRecipeMixin {
    @Inject(method = "apply(Lcom/simibubi/create/content/processing/basin/BasinBlockEntity;Lnet/minecraft/world/item/crafting/Recipe;)Z", at = @At("HEAD"))
    private static void kskills$enter(BasinBlockEntity basin, Recipe<?> recipe, CallbackInfoReturnable<Boolean> cir) {
        CreateFlux.basinEnter();
    }

    @Inject(method = "apply(Lcom/simibubi/create/content/processing/basin/BasinBlockEntity;Lnet/minecraft/world/item/crafting/Recipe;)Z", at = @At("RETURN"))
    private static void kskills$exit(BasinBlockEntity basin, Recipe<?> recipe, CallbackInfoReturnable<Boolean> cir) {
        CreateFlux.basinExit();
        if (Boolean.TRUE.equals(cir.getReturnValue())) CreateFlux.onCraft(basin.getLevel(), basin.getBlockPos(), recipe);
    }
}
