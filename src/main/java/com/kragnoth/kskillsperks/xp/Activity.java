package com.kragnoth.kskillsperks.xp;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Things a player can do that "kskills_perks:activity" can pay for. In brackets: what the id and the amount are.
 * Only what a player does in person is reported; automated crafting, idle rituals and altars fed by machines are not.
 */
public enum Activity {
    // --- any mod
    /** An advancement was completed, recipe unlocks excluded [advancement id, 1]. id_prefix "create:" = all of Create's. */
    ADVANCEMENT,
    /** A block was placed at a spot this player didn't place at lately [block id, 1; 0.25 for the tag kskills_perks:plain_blocks]. */
    BLOCK_PLACED,
    /** A block was mined with a tool that gets its drops, not one this player put there lately [block id, its hardness]. */
    BLOCK_MINED,
    /** The same, for blocks in #c:ores [block id, 1]. */
    ORE_MINED,
    /** The same, for blocks that drop experience [block id, experience dropped]. */
    BLOCK_EXPERIENCE,

    /** A ripe crop was harvested by hand, by breaking it or in place [crop block, or Cultivar species; see below].
     *  The amount is 1 for a crop this player hasn't cut much lately and falls towards 0.2 the more of the same they cut. */
    CROP_HARVESTED,
    /** [entity id of the young, falls like CROP_HARVESTED] */
    ANIMAL_BRED,

    /** Another mod counted something in its own custom statistic, e.g. "lootr:looted_stat" [stat id, how much it rose].
     *  Unlike puffish_skills:increase_stat this doesn't break the trees when the mod is missing. For vanilla stats use that one. */
    STAT,

    // --- any mod, each paid once per player and remembered with the player (see Discoveries)
    /** Stood in a biome for the first time [biome id, 1]. */
    BIOME_DISCOVERED,
    /** Went inside a generated structure for the first time [structure id, 1; 0.3 when this kind was known already]. */
    STRUCTURE_DISCOVERED,
    /** Entered a dimension for the first time [dimension id, 1]. */
    DIMENSION_DISCOVERED,
    /** Set foot in a square of 64x64 blocks for the first time [dimension id, 1]. */
    AREA_EXPLORED,

    // --- Hephaestus and Hephaestus Tools
    /** A tool was put together at the workbench; repairs don't count [tool item, 1]. */
    TOOL_FORGED,
    /** A finished casting was taken off a table or out of a basin by hand [item, 1]. */
    CASTING_TAKEN,

    // --- Forbidden & Arcanus
    /** A ritual at the Hephaestus Forge succeeded [ritual id, 1]. */
    FORGE_RITUAL,

    // --- Cog & Cultivar
    /** A plant species learned for the first time [plant id, 1]. */
    PLANT_DISCOVERED,

    // --- Thaumaturge
    /** [research id, new stage] */
    RESEARCH_STAGE,
    /** [research id, 1] */
    RESEARCH_COMPLETED,
    /** A finished research note was learned [research id, 1]. */
    THEORY_LEARNED,
    /** [aspect id, 1] */
    ASPECT_DISCOVERED,
    /** First scan of an item or block [scan key, 1]. */
    ITEM_SCANNED,
    /** First scan of a creature [scan key, 1]. */
    ENTITY_SCANNED,
    /** First scan of a celestial body or phenomenon [scan key, 1]. */
    OTHER_SCANNED,
    /** [result item, aspects used] */
    CRUCIBLE_CRAFT,
    /** [result item, essentia used] */
    INFUSION_CRAFT,
    /** [result item, aura vis used] */
    ARCANE_CRAFT,
    /** [no id, vis cost] */
    SPELL_CAST,
    /** A tainted creature was killed [entity id, its max health]. */
    TAINT_KILL,
    /** A causality collapser hit a flux rift [no id, rift size]. */
    RIFT_COLLAPSED,
    /** Normal or permanent warp, never temporary [normal or permanent, amount]. */
    WARP_GAINED,
    /** [no id, press cost] */
    GOLEM_BUILT,

    // --- NeoVitae
    /** Blood given with a Blood Orb [no id, EV before runes]. */
    SELF_SACRIFICE,
    /** A creature was killed with a Blood Orb in the off hand [entity id, its max health]. */
    MOB_SACRIFICE,
    /** An item this player put on the altar by hand was transformed [result item, altar tier needed]. */
    ALTAR_CRAFT,
    /** [ritual name, activation cost in EV] */
    RITUAL_ACTIVATED,
    /** [ritual name, activation cost in EV] */
    IMPERFECT_RITUAL,
    /** [result item, 1] */
    ARRAY_CRAFT,
    /** [sigil item, EV cost] */
    SIGIL_USED,
    /** An item was taken from the Hellfire Forge by hand [result item, 1]. */
    FORGE_CRAFT,
    /** Tabula Vitae, paid to the owner of the orb [result item, EV cost]. */
    TABULA_CRAFT,
    /** Spiritus from a kill went into a gem [no id, amount]. */
    SPIRITUS_GAINED,
    /** [no id, new level] */
    SENTIENT_ARMOUR_LEVEL,
    /** A dungeon seal was opened with a key [no id, 1]. */
    DUNGEON_ROOM;

    public final String id = name().toLowerCase(Locale.ROOT);

    /** Null when unknown. */
    public static Activity byId(String id) {
        for (Activity a : values()) if (a.id.equals(id)) return a;
        return null;
    }

    public static String ids() {
        return Arrays.stream(values()).map(a -> a.id).collect(Collectors.joining(", "));
    }
}
