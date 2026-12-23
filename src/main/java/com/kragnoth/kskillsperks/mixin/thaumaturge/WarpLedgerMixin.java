package com.kragnoth.kskillsperks.mixin.thaumaturge;

import com.kragnoth.kskillsperks.xp.Activities;
import com.kragnoth.kskillsperks.xp.Activity;
import com.leclowndu93150.thaumaturge.api.warp.WarpType;
import com.leclowndu93150.thaumaturge.content.warp.WarpLedger;
import java.util.Locale;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lasting warp was gained. Temporary warp is free to farm, so it doesn't count. */
@Mixin(WarpLedger.class)
public abstract class WarpLedgerMixin {
    @Inject(method = "change", at = @At("HEAD"))
    private static void kskills$warped(ServerPlayer player, int amount, WarpType type, CallbackInfo ci) {
        if (amount > 0 && type != WarpType.TEMPORARY) Activities.report(player, Activity.WARP_GAINED, type.name().toLowerCase(Locale.ROOT), amount);
    }
}
