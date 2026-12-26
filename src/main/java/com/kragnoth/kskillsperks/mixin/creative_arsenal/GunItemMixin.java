package com.kragnoth.kskillsperks.mixin.creative_arsenal;

import com.kragnoth.creativearsenal.content.arsenal.GunItem;
import dev.shadowsoffire.apothic_attributes.api.ALObjects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Draw Speed shortens reloads and Arrow Velocity speeds bullets up; damage already works through Projectile Damage. */
@Mixin(GunItem.class)
public abstract class GunItemMixin {
    @Inject(method = "playerTicks", at = @At("RETURN"), cancellable = true)
    private static void kskills$reload(Player player, int ticks, CallbackInfoReturnable<Integer> cir) {
        double speed = player.getAttributeValue(ALObjects.Attributes.DRAW_SPEED);
        if (speed > 1) cir.setReturnValue(Math.max(1, (int) Math.round(cir.getReturnValueI() / speed)));
    }

    @ModifyArg(method = "discharge", index = 4, at = @At(value = "INVOKE",
            target = "Lcom/kragnoth/creativearsenal/content/arsenal/BulletEntity;shootFromRotation(Lnet/minecraft/world/entity/Entity;FFFFF)V"))
    private static float kskills$velocity(Entity shooter, float xRot, float yRot, float roll, float velocity, float spread) {
        return shooter instanceof LivingEntity e && e.getAttribute(ALObjects.Attributes.ARROW_VELOCITY) != null
                ? (float) (velocity * Math.max(1, e.getAttributeValue(ALObjects.Attributes.ARROW_VELOCITY))) : velocity;
    }
}
