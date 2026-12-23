package com.kragnoth.kskillsperks.mixin.thaumaturge;

import com.kragnoth.kskillsperks.xp.Activities;
import com.kragnoth.kskillsperks.xp.Activity;
import com.leclowndu93150.thaumaturge.content.research.note.ItemResearchNote;
import com.leclowndu93150.thaumaturge.content.research.note.ResearchNoteData;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A finished theory was learned. */
@Mixin(ItemResearchNote.class)
public abstract class ResearchNoteMixin {
    @Inject(method = "use", at = @At(value = "INVOKE", target = "Lcom/leclowndu93150/thaumaturge/content/research/pool/AspectPoolData;incrementCompletedNotes()V"))
    private void kskills$learned(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir, @Local ResearchNoteData data) {
        Activities.report(player, Activity.THEORY_LEARNED, data.entry());
    }
}
