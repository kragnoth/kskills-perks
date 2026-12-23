package com.kragnoth.kskillsperks.mixin.thaumaturge;

import com.kragnoth.kskillsperks.xp.Activities;
import com.kragnoth.kskillsperks.xp.Activity;
import com.leclowndu93150.thaumaturge.content.research.scan.ScanBindings;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Something was scanned for the first time. Aspects are paid by AspectPoolsMixin. */
@Mixin(ScanBindings.class)
public abstract class ScanBindingsMixin {
    @Inject(method = "progressResearch", at = @At("RETURN"))
    private void kskills$scanned(Player player, Identifier key, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() || !key.getPath().startsWith("scanned/")) return;
        String what = key.getPath().substring("scanned/".length());
        if (what.startsWith("aspect/")) return;
        Activities.report(player, what.startsWith("entity/") ? Activity.ENTITY_SCANNED : what.startsWith("item/") ? Activity.ITEM_SCANNED : Activity.OTHER_SCANNED, key);
    }
}
