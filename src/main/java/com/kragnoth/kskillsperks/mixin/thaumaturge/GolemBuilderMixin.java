package com.kragnoth.kskillsperks.mixin.thaumaturge;

import com.kragnoth.kskillsperks.xp.Activities;
import com.kragnoth.kskillsperks.xp.Activity;
import com.leclowndu93150.thaumaturge.content.golem.GolemProperties;
import com.leclowndu93150.thaumaturge.content.golem.press.BlockEntityGolemBuilder;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A golem press was started, parts paid. */
@Mixin(BlockEntityGolemBuilder.class)
public abstract class GolemBuilderMixin {
    @Shadow
    public abstract int totalCost();

    @Inject(method = "beginAssembly", at = @At("RETURN"))
    private void kskills$built(GolemProperties props, Player player, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) Activities.report(player, Activity.GOLEM_BUILT, null, Math.max(1, totalCost()));
    }
}
