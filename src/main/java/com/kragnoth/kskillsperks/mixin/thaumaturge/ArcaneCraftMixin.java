package com.kragnoth.kskillsperks.mixin.thaumaturge;

import com.kragnoth.kskillsperks.xp.Activities;
import com.kragnoth.kskillsperks.xp.Activity;
import com.leclowndu93150.thaumaturge.api.recipe.ArcaneCraftingTransaction;
import com.leclowndu93150.thaumaturge.api.recipe.ArcaneWorkbenchContext;
import com.leclowndu93150.thaumaturge.api.recipe.IArcaneCraftingInput;
import com.leclowndu93150.thaumaturge.api.recipe.IArcaneCraftingStore;
import com.leclowndu93150.thaumaturge.content.workbench.ArcaneCraftingTransactions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.transfer.transaction.RootCommitJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Arcane workbench: pays once the whole craft is final, because it can still be rolled back here. */
@Mixin(ArcaneCraftingTransactions.class)
public abstract class ArcaneCraftMixin {
    @Inject(method = "craft", at = @At("RETURN"))
    private void kskills$crafted(ArcaneWorkbenchContext context, ServerPlayer player, IArcaneCraftingInput input, IArcaneCraftingStore store,
                                 TransactionContext transaction, CallbackInfoReturnable<ArcaneCraftingTransaction.Result> cir) {
        var result = cir.getReturnValue();
        if (result == null || !result.successful()) return;
        var id = BuiltInRegistries.ITEM.getKey(result.output().getItem());
        int vis = result.cost() == null ? 1 : Math.max(1, result.cost().auraVis());
        new RootCommitJournal(() -> Activities.report(player, Activity.ARCANE_CRAFT, id, vis)).updateSnapshots(transaction);
    }
}
