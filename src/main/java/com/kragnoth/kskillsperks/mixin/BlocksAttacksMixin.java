package com.kragnoth.kskillsperks.mixin;

import com.kragnoth.kskillsperks.perk.Perk;
import com.kragnoth.kskillsperks.perk.PerkManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlocksAttacks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Shield Wall: axes can't disable your shield. */
@Mixin(BlocksAttacks.class)
public abstract class BlocksAttacksMixin {
    @Inject(method = "disable", at = @At("HEAD"), cancellable = true)
    private void kskills$keepShield(ServerLevel level, LivingEntity user, float seconds, ItemStack shield, CallbackInfo ci) {
        if (user instanceof Player player && PerkManager.has(player, Perk.SHIELD_WALL)) ci.cancel();
    }
}
