package com.kragnoth.kskillsperks.mixin.create;

import com.kragnoth.kskillsperks.perk.HomePerks;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(value = CrushingWheelControllerBlockEntity.class, remap = false)
public abstract class CrushingWheelsMixin {
    @ModifyExpressionValue(method = "applyRecipe", at = @At(value = "INVOKE", target = "rollResults(Lnet/minecraft/util/RandomSource;)Ljava/util/List;"))
    private List<ItemStack> kskills$goodYield(List<ItemStack> results) {
        BlockEntity self = (BlockEntity) (Object) this;
        return HomePerks.yield(self.getLevel(), self.getBlockPos(), results);
    }

    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(FFF)F"))
    private float kskills$tightTolerances(float speed) {
        BlockEntity self = (BlockEntity) (Object) this;
        return speed * HomePerks.workSpeed(self.getLevel(), self.getBlockPos());
    }
}
