# Changelog

## 1.9.0
- New perk `thief`, levels 1-3: sneak and right-click a mob with an empty hand to steal one random thing it wears or holds (20%, 60%, 90%).
  If you get caught it attacks you, and you wait 10 seconds before the next try. Each mob can be robbed once. Bosses, pets and gear that
  can never drop are safe; packs add more with the tags `kskills_perks:cannot_rob` (entity types) and `kskills_perks:cannot_steal` (items).

## 1.8.1
- `dash` protects for half a second, as its text says. It protected from nothing before. The void and `/kill` still count.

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
