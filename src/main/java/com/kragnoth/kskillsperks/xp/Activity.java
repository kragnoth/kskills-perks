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

    /** A ripe crop was harvested by hand, by breaking it or in place [crop block, or Cultivar species; see below].
     *  The amount is 1 for a crop this player hasn't cut much lately and falls towards 0.2 the more of the same they cut. */
    CROP_HARVESTED,
    /** [entity id of the young, falls like CROP_HARVESTED] */
    ANIMAL_BRED,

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
