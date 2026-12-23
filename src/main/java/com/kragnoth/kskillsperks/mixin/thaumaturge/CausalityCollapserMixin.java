package com.kragnoth.kskillsperks.mixin.thaumaturge;

import com.kragnoth.kskillsperks.xp.Activities;
import com.kragnoth.kskillsperks.xp.Activity;
import com.leclowndu93150.thaumaturge.content.entity.EntityCausalityCollapser;
import com.leclowndu93150.thaumaturge.content.entity.EntityFluxRift;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A flux rift was closed with a causality collapser. */
@Mixin(EntityCausalityCollapser.class)
public abstract class CausalityCollapserMixin {
    @WrapOperation(method = "detonate", at = @At(value = "INVOKE", target = "Lcom/leclowndu93150/thaumaturge/content/entity/EntityFluxRift;beginCollapse()V"))
    private void kskills$collapse(EntityFluxRift rift, Operation<Void> original) {
        if (!rift.isCollapsing() && ((Projectile) (Object) this).getOwner() instanceof Player player) {
            Activities.report(player, Activity.RIFT_COLLAPSED, null, Math.max(1, rift.currentSize()));
        }
        original.call(rift);
    }
}
