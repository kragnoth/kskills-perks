package com.kragnoth.kskillsperks.mixin.neovitae;

import com.breakinblocks.neovitae.common.blockentity.DungeonSealBlockEntity;
import com.breakinblocks.neovitae.common.item.dungeon.ItemDungeonKey;
import com.kragnoth.kskillsperks.xp.Activities;
import com.kragnoth.kskillsperks.xp.Activity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A dungeon room was opened with a key. */
@Mixin(DungeonSealBlockEntity.class)
public abstract class DungeonSealMixin {
    @Inject(method = "requestRoomFromControllerWithKey", at = @At("RETURN"))
    private void kskills$opened(Player player, ItemDungeonKey key, CallbackInfoReturnable<DungeonSealBlockEntity.SealResult> cir) {
        if (cir.getReturnValue() == DungeonSealBlockEntity.SealResult.OPENED) Activities.report(player, Activity.DUNGEON_ROOM, null);
    }
}
