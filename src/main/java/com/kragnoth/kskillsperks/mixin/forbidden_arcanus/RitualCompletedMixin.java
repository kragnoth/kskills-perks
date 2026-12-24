package com.kragnoth.kskillsperks.mixin.forbidden_arcanus;

import com.kragnoth.kskillsperks.xp.Activities;
import com.kragnoth.kskillsperks.xp.Activity;
import com.stal111.forbidden_arcanus.common.advancements.critereon.RitualCompletedTrigger;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The mod tells its advancements when a ritual succeeds. */
@Mixin(RitualCompletedTrigger.class)
public abstract class RitualCompletedMixin {
    @Inject(method = "trigger(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/resources/Identifier;)V", at = @At("HEAD"))
    private void kskills$completed(ServerPlayer player, Identifier ritual, CallbackInfo ci) {
        Activities.report(player, Activity.FORGE_RITUAL, ritual);
    }
}
