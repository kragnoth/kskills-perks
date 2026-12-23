package com.kragnoth.kskillsperks.mixin.thaumaturge;

import com.kragnoth.kskillsperks.xp.Activities;
import com.kragnoth.kskillsperks.xp.Activity;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.content.research.pool.AspectPools;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A new aspect was discovered: by scanning, combining or a gift. */
@Mixin(AspectPools.class)
public abstract class AspectPoolsMixin {
    @Inject(method = "grant", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;sendSystemMessage(Lnet/minecraft/network/chat/Component;)V"))
    private static void kskills$discovered(ServerPlayer player, Holder<IAspect> aspect, int amount, CallbackInfoReturnable<Integer> cir) {
        Activities.report(player, Activity.ASPECT_DISCOVERED, aspect.unwrapKey().map(k -> k.identifier()).orElse(null));
    }
}
