package com.kragnoth.kskillsperks.mixin.neovitae;

import com.breakinblocks.neovitae.common.block.AraVitaeBlock;
import com.breakinblocks.neovitae.common.blockentity.AraVitaeTile;
import com.kragnoth.kskillsperks.compat.NeoVitaeActivities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Remembers who put an item on the altar. */
@Mixin(AraVitaeBlock.class)
public abstract class AltarBlockMixin {
    @Inject(method = "useItemOn", at = @At("RETURN"))
    private void kskills$offered(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit,
                                 CallbackInfoReturnable<InteractionResult> cir) {
        if (!level.isClientSide() && cir.getReturnValue() == InteractionResult.SUCCESS && level.getBlockEntity(pos) instanceof AraVitaeTile altar) {
            NeoVitaeActivities.offered(player, level, pos, !altar.inv.getStackInSlot(0).isEmpty());
        }
    }
}
