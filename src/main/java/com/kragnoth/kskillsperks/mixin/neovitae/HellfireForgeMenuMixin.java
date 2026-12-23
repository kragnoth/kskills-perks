package com.kragnoth.kskillsperks.mixin.neovitae;

import com.breakinblocks.neovitae.common.menu.HellfireForgeMenu;
import com.kragnoth.kskillsperks.xp.Activities;
import com.kragnoth.kskillsperks.xp.Activity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The result was taken out of the forge, by click or shift-click. */
@Mixin(HellfireForgeMenu.class)
public abstract class HellfireForgeMenuMixin {
    @Inject(method = "awardBloodMending", at = @At("HEAD"))
    private void kskills$taken(Player player, ItemStack stack, CallbackInfo ci) {
        if (!stack.isEmpty()) Activities.report(player, Activity.FORGE_CRAFT, BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }
}
