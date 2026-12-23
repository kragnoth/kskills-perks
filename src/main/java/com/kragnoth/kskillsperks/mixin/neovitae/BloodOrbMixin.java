package com.kragnoth.kskillsperks.mixin.neovitae;

import com.breakinblocks.neovitae.common.blockentity.AraVitaeTile;
import com.breakinblocks.neovitae.common.item.BloodOrbItem;
import com.breakinblocks.neovitae.common.item.OrbFluidHandler;
import com.kragnoth.kskillsperks.xp.Activities;
import com.kragnoth.kskillsperks.xp.Activity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Self-sacrifice with a Blood Orb, into the altar or into the orb. Free EV in creative mode doesn't count. */
@Mixin(BloodOrbItem.class)
public abstract class BloodOrbMixin {
    @WrapOperation(method = "use", at = @At(value = "INVOKE", target = "Lcom/breakinblocks/neovitae/common/blockentity/AraVitaeTile;addSacrificeEV(IZ)V"))
    private void kskills$toAltar(AraVitaeTile altar, int ev, boolean mob, Operation<Void> original, @Local(argsOnly = true) Player player) {
        original.call(altar, ev, mob);
        if (!player.hasInfiniteMaterials()) Activities.report(player, Activity.SELF_SACRIFICE, null, ev);
    }

    @WrapOperation(method = "use", at = @At(value = "INVOKE", target = "Lcom/breakinblocks/neovitae/common/item/OrbFluidHandler;fillInternal(Lnet/minecraft/world/item/ItemStack;Lnet/neoforged/neoforge/fluids/FluidStack;Z)I"))
    private int kskills$toOrb(ItemStack orb, FluidStack fluid, boolean execute, Operation<Integer> original, @Local(argsOnly = true) Player player) {
        int filled = original.call(orb, fluid, execute);
        if (!player.hasInfiniteMaterials()) Activities.report(player, Activity.SELF_SACRIFICE, null, filled);
        return filled;
    }
}
