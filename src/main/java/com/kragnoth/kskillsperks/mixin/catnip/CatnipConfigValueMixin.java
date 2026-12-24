package com.kragnoth.kskillsperks.mixin.catnip;

import com.kragnoth.kskillsperks.compat.CatnipConfigValues;
import net.createmod.catnip.api.config.definition.ConfigValue;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Second half of {@link CatnipConfigRegistryMixin}: the loaded Double must become a Float before Catnip stores it. */
@Mixin(value = ConfigValue.class, remap = false)
public abstract class CatnipConfigValueMixin {
    @Shadow @Final public Object defaultValue;

    @ModifyVariable(method = "set", at = @At("HEAD"), argsOnly = true)
    private Object kskills$fromToml(Object raw) {
        Class<?> type = defaultValue instanceof Enum<?> e ? e.getDeclaringClass() : defaultValue.getClass();
        return CatnipConfigValues.coerce(type, raw);
    }
}
