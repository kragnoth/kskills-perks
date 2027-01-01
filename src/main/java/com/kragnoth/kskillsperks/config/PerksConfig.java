package com.kragnoth.kskillsperks.config;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/**
 * Common config: config/kskills_perks-common.toml (one file for every world).
 * Per-world overrides: <world>/serverconfig/kskills_perks-overrides.toml (see ConfigOverrides).
 */
public final class PerksConfig {
    private PerksConfig() { }

    public static final ModConfigSpec SPEC;

    // 2.1.0
    public static final Val<Double> BUMPER_CHANCE;
    public static final Val<Double> TWINS_CHANCE;
    public static final Val<Double> GOOD_START_SHARE;
    public static final Val<Double> THRIFT_CHANCE;
    public static final Val<Double> HARVEST_MOON_FACTOR;
    // 2.0.0
    public static final Val<Double> SHOCKWAVE_FALL;
    public static final Val<Double> SHOCKWAVE_RADIUS;
    public static final Val<Double> SHOCKWAVE_MAX_DAMAGE;
    public static final Val<Double> CHARGE_BONUS;
    public static final Val<Integer> CHARGE_TICKS;
    public static final Val<Double> RIPOSTE_BONUS;
    public static final Val<Integer> RIPOSTE_TICKS;
    public static final Val<Double> GRUDGE_PER_HIT;
    public static final Val<Double> GRUDGE_MAX;
    public static final Val<Integer> UNBROKEN_COOLDOWN;
    public static final Val<Integer> PIN_TICKS;
    public static final Val<Double> HIGH_GROUND_BLOCKS;
    public static final Val<Double> HIGH_GROUND_BONUS;
    public static final Val<Integer> STILL_TICKS;
    public static final Val<Double> STILL_BONUS;
    public static final Val<Double> RECOVER_CHANCE;
    public static final Val<Double> THREEFOLD_BONUS;
    public static final Val<Integer> HUM_RADIUS;
    public static final Val<Integer> HUM_LISTEN_RADIUS;
    public static final Val<Double> HUM_WARN_AT;
    public static final Val<Integer> YIELD_RADIUS;
    public static final Val<Double> YIELD_CHANCE;
    public static final Val<List<? extends String>> YIELD_BLACKLIST;
    public static final Val<Integer> TOLERANCES_RADIUS;
    public static final Val<Double> TOLERANCES_SPEED;
    public static final Val<Integer> SETTLED_MINUTES;
    public static final Val<Integer> SETTLED_BLOCKS;
    public static final Val<Integer> HELPING_RADIUS;
    public static final Val<Double> HELPING_CHANCE;
    public static final Val<Double> DEEP_SHIFT_BONUS;
    public static final Val<Double> HEATPROOF_REDUCTION;
    public static final Val<Integer> TUNE_UP_POINTS;
    public static final Val<Double> SAFETY_BLAST_REDUCTION;
    public static final Val<Double> SPARE_CHANCE;
    public static final Val<Integer> RHYTHM_BLOCKS;
    public static final Val<Double> SURE_HANDS_REDUCTION;
    public static final Val<Integer> OPEN_VEIN_EV;
    public static final Val<Integer> OPEN_VEIN_CAP;
    public static final Val<Double> GLEANER_SPIRITUS;
    public static final Val<Double> DEBT_BONUS;
    public static final Val<Double> DEBT_BELOW;
    public static final Val<Double> TOLL_BONUS;
    public static final Val<Double> TOLL_COST;
    public static final Val<Double> SECOND_HEART_BELOW;
    public static final Val<Integer> SECOND_HEART_COOLDOWN;
    public static final Val<Double> SCRUBBER_FLUX;
    public static final Val<Double> GROUNDING_REDUCTION;
    public static final Val<Double> WELLSPRING_VIS;
    public static final Val<Double> LEYBORN_VIS;

    // Bulwark
    public static final Val<Integer> LAST_STAND_COOLDOWN;
    public static final Val<Double> SHIELD_WALL_REDUCTION;
    public static final Val<Double> SHIELD_WALL_RADIUS;
    public static final Val<Double> IRONCLAD_DURABILITY_SAVE;
    // Warpath
    public static final Val<Integer> BLOODRUSH_MAX_STACKS;
    public static final Val<Double> BLOODRUSH_PER_STACK;
    public static final Val<Integer> BLOODRUSH_DURATION;
    public static final Val<Double> CLEAVE_FRACTION;
    public static final Val<Double> CLEAVE_RADIUS;
    public static final Val<Double> EXECUTE_BONUS_BELOW;
    public static final Val<Double> EXECUTE_KILL_BELOW;
    // Deadeye
    public static final Val<Double> RICOCHET_RANGE;
    public static final Val<Double> MARK_BONUS;
    public static final Val<Integer> MARK_DURATION;
    public static final Val<Double> LONG_SHOT_MAX_BONUS;
    public static final Val<Double> LONG_SHOT_MAX_DISTANCE;
    // Pathfinder (sent to clients on sync)
    public static final Val<Integer> DASH_COOLDOWN;
    public static final Val<Double> DASH_SPEED;
    public static final Val<List<? extends Double>> THIEF_CHANCE;
    public static final Val<Integer> THIEF_COOLDOWN;
    public static final Val<Boolean> THIEF_ONE_PER_MOB;
    public static final Val<Double> DOUBLE_JUMP_STRENGTH;
    public static final Val<Double> WALL_SLIDE_SPEED;
    // Foreman
    public static final Val<Integer> PROSPECT_RADIUS;
    public static final Val<Integer> PROSPECT_COOLDOWN;
    public static final Val<Integer> PROSPECT_MAX_BLOCKS;
    public static final Val<Double> AUTO_SMELT_CHANCE;
    public static final Val<Double> TREASURE_CHANCE;
    // Occult
    public static final Val<Double> SOUL_SIPHON_HEAL_FRACTION;
    public static final Val<Double> SOUL_SIPHON_HEAL_MAX;
    public static final Val<Integer> SOUL_SIPHON_LP_PER_HEALTH;
    public static final Val<Integer> ARCANE_WARD_BASE;
    public static final Val<Integer> ARCANE_WARD_MAX;
    public static final Val<Integer> ARCANE_WARD_OUT_OF_COMBAT;
    public static final Val<Double> HEX_CHANCE;
    // Industry
    public static final Val<List<? extends Integer>> CROP_RADIUS;
    public static final Val<List<? extends Double>> CROP_CHANCE;
    public static final Val<Double> BATCH_CHANCE;
    public static final Val<Integer> RANCHER_RADIUS;
    public static final Val<Integer> RANCHER_SECONDS;
    public static final Val<List<? extends Integer>> OVERCLOCK_RADIUS;
    public static final Val<List<? extends Integer>> OVERCLOCK_EXTRA_TICKS;
    public static final Val<Integer> OVERCLOCK_MAX_PER_PLAYER;
    public static final Val<List<? extends String>> OVERCLOCK_BLACKLIST_MODS;
    public static final Val<List<? extends String>> OVERCLOCK_BLACKLIST_BLOCKS;
    public static final Val<List<? extends Integer>> MAGNET_RADIUS;
    public static final Val<Double> MAGNET_SPEED;
    public static final Val<Integer> HEARTH_RADIUS;
    public static final Val<Integer> STOKER_RADIUS;
    public static final Val<Double> STOKER_BONUS;
    public static final Val<Double> CAREFUL_HANDS_SAVE;

    static {
        var b = new ModConfigSpec.Builder();

        b.push("bulwark");
        LAST_STAND_COOLDOWN = new Val<>(b.comment("Last Stand cooldown in seconds").defineInRange("last_stand_cooldown", 300, 10, 36000));
        SHIELD_WALL_REDUCTION = new Val<>(b.comment("Damage reduction for allies near a blocking Shield Wall player").defineInRange("shield_wall_reduction", 0.25, 0.0, 0.9));
        SHIELD_WALL_RADIUS = new Val<>(b.defineInRange("shield_wall_radius", 4.0, 1.0, 16.0));
        IRONCLAD_DURABILITY_SAVE = new Val<>(b.comment("Chance per durability point that armor takes no wear").defineInRange("ironclad_durability_save", 0.5, 0.0, 1.0));
        b.pop();

        b.push("warpath");
        BLOODRUSH_MAX_STACKS = new Val<>(b.defineInRange("bloodrush_max_stacks", 5, 1, 20));
        BLOODRUSH_PER_STACK = new Val<>(b.comment("Attack damage and attack speed bonus per stack").defineInRange("bloodrush_per_stack", 0.05, 0.0, 1.0));
        BLOODRUSH_DURATION = new Val<>(b.comment("Seconds a stack lasts (refreshed on each kill)").defineInRange("bloodrush_duration", 8, 1, 120));
        CLEAVE_FRACTION = new Val<>(b.comment("Fraction of a melee hit dealt to enemies around the target").defineInRange("cleave_fraction", 0.3, 0.0, 2.0));
        CLEAVE_RADIUS = new Val<>(b.defineInRange("cleave_radius", 2.5, 0.5, 8.0));
        EXECUTE_BONUS_BELOW = new Val<>(b.comment("Double damage against targets below this health fraction").defineInRange("execute_bonus_below", 0.2, 0.0, 1.0));
        EXECUTE_KILL_BELOW = new Val<>(b.comment("Non-boss targets below this health fraction die outright").defineInRange("execute_kill_below", 0.1, 0.0, 1.0));
        b.pop();

        b.push("deadeye");
        RICOCHET_RANGE = new Val<>(b.defineInRange("ricochet_range", 6.0, 1.0, 32.0));
        MARK_BONUS = new Val<>(b.comment("Extra damage marked targets take from everyone").defineInRange("hunters_mark_bonus", 0.2, 0.0, 2.0));
        MARK_DURATION = new Val<>(b.comment("Seconds a mark lasts").defineInRange("hunters_mark_duration", 10, 1, 120));
        LONG_SHOT_MAX_BONUS = new Val<>(b.defineInRange("long_shot_max_bonus", 0.5, 0.0, 5.0));
        LONG_SHOT_MAX_DISTANCE = new Val<>(b.comment("Distance in blocks at which Long Shot reaches its full bonus").defineInRange("long_shot_max_distance", 40.0, 4.0, 256.0));
        b.pop();

        b.push("pathfinder");
        DASH_COOLDOWN = new Val<>(b.comment("Dash cooldown in ticks").defineInRange("dash_cooldown", 80, 5, 1200));
        DASH_SPEED = new Val<>(b.defineInRange("dash_speed", 1.4, 0.2, 4.0));
        THIEF_CHANCE = new Val<>(b.comment("Thief: chance to steal, levels 1/2/3").defineList("thief_chance", List.of(0.2, 0.6, 0.9), () -> 0.2, o -> o instanceof Double));
        THIEF_COOLDOWN = new Val<>(b.comment("Thief: seconds before the next try after getting caught").defineInRange("thief_cooldown", 10, 0, 3600));
        THIEF_ONE_PER_MOB = new Val<>(b.comment("Thief: each mob can be robbed only once").define("thief_one_per_mob", true));
        DOUBLE_JUMP_STRENGTH = new Val<>(b.defineInRange("double_jump_strength", 0.55, 0.1, 2.0));
        WALL_SLIDE_SPEED = new Val<>(b.comment("Max fall speed while clinging to a wall").defineInRange("wall_slide_speed", 0.08, 0.0, 1.0));
        b.pop();

        b.push("foreman");
        PROSPECT_RADIUS = new Val<>(b.defineInRange("prospector_radius", 12, 2, 32));
        PROSPECT_COOLDOWN = new Val<>(b.comment("Prospector's Sense cooldown in seconds").defineInRange("prospector_cooldown", 10, 0, 600));
        PROSPECT_MAX_BLOCKS = new Val<>(b.defineInRange("prospector_max_blocks", 128, 1, 2048));
        AUTO_SMELT_CHANCE = new Val<>(b.defineInRange("auto_smelt_chance", 0.5, 0.0, 1.0));
        TREASURE_CHANCE = new Val<>(b.comment("Chance per stone block mined to roll kskills_perks:treasure/stone").defineInRange("treasure_chance", 0.01, 0.0, 1.0));
        b.pop();

        b.push("occult");
        SOUL_SIPHON_HEAL_FRACTION = new Val<>(b.comment("Heal this fraction of the victim's max health on kill").defineInRange("soul_siphon_heal_fraction", 0.1, 0.0, 1.0));
        SOUL_SIPHON_HEAL_MAX = new Val<>(b.defineInRange("soul_siphon_heal_max", 4.0, 0.0, 100.0));
        SOUL_SIPHON_LP_PER_HEALTH = new Val<>(b.comment("NeoVitae LP added to your soul network per point of victim max health (0 = off)").defineInRange("soul_siphon_lp_per_health", 10, 0, 10000));
        ARCANE_WARD_BASE = new Val<>(b.comment("Arcane Ward shield size (absorption points) before magic proficiency").defineInRange("arcane_ward_base", 4, 0, 100));
        ARCANE_WARD_MAX = new Val<>(b.defineInRange("arcane_ward_max", 12, 0, 100));
        ARCANE_WARD_OUT_OF_COMBAT = new Val<>(b.comment("Seconds without taking damage before the ward refills").defineInRange("arcane_ward_out_of_combat", 8, 0, 600));
        HEX_CHANCE = new Val<>(b.defineInRange("hex_chance", 0.25, 0.0, 1.0));
        b.pop();

        b.push("industry");
        CROP_RADIUS = new Val<>(b.comment("Crop growth radius for levels 1/2/3").defineList("crop_radius", List.of(5, 7, 9), () -> 5, o -> o instanceof Integer));
        CROP_CHANCE = new Val<>(b.comment("Extra random-tick chance per growable block every 2 seconds, levels 1/2/3")
                .defineList("crop_chance", List.of(0.05, 0.1, 0.2), () -> 0.05, o -> o instanceof Double));
        RANCHER_RADIUS = new Val<>(b.defineInRange("rancher_radius", 8, 1, 32));
        RANCHER_SECONDS = new Val<>(b.comment("Seconds of growth added to nearby babies every 2 seconds").defineInRange("rancher_seconds", 4, 1, 60));
        OVERCLOCK_RADIUS = new Val<>(b.comment("Overclock radius for levels 1/2/3").defineList("overclock_radius", List.of(6, 8, 12), () -> 6, o -> o instanceof Integer));
        OVERCLOCK_EXTRA_TICKS = new Val<>(b.comment("Extra ticks per game tick for levels 1/2/3 (1 = 2x speed)")
                .defineList("overclock_extra_ticks", List.of(1, 2, 4), () -> 1, o -> o instanceof Integer));
        OVERCLOCK_MAX_PER_PLAYER = new Val<>(b.defineInRange("overclock_max_per_player", 48, 1, 1024));
        OVERCLOCK_BLACKLIST_MODS = new Val<>(b.comment("Mod ids whose block entities are never accelerated (Create and its addons are always excluded)")
                .defineListAllowEmpty("overclock_blacklist_mods",
                        List.of("ae2", "refinedstorage", "sophisticatedstorage", "sophisticatedbackpacks", "storagedrawers",
                                "functionalstorage", "toms_storage", "tarbound", "storagehub"),
                        () -> "", o -> o instanceof String));
        OVERCLOCK_BLACKLIST_BLOCKS = new Val<>(b.comment("Block ids that are never accelerated, such as \"minecraft:hopper\". Remove one to let Overclock speed it up")
                .defineListAllowEmpty("overclock_blacklist_blocks",
                        List.of("minecraft:spawner", "minecraft:trial_spawner", "minecraft:vault", "minecraft:beacon",
                                "minecraft:conduit", "minecraft:end_gateway", "minecraft:end_portal", "minecraft:structure_block",
                                "minecraft:jigsaw", "minecraft:command_block", "minecraft:chain_command_block", "minecraft:repeating_command_block",
                                "minecraft:sculk_catalyst", "minecraft:sculk_shrieker", "minecraft:moving_piston"),
                        () -> "", o -> o instanceof String));
        MAGNET_RADIUS = new Val<>(b.comment("Magnet radius for levels 1/2").defineList("magnet_radius", List.of(5, 10), () -> 5, o -> o instanceof Integer));
        MAGNET_SPEED = new Val<>(b.defineInRange("magnet_speed", 0.45, 0.05, 2.0));
        HEARTH_RADIUS = new Val<>(b.defineInRange("hearth_radius", 24, 1, 128));
        STOKER_RADIUS = new Val<>(b.defineInRange("stoker_radius", 8, 1, 32));
        STOKER_BONUS = new Val<>(b.comment("Fuel lasts this much longer in furnaces near you").defineInRange("stoker_bonus", 0.5, 0.0, 4.0));
        CAREFUL_HANDS_SAVE = new Val<>(b.comment("Chance per durability point that tools take no wear").defineInRange("careful_hands_save", 0.4, 0.0, 1.0));
        b.pop();

        b.push("melee");
        SHOCKWAVE_FALL = new Val<>(b.comment("Blocks you must fall to cause a shockwave").defineInRange("shockwave_fall", 4.0, 1.0, 64.0));
        SHOCKWAVE_RADIUS = new Val<>(b.defineInRange("shockwave_radius", 4.0, 1.0, 16.0));
        SHOCKWAVE_MAX_DAMAGE = new Val<>(b.comment("Damage is 2 + blocks fallen, up to this").defineInRange("shockwave_max_damage", 12.0, 0.0, 1000.0));
        CHARGE_BONUS = new Val<>(b.comment("Bonus on a melee hit after sprinting for charge_ticks").defineInRange("charge_bonus", 0.5, 0.0, 10.0));
        CHARGE_TICKS = new Val<>(b.defineInRange("charge_ticks", 30, 1, 200));
        RIPOSTE_BONUS = new Val<>(b.defineInRange("riposte_bonus", 0.4, 0.0, 10.0));
        RIPOSTE_TICKS = new Val<>(b.comment("How long after being hit the riposte is ready").defineInRange("riposte_ticks", 60, 1, 400));
        GRUDGE_PER_HIT = new Val<>(b.comment("Bonus per hit in a row on the same target").defineInRange("grudge_per_hit", 0.05, 0.0, 1.0));
        GRUDGE_MAX = new Val<>(b.defineInRange("grudge_max", 0.3, 0.0, 10.0));
        UNBROKEN_COOLDOWN = new Val<>(b.comment("Seconds").defineInRange("unbroken_cooldown", 60, 0, 3600));
        b.pop();

        b.push("ranged");
        PIN_TICKS = new Val<>(b.defineInRange("pin_ticks", 60, 1, 600));
        HIGH_GROUND_BLOCKS = new Val<>(b.defineInRange("high_ground_blocks", 4.0, 0.0, 64.0));
        HIGH_GROUND_BONUS = new Val<>(b.defineInRange("high_ground_bonus", 0.25, 0.0, 10.0));
        STILL_TICKS = new Val<>(b.defineInRange("still_ticks", 40, 1, 400));
        STILL_BONUS = new Val<>(b.defineInRange("still_bonus", 0.35, 0.0, 10.0));
        RECOVER_CHANCE = new Val<>(b.defineInRange("recover_chance", 0.35, 0.0, 1.0));
        THREEFOLD_BONUS = new Val<>(b.defineInRange("threefold_bonus", 0.75, 0.0, 10.0));
        b.pop();

        b.push("engineer");
        HUM_RADIUS = new Val<>(b.comment("How near a turning Create machine must be for Tune-Up").defineInRange("hum_radius", 6, 1, 16));
        HUM_LISTEN_RADIUS = new Val<>(b.comment("How far away Machine Hum hears trouble").defineInRange("hum_listen_radius", 16, 1, 48));
        HUM_WARN_AT = new Val<>(b.comment("Machine Hum warns when a Create network uses this much of its stress capacity").defineInRange("hum_warn_at", 0.9, 0.1, 1.0));
        YIELD_RADIUS = new Val<>(b.defineInRange("good_yield_radius", 8, 1, 32));
        YIELD_CHANCE = new Val<>(b.comment("Chance that a millstone or crushing wheels make one more of their main result").defineInRange("good_yield_chance", 0.1, 0.0, 1.0));
        YIELD_BLACKLIST = new Val<>(b.comment("Item ids Good Yield never gives more of, for results that can be turned back into what was crushed")
                .defineListAllowEmpty("good_yield_blacklist", List.of("minecraft:clay_ball"), () -> "", o -> o instanceof String));
        TOLERANCES_RADIUS = new Val<>(b.defineInRange("tight_tolerances_radius", 8, 1, 32));
        TOLERANCES_SPEED = new Val<>(b.comment("How much faster millstones, crushing wheels, saws and mixers finish. Their rotation and stress stay the same")
                .defineInRange("tight_tolerances_speed", 0.5, 0.0, 4.0));
        SETTLED_MINUTES = new Val<>(b.comment("Minutes beside turning Create machines until Settled In is at its best; it fades as slowly").defineInRange("settled_in_minutes", 10, 1, 600));
        SETTLED_BLOCKS = new Val<>(b.comment("How many blocks further Overclock, Stoker, Good Yield and Tight Tolerances reach then").defineInRange("settled_in_blocks", 8, 0, 16));
        DEEP_SHIFT_BONUS = new Val<>(b.comment("Mining speed below y 0").defineInRange("deep_shift_bonus", 0.25, 0.0, 10.0));
        HEATPROOF_REDUCTION = new Val<>(b.defineInRange("heatproof_reduction", 0.5, 0.0, 1.0));
        TUNE_UP_POINTS = new Val<>(b.comment("Durability repaired every 10 seconds near a turning Create machine").defineInRange("tune_up_points", 2, 0, 1000));
        BATCH_CHANCE = new Val<>(b.comment("Chance of one more when crafting something in the tag kskills_perks:batch_work").defineInRange("batch_chance", 0.1, 0.0, 1.0));
        SAFETY_BLAST_REDUCTION = new Val<>(b.comment("Explosion damage Safety Rated takes off").defineInRange("safety_blast_reduction", 0.5, 0.0, 1.0));
        b.pop();

        b.push("farmer");
        HELPING_RADIUS = new Val<>(b.defineInRange("second_helping_radius", 8, 1, 32));
        HELPING_CHANCE = new Val<>(b.comment("Chance that a furnace or smoker near you makes one more of the food it cooks").defineInRange("second_helping_chance", 0.2, 0.0, 1.0));
        BUMPER_CHANCE = new Val<>(b.comment("Chance that a ripe crop gives its produce twice").defineInRange("bumper_chance", 0.2, 0.0, 1.0));
        TWINS_CHANCE = new Val<>(b.defineInRange("twins_chance", 0.25, 0.0, 1.0));
        GOOD_START_SHARE = new Val<>(b.comment("How far grown a crop starts when sown, as a share of ripe").defineInRange("good_start_share", 0.33, 0.0, 0.9));
        THRIFT_CHANCE = new Val<>(b.comment("Chance to get bone meal back").defineInRange("thrift_chance", 0.35, 0.0, 1.0));
        HARVEST_MOON_FACTOR = new Val<>(b.comment("Crop growth at night, times the normal extra growth").defineInRange("harvest_moon_factor", 1.5, 1.0, 10.0));
        b.pop();

        b.push("builder");
        SPARE_CHANCE = new Val<>(b.comment("Only for blocks in the tag kskills_perks:spare_parts").defineInRange("spare_chance", 0.1, 0.0, 1.0));
        RHYTHM_BLOCKS = new Val<>(b.defineInRange("rhythm_blocks", 10, 1, 1000));
        SURE_HANDS_REDUCTION = new Val<>(b.defineInRange("sure_hands_reduction", 0.75, 0.0, 1.0));
        b.pop();

        b.push("blood");
        OPEN_VEIN_EV = new Val<>(b.comment("EV per health point lost").defineInRange("open_vein_ev", 25, 0, 100000));
        OPEN_VEIN_CAP = new Val<>(b.comment("Stops adding EV above this").defineInRange("open_vein_cap", 100000, 0, 2000000000));
        GLEANER_SPIRITUS = new Val<>(b.defineInRange("gleaner_spiritus", 2.0, 0.0, 1000.0));
        DEBT_BONUS = new Val<>(b.defineInRange("debt_bonus", 0.25, 0.0, 10.0));
        DEBT_BELOW = new Val<>(b.defineInRange("debt_below", 0.4, 0.0, 1.0));
        TOLL_BONUS = new Val<>(b.defineInRange("toll_bonus", 0.15, 0.0, 10.0));
        TOLL_COST = new Val<>(b.comment("Health points").defineInRange("toll_cost", 1.0, 0.0, 20.0));
        SECOND_HEART_BELOW = new Val<>(b.defineInRange("second_heart_below", 0.3, 0.0, 1.0));
        SECOND_HEART_COOLDOWN = new Val<>(b.comment("Seconds").defineInRange("second_heart_cooldown", 60, 0, 3600));
        b.pop();

        b.push("thaumaturgy");
        SCRUBBER_FLUX = new Val<>(b.comment("Flux drained every 5 seconds").defineInRange("scrubber_flux", 0.5, 0.0, 100.0));
        GROUNDING_REDUCTION = new Val<>(b.defineInRange("grounding_reduction", 0.5, 0.0, 1.0));
        WELLSPRING_VIS = new Val<>(b.defineInRange("wellspring_vis", 2.0, 0.0, 100.0));
        LEYBORN_VIS = new Val<>(b.comment("Share of the chunk's normal vis needed").defineInRange("leyborn_vis", 0.75, 0.0, 10.0));
        b.pop();

        SPEC = b.build();
    }

    public static int intAt(List<? extends Integer> list, int level) {
        return list.get(Math.max(0, Math.min(level, list.size()) - 1));
    }

    public static double doubleAt(List<? extends Double> list, int level) {
        return list.get(Math.max(0, Math.min(level, list.size()) - 1));
    }
}
