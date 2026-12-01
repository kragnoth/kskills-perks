package com.kragnoth.kskillsperks.mixin;

import com.kragnoth.kskillsperks.marauders.Marauders;
import net.minecraft.world.entity.monster.Zombie;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Marauders: no daylight burning (zombies, drowned) and no drowning into drowned. Off unless [marauders] says so. */
@Mixin(Zombie.class)
public abstract class ZombieMixin {
    @Inject(method = "isSunSensitive", at = @At("HEAD"), cancellable = true)
    private void kskills$noSunburn(CallbackInfoReturnable<Boolean> cir) {
        if (Marauders.noSunburn((Zombie) (Object) this)) cir.setReturnValue(false);
    }

    @Inject(method = "convertsInWater", at = @At("HEAD"), cancellable = true)
    private void kskills$noWaterConversion(CallbackInfoReturnable<Boolean> cir) {
        if (Marauders.noWaterConversion((Zombie) (Object) this)) cir.setReturnValue(false);
    }
}
