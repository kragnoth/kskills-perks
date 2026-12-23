package com.kragnoth.kskillsperks.mixin.rightclickharvest;

import com.kragnoth.kskillsperks.perk.FarmPerks;
import io.github.jamalam360.rightclickharvest.RightClickHarvest;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Right Click Harvest drops its crops without a BlockDropsEvent, and its own event says neither where nor what. */
@Mixin(value = RightClickHarvest.class, remap = false)
public abstract class HarvestDropsMixin {
    @Inject(method = "dropStacks", at = @At("TAIL"))
    private static void kskills$harvested(BlockState state, ServerLevel level, BlockPos pos, Entity who, ItemStack tool, boolean replant, CallbackInfo ci) {
        if (who instanceof ServerPlayer player && FarmPerks.isRipe(state)) {
            FarmPerks.harvested(player, FarmPerks.id(state)).ifPresent(times -> FarmPerks.produce(state, level, pos,
                    Block.getDrops(state, level, pos, null, who, tool)).forEach(s -> Block.popResource(level, pos, s)));
        }
    }
}
