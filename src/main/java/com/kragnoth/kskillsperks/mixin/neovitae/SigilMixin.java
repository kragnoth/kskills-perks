package com.kragnoth.kskillsperks.mixin.neovitae;

import com.breakinblocks.neovitae.api.soul.AnimaTicket;
import com.breakinblocks.neovitae.api.soul.SyphonResult;
import com.breakinblocks.neovitae.common.datacomponent.Anima;
import com.breakinblocks.neovitae.common.item.sigil.SigilItem;
import com.kragnoth.kskillsperks.xp.Activities;
import com.kragnoth.kskillsperks.xp.Activity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A sigil was used by hand and its EV was paid; passive upkeep doesn't count. */
@Mixin(SigilItem.class)
public abstract class SigilMixin {
    @WrapOperation(
            method = {"use(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/InteractionResult;",
                    "useOnBlock", "interactLivingEntity"},
            at = @At(value = "INVOKE", target = "Lcom/breakinblocks/neovitae/common/datacomponent/Anima;syphonAndDamage(Lnet/minecraft/world/entity/player/Player;Lcom/breakinblocks/neovitae/api/soul/AnimaTicket;)Lcom/breakinblocks/neovitae/api/soul/SyphonResult;"))
    private SyphonResult kskills$used(Anima network, Player player, AnimaTicket ticket, Operation<SyphonResult> original) {
        SyphonResult result = original.call(network, player, ticket);
        if (result.success()) Activities.report(player, Activity.SIGIL_USED, BuiltInRegistries.ITEM.getKey((Item) (Object) this), result.amount());
        return result;
    }
}
