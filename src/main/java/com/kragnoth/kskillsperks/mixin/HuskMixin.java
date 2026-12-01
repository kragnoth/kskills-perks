package com.kragnoth.kskillsperks.mixin;

import com.kragnoth.kskillsperks.marauders.Marauders;
import net.minecraft.world.entity.monster.Husk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Marauders: husks don't turn into zombies underwater (Husk overrides convertsInWater). */
@Mixin(Husk.class)
public abstract class HuskMixin {
    @Inject(method = "convertsInWater", at = @At("HEAD"), cancellable = true)
    private void kskills$noWaterConversion(CallbackInfoReturnable<Boolean> cir) {
        if (Marauders.noWaterConversion((Husk) (Object) this)) cir.setReturnValue(false);
    }
}
