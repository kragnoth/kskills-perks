package com.kragnoth.kskillsperks.mixin.neovitae;

import com.breakinblocks.neovitae.common.blockentity.TabulaVitaeBlockEntity;
import com.breakinblocks.neovitae.common.datacomponent.Binding;
import com.breakinblocks.neovitae.common.recipe.tabulavitae.TabulaVitaeRecipe;
import com.breakinblocks.neovitae.common.datacomponent.NVDataComponents;
import com.kragnoth.kskillsperks.compat.NeoVitaeActivities;
import com.kragnoth.kskillsperks.xp.Activities;
import com.kragnoth.kskillsperks.xp.Activity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The table finished a recipe with somebody's orb in it. */
@Mixin(TabulaVitaeBlockEntity.class)
public abstract class TabulaVitaeMixin {
    @Inject(method = "craftItem", at = @At("TAIL"))
    private void kskills$crafted(TabulaVitaeRecipe recipe, CallbackInfo ci) {
        var level = ((BlockEntity) (Object) this).getLevel();
        if (level == null || level.isClientSide()) return;
        Binding binding = ((TabulaVitaeBlockEntity) (Object) this).inv.getStackInSlot(6).getOrDefault(NVDataComponents.BINDING, Binding.EMPTY);
        if (!binding.isEmpty()) {
            Activities.report(NeoVitaeActivities.online(level, binding.uuid()), Activity.TABULA_CRAFT, NeoVitaeActivities.item(recipe.getOutput()), Math.max(1, recipe.getSyphon()));
        }
    }
}
