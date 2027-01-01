# Changelog

## 2.5.0
- New perk `thief`, levels 1-3: sneak and right-click a mob with an empty hand to steal one random thing it wears or holds (20%, 60%, 90%).
  If you get caught it attacks you, and you wait 10 seconds before the next try. Each mob can be robbed once. Bosses, pets and gear that
  can never drop are safe; packs add more with the tags `kskills_perks:cannot_rob` (entity types) and `kskills_perks:cannot_steal` (items).

## 2.4.1
- `threefold`, `hex` and `hunters_mark` count every pellet of a Creative Arsenal shotgun blast, which now lands as one hit.

## 2.4.0
- `machine_hum` no longer gives Haste. It tells you when a Create network within 16 blocks is overstressed or above 90% of its limit, and when a
  millstone has stopped because its output is full.
- New perks: `good_yield` (engineer), `second_helping` (farmer), `tight_tolerances` and `settled_in` (in no tree).
- `/kskills_perks grant|revoke` gives perks outside the trees, for quest rewards.

## 2.3.2
- `overclock_blacklist_blocks` in the config: blocks Overclock never speeds up. Its list used to be fixed in the tag `kskills_perks:no_overclock`, which
  is now empty but still works for data packs. Moving pistons are new on it. Changes to both blacklists work without a restart.
- Trees: Flywheel (engineer) gives `overclock`, Stoker's Skin gives `stoker` as well. New shapes for all trees but ranged.

## 2.3.1
- `dash` protects for half a second, as its text says. It protected from nothing before. The void and `/kill` still count.
- `tools/gen_trees.py`: every tree is laid out as a picture of its theme (`tools/tree_shapes.py`); `--cross` gives the old shape.
- Engineer learns from Blightworks advancements.

## 2.3.0
- Reach bonuses can be switched off with a key (default Y). Reach from gear stays. The trees give less of it: 2.5 blocks in
  total, 0.5 for attacks.
- Creative Arsenal's guns use `apothic_attributes:draw_speed` (faster reload) and `arrow_velocity` (faster bullets), and the
  ranged tree gives `projectile_damage`, which counts for bullets as well as arrows.
- Perks `batch_work` (10% for one more of a machine part you craft, tag `kskills_perks:batch_work`, never ingots, gems or
  blocks of material) and `safety_net` (a deadly fall costs one held block and leaves half a heart).
- `toll` gives +15% instead of +30%. Existing configs keep their old `toll_bonus`.
- Activity `ore_mined`.
- Trees: stronger axes and first melee points; engineer learns from steel, guns, concrete and ore, less from each Create
  advancement; farmer pays more.

## 2.2.0
- Explorer tree in `tools/gen_trees.py`, with `double_jump`, `wall_cling`, `magnet`, `hearth` and `dash`.
- Builder also learns from mining: by hardness, with a bonus for blocks that drop experience. Blocks the player placed lately don't count.
- Activities `block_mined`, `block_experience`, `biome_discovered`, `structure_discovered`, `dimension_discovered`, `area_explored`, `stat`, `tool_forged`,
  `casting_taken` and `forge_ritual`.
- Trees only learn from what belongs to them: melee no longer from falls and other accidents, but from blocking; blood no longer
  from healing, any damage or any kill; ranged no longer from Thaumaturge's fire focus; engineer only from smelted ingots,
  cooking went to farmer.
- Removing an optional mod can't stop the trees' experience files from loading.

## 2.1.1
- Fixes a bug of Catnip/Ponder 1.0.52: `catnip-client.toml` and `ponder-client.toml` were "corrected" at every launch, leaving
  `.bak` files and sometimes looping, `indicatorScale` always went back to 1.0 and Ponder's options were never saved.

## 2.1.0
- Farmer perks: `bumper_crop`, `twins`, `good_start`, `thrift`, `soft_step`, `harvest_moon`; and a farmer tree in
  `tools/gen_trees.py` that also uses `crop_growth`, `rancher` and `auto_replant`.
- Activities `crop_harvested`, `animal_bred` and `plant_discovered`. Repeating one crop or animal pays less and less.
- Works with Cog & Cultivar 0.2.26 (its crops, seeds and discoveries) and Right Click Harvest.

## 2.0.0 (26.1.2)
- Ported to Minecraft 26.1.2 / NeoForge 26.1.2.130 / Java 25. Now a catch-all for 26.1.2 packs.
- Removed what belonged to one pack: the Hollow, corruption visions, Nether biome swaps. Also removed Create flux: its list was
  empty by default and the machine ticker it hooked doesn't exist in the 26.1.2 Create port.
- 31 new perks: melee, ranged, engineer, builder, blood, thaumaturgy (see README).
- New experience source `kskills_perks:activity` for things done in Thaumaturge and NeoVitae, advancements of any mod and placed
  blocks. Replaces the separate kskills_thaumaturge_bridge mod.
- Prospector's Sense draws its outlines with the game's own gizmos.
- Server tests for every new perk and the hooks (`runPackGameTestServer`).

## 1.8.0
- `[create_flux]`: Create machines release Thaumaturge flux into the chunk when they process recipes listed in
  `recipes` (`"recipe_id=flux"`, trailing `*` = prefix match), like Thaumaturge's own machines. Counted once per craft
  at the machine: basin mixing/compacting, pressing (basin, belt, depot, ground), crushing wheels, millstone, saw, fans,
  deployer, spout. Mixins into Create 6 (SmartBlockEntityTicker, ProcessingRecipe.rollResults, BasinRecipe.apply) in a
  separate, non-required mixin config that applies only when Create is installed; Thaumaturge reached by reflection.
  Empty list by default, so nothing changes until a pack lists recipes.

## 1.7.0
- Ponder scenes for Thaumaturge items, shown with "Hold [W] to Ponder" like Create's: Salis Mundus (bookshelf, crafting
  table and cauldron transmutations), Research Table, Crucible, Infusion Altar (matrix, pedestals, arcane stone) and
  Essentia Smelter (with alembics). Only active when the Ponder library (Create 6) and Thaumaturge are installed.

## 1.6.2
- Corruption visions: chunk flux only adds to the thaumic level while the player's own warp is at least
  `flux_min_warp` (default 10), so standing in a fluxed area never triggers the vision by itself.

## 1.6.1
- Crop Growth default raised to the Gearwright's packs' tuning: `crop_chance` 0.05/0.1/0.2 (was 0.025/0.05/0.1), so a
  regenerated config keeps the stronger perk. Existing configs keep whatever they hold.

## 1.6.0
- Removed the 1.4.0 `[marauders]` zombie switches (unused; the pack went back to undead zombies). Corruption visions stay.
  An old `[marauders]` section left in a config file is ignored.

## 1.5.0
- `[corruption_visions]` (off by default): Thaumaturge warp (+ local flux) and NeoVitae soul network LP lock players into
  Wasteland Vision visions past an "on" threshold and lift them below "off" (hysteresis). Op locks/releases are left alone.
  Soft dependencies only (reflection); needs Wasteland Vision 0.24.5+ for visions to switch off again.

## 1.4.0
- `[marauders]`: optional switches for packs that reskin zombies as living raiders - no daylight burning, no drowned/zombie
  water conversion, no zombie villager infection, ignore villagers unprovoked, no chicken jockeys. Applies to the types in
  `marauders.mobs` (zombie, husk, drowned by default). Every switch defaults to false: existing packs are unaffected.

## 1.3.1
- Crop Growth also speeds Cog & Cultivar trellis and field crops, My Nether's Delight bullet pepper, powdery cane and
  fungus colonies, and vanilla stems, berry bushes, cave vines and propagules (all optional entries in `kskills_perks:growable`).

## 1.3.0
- `[worldgen] nether_biome_swaps`: replace Nether biomes after other mods inject them ("from=to"). Default turns Incision's
  Eroded Yard into Crimson Forest (its weatherrack pillars ran through the Nether roof). New chunks only.

## 1.2.0
- The Hollow moves into the mod (from the pack's KubeJS): per-player Hollow state, `/kskills hollow ...`, residue drops, taken
  spawns, Hollowed gear going cold, a HUD meter. Imports the pack's old scoreboards/tags on first login. `[hollow]` config section.

## 1.1.0
- Rewards can depend on scoreboard tags: `while_tags` / `unless_tags` on `kskills_perks:perk`.
- New reward type `kskills_perks:attribute`: an attribute modifier, optionally tag-conditional.
- Conditional rewards are re-checked once a second; perk effects and client sync fire when a condition flips.

## 1.0.1
- Released build (MIT). Source verified identical to the release jar.
