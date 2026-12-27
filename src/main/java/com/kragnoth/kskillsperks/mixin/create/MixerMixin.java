package com.kragnoth.kskillsperks.mixin.create;

import com.kragnoth.kskillsperks.perk.HomePerks;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = MechanicalMixerBlockEntity.class, remap = false)
public abstract class MixerMixin {
    @ModifyExpressionValue(method = "tickMixing", at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(II)I"))
    private int kskills$tightTolerances(int ticks) {
        BlockEntity self = (BlockEntity) (Object) this;
        return Math.max(1, Math.round(ticks / HomePerks.workSpeed(self.getLevel(), self.getBlockPos())));
    }
}
