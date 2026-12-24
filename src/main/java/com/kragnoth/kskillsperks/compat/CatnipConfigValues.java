package com.kragnoth.kskillsperks.compat;

/** Turns what a TOML file holds into the type a Catnip config value uses: TOML has no floats (only doubles) and no enums. */
public final class CatnipConfigValues {
    private CatnipConfigValues() {}

    /** {@code raw} as a {@code type}, or {@code raw} itself when it can't be converted. */
    public static Object coerce(Class<?> type, Object raw) {
        if (raw == null || type.isInstance(raw)) return raw;
        if (raw instanceof Number number) {
            if (type == Float.class) return number.floatValue();
            if (type == Double.class) return number.doubleValue();
        }
        if (raw instanceof String name && type.isEnum()) {
            for (Object constant : type.getEnumConstants()) {
                if (((Enum<?>) constant).name().equalsIgnoreCase(name)) return constant;
            }
        }
        return raw;
    }
}
