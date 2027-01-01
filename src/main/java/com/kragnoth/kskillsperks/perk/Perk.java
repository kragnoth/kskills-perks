package com.kragnoth.kskillsperks.perk;

import java.util.Locale;

/** Every perk a skill node can grant. The id is what goes in the tree JSON: {"perk": "last_stand"}. */
public enum Perk {
    // Bulwark
    LAST_STAND, SHIELD_WALL, IRONCLAD_UPKEEP,
    // Warpath
    BLOODRUSH, CLEAVE, EXECUTIONER,
    // Deadeye
    RICOCHET, HUNTERS_MARK, LONG_SHOT,
    // Pathfinder
    DOUBLE_JUMP, DASH, WALL_CLING,
    // Foreman
    PROSPECTOR, AUTO_SMELT, TREASURE_HUNTER,
    // Occult
    SOUL_SIPHON, ARCANE_WARD, HEX,
    // Industry (levelled perks: CROP_GROWTH 1-3, OVERCLOCK 1-3, MAGNET 1-2, HEARTH 1-2)
    CROP_GROWTH, RANCHER, OVERCLOCK, MAGNET, HEARTH, AUTO_REPLANT, STOKER, CAREFUL_HANDS,
    // --- 2.0.0
    // Melee
    SHOCKWAVE, CHARGE, RIPOSTE, GRUDGE, UNBROKEN,
    // Ranged
    PIN, HIGH_GROUND, STILLNESS, RECOVER, THREEFOLD,
    // Engineer
    CHUTE, MACHINE_HUM, DEEP_SHIFT, HEATPROOF, TUNE_UP, SAFETY_RATED,
    // Builder
    SPARE_PARTS, RHYTHM, SURE_HANDS, SITE_LAMP, RIGGING,
    // Blood
    OPEN_VEIN, GLEANER, DEBT, TOLL, SECOND_HEART,
    // Thaumaturgy
    SCRUBBER, GROUNDING, CLEAR_HEAD, WELLSPRING, LEYBORN,
    // --- 2.1.0
    // Farmer (with CROP_GROWTH, RANCHER and AUTO_REPLANT)
    BUMPER_CROP, TWINS, GOOD_START, THRIFT, SOFT_STEP, HARVEST_MOON,
    // --- 2.3.0
    // Engineer
    BATCH_WORK,
    // Builder
    SAFETY_NET,
    // --- 2.4.0
    // Engineer
    GOOD_YIELD,
    // Farmer
    SECOND_HELPING,
    // In no tree: quests give these with /kskills_perks grant
    TIGHT_TOLERANCES, SETTLED_IN,
    // --- 2.5.0 (THIEF 1-3; in no tree of ours, for packs to place)
    THIEF;

    public final String id = name().toLowerCase(Locale.ROOT);

    public static Perk byId(String id) {
        for (Perk p : values()) {
            if (p.id.equals(id)) return p;
        }
        return null;
    }
}
