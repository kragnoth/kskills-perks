package com.kragnoth.kskillsperks.mixin.create;

import com.kragnoth.kskillsperks.perk.HomePerks;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(value = MillstoneBlockEntity.class, remap = false)
public abstract class MillstoneMixin {
    @ModifyExpressionValue(method = "process", at = @At(value = "INVOKE", target = "rollResults(Ljava/util/List;Lnet/minecraft/util/RandomSource;)Ljava/util/List;"))
    private List<ItemStack> kskills$goodYield(List<ItemStack> results) {
        BlockEntity self = (BlockEntity) (Object) this;
        return HomePerks.yield(self.getLevel(), self.getBlockPos(), results);
    }

    /** The timer counts whole numbers, so the part left over is kept for the next tick. */
    @Unique
    private float kskills$left;

    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "getProcessingSpeed()I"))
    private int kskills$tightTolerances(int speed) {
        BlockEntity self = (BlockEntity) (Object) this;
        float factor = HomePerks.workSpeed(self.getLevel(), self.getBlockPos());
        if (factor == 1) return speed;
        kskills$left += speed * (factor - 1);
        int extra = (int) kskills$left;
        kskills$left -= extra;
        return speed + extra;
    }
}
