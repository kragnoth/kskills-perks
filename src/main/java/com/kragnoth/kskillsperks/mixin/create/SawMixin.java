package com.kragnoth.kskillsperks.mixin.create;

import com.kragnoth.kskillsperks.perk.HomePerks;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = SawBlockEntity.class, remap = false)
public abstract class SawMixin {
    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(FFF)F"))
    private float kskills$tightTolerances(float speed) {
        BlockEntity self = (BlockEntity) (Object) this;
        return speed * HomePerks.workSpeed(self.getLevel(), self.getBlockPos());
    }
}
