package com.kragnoth.kskillsperks.mixin.hephaestus_tools;

import com.kragnoth.kskillsperks.xp.Activities;
import com.kragnoth.kskillsperks.xp.Activity;
import com.titammods.hephaestus_tools.tables.menu.ArsenalTableMenu;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** At this table the tool is made at the moment it is taken out. Repairs go the same way and don't count. */
@Mixin(ArsenalTableMenu.class)
public abstract class ArsenalTableMixin {
    @Shadow
    public abstract boolean isRepair();

    @Inject(method = "beforeClick", at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/items/ItemStackHandler;setStackInSlot(ILnet/minecraft/world/item/ItemStack;)V", shift = At.Shift.AFTER))
    private void kskills$assembled(int slot, int button, ContainerInput type, Player player, CallbackInfoReturnable<Boolean> cir) {
        ItemStack tool = ((AbstractContainerMenu) (Object) this).getSlot(5).getItem();
        if (!isRepair() && !tool.isEmpty()) Activities.report(player, Activity.TOOL_FORGED, BuiltInRegistries.ITEM.getKey(tool.getItem()));
    }
}
