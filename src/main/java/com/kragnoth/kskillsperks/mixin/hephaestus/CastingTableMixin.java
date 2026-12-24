package com.kragnoth.kskillsperks.mixin.hephaestus;

import com.kragnoth.kskillsperks.xp.Activities;
import com.kragnoth.kskillsperks.xp.Activity;
import com.titammods.common.blockentities.TableBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A finished casting is handed to the player. Only results can be in that slot. */
@Mixin(TableBlockEntity.class)
public abstract class CastingTableMixin {
    @Inject(method = "interact", at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/items/ItemHandlerHelper;giveItemToPlayer(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V", ordinal = 0))
    private void kskills$taken(Player player, CallbackInfo ci) {
        ItemStack casting = ((TableBlockEntity) (Object) this).inventory.getStackInSlot(1);
        if (!casting.isEmpty()) Activities.report(player, Activity.CASTING_TAKEN, BuiltInRegistries.ITEM.getKey(casting.getItem()));
    }
}
