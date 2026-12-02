package com.kragnoth.kskillsperks.mixin.create;

import com.kragnoth.kskillsperks.compat.create.CreateFlux;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntityTicker;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Every Create machine ticks through this ticker: remember which machine is running so a recipe roll knows where it is. */
@Mixin(value = SmartBlockEntityTicker.class, remap = false)
public class SmartBlockEntityTickerMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void kskills$enter(Level level, BlockPos pos, BlockState state, BlockEntity be, CallbackInfo ci) {
        CreateFlux.enter(level, pos);
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void kskills$exit(Level level, BlockPos pos, BlockState state, BlockEntity be, CallbackInfo ci) {
        CreateFlux.exit();
    }
}
