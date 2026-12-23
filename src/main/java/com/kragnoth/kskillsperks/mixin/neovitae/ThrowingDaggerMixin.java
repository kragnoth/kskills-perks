package com.kragnoth.kskillsperks.mixin.neovitae;

import com.breakinblocks.neovitae.common.datacomponent.SpiritusType;
import com.breakinblocks.neovitae.common.entity.projectile.AbstractEntityThrowingDagger;
import com.kragnoth.kskillsperks.xp.Activities;
import com.kragnoth.kskillsperks.xp.Activity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Spiritus from a kill with a throwing dagger. */
@Mixin(AbstractEntityThrowingDagger.class)
public abstract class ThrowingDaggerMixin {
    @WrapOperation(method = "onHitEntity", at = @At(value = "INVOKE", target = "Lcom/breakinblocks/neovitae/spiritus/PlayerSpiritusHandler;addSpiritus(Lcom/breakinblocks/neovitae/common/datacomponent/SpiritusType;Lnet/minecraft/world/entity/player/Player;D)D"))
    private double kskills$gained(SpiritusType type, Player player, double amount, Operation<Double> original) {
        double added = original.call(type, player, amount);
        Activities.report(player, Activity.SPIRITUS_GAINED, null, added);
        return added;
    }
}
