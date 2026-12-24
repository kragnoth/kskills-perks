package com.kragnoth.kskillsperks.mixin.catnip;

import com.kragnoth.kskillsperks.compat.CatnipConfigValues;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.createmod.catnip.api.config.validator.Validator;
import net.createmod.catnip.impl.neoforge.service.NeoForgeCatnipConfigRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Predicate;

/**
 * Catnip 1.0.52 checks config values wrongly, so NeoForge "corrects" catnip-client.toml and ponder-client.toml (and
 * leaves a .bak) at every launch, sometimes in an endless loop with the config file watcher:
 * a float read from the file is a Double and never passes, which also resets it to the default;
 * a value without a validator passes even when it is missing, so it is never written and the file stays empty.
 */
@Mixin(value = NeoForgeCatnipConfigRegistry.class, remap = false)
public abstract class CatnipConfigRegistryMixin {
    @ModifyReturnValue(method = "wrapValidator", at = @At("RETURN"))
    private static Predicate<Object> kskills$acceptTomlTypes(Predicate<Object> original,
                                                             @Local(argsOnly = true) Class<?> type,
                                                             @Local(argsOnly = true) Validator<?> validator) {
        return raw -> {
            Object value = CatnipConfigValues.coerce(type, raw);
            return type.isInstance(value) && (validator == null || original.test(value));
        };
    }
}
