package com.kragnoth.kskillsperks.mixin.hephaestus_tools;

import com.kragnoth.kskillsperks.xp.Activities;
import com.kragnoth.kskillsperks.xp.Activity;
import com.titammods.hephaestus_tools.tables.menu.WorkbenchMenu;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The assemble button (160) put a new tool in the output slot (5). Repairs and part swaps are other buttons. */
@Mixin(WorkbenchMenu.class)
public abstract class ToolWorkbenchMixin {
    @Inject(method = "clickMenuButton", at = @At("RETURN"))
    private void kskills$assembled(Player player, int id, CallbackInfoReturnable<Boolean> cir) {
        if (id != 160 || !cir.getReturnValue()) return;
        ItemStack tool = ((AbstractContainerMenu) (Object) this).getSlot(5).getItem();
        if (!tool.isEmpty()) Activities.report(player, Activity.TOOL_FORGED, BuiltInRegistries.ITEM.getKey(tool.getItem()));
    }
}
