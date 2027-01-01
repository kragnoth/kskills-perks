# Kragnoth's Skill Perks (kskills_perks)

Perks and experience sources for Pufferfish's Skills 0.19+ skill trees. This branch is the 26.1.2 NeoForge version: a
catch-all for any 26.1.2 pack, with nothing in it that belongs to one pack. The 1.21.1 version for Gearwright's Hollow is on
`main`. MIT.

Only Pufferfish's Skills is required. Create, NeoVitae, Thaumaturge, Cog & Cultivar, Right Click Harvest and Ponder are optional: what needs a missing mod does
nothing, and tree files that mention it still load.

## Rewards

| Type | Data |
|---|---|
| `kskills_perks:perk` | `{"perk": "riposte", "level": 1}` |
| `kskills_perks:attribute` | `{"attribute": "minecraft:armor", "value": 2, "operation": "add"}` (`add`, `multiply_base`, `multiply_total`) |

Both accept `"while_tags"` and `"unless_tags"` (a string or a list): the reward only works while the player carries every
while-tag and none of the unless-tags (`/tag`, quests, KubeJS). Re-checked once a second.

### Perks new in 2.0.0 and 2.1.0
Numbers are the defaults; change them in `kskills_perks-common.toml`.

| Theme | Perks |
|---|---|
| Melee | `shockwave` hard landings hurt and throw back enemies · `charge` +50% after 1.5s of sprinting · `riposte` +40% within 3s of being hit · `grudge` +5% per hit in a row on one target, up to 30% · `unbroken` halves a hit over half your health, once a minute |
| Ranged | `pin` Slowness II · `high_ground` +25% from 4 blocks above · `stillness` +35% after standing still for 2s · `recover` 35% to get the arrow back · `threefold` every third hit in a row +75% |
| Engineer | `chute` mined drops go to the inventory · `machine_hum` tells you about overstressed Create networks and full millstones nearby (2.4.0; Haste before) · `deep_shift` +25% mining speed below y 0 · `heatproof` half fire damage · `tune_up` held tools repair near a turning machine · `batch_work` (2.3.0) 10% for one more of a machine part you craft (tag `kskills_perks:batch_work`) · `safety_rated` Create's machines can't hurt you, half explosion damage |
| Builder | `spare_parts` 10% to get the block back (tag `kskills_perks:spare_parts`) · `rhythm` Speed and Haste every 10 blocks · `sure_hands` 75% less fall damage holding a block · `site_lamp` Night Vision holding a light · `rigging` sneak in mid-air to fall slowly · `safety_net` (2.3.0) a deadly fall costs one held block and leaves half a heart |
| Farmer (2.1.0) | `crop_growth` 1-3 plants near you get extra growth ticks (radius 5/7/9; about 3x, 4x and 8x normal) · `harvest_moon` half as much extra growth again at night · `good_start` what you sow starts a third grown · `bumper_crop` 20% for a ripe crop's produce twice · `soft_step` no trampling near you, farmland within 7 blocks stays wet · `thrift` 35% to get bone meal back · `twins` 25% for a second baby · `rancher` babies grow three times as fast · `auto_replant` |
| Blood | `open_vein` damage taken adds EV to the Anima · `gleaner` kills fill a Spiritus gem · `debt` +25% below 40% health · `toll` +15% at full health for half a heart · `second_heart` Regeneration II below 30%, once a minute |
| Thaumaturgy | `scrubber` cleans flux · `grounding` half magic damage · `clear_head` shakes off three warp effects · `wellspring` kills give vis to the aura · `leyborn` Regeneration and Speed in a strong aura |

### Perks around machines (2.4.0)
`good_yield` millstones and crushing wheels near you sometimes make one more of their main result · `second_helping` the same for food in
furnaces and smokers · `tight_tolerances` millstones, crushing wheels, saws and mixers near you finish 50% faster at the same speed and
stress · `settled_in` ten minutes beside turning machines let these perks, `overclock` and `stoker` reach 8 blocks further.

### Perks without a skill
`/kskills_perks grant <players> <perk> [level]` gives any perk outside the trees, e.g. as a quest reward; `revoke` takes it back. It is saved
with the player.

### Reach
Y switches the reach bonuses of all skills off and on (gear keeps its own); the choice is saved with the player.

### Guns
With Creative Arsenal and Apothic Attributes, guns reload by `draw_speed` and shoot by `arrow_velocity`. `projectile_damage`
counts for bullets without help; `arrow_damage` doesn't. A shotgun blast is one hit, but `threefold`, `hex` and
`hunters_mark` count its pellets.

### Perks from 1.x
Still available: see `Perk.java`. They cover farming, machines, item magnet, hearth, ores, combat and movement (dash,
double jump, wall cling).

## Experience: `kskills_perks:activity`

```json
{"type": "kskills_perks:activity", "data": {
  "activity": "infusion_craft",
  "id_prefix": "thaumaturge:",
  "max_per_minute": 100,
  "variables": {"n": {"operations": [{"type": "kskills_perks:get_amount"}]}},
  "experience": "min(80, 15 + n / 8)"
}}
```
`id_prefix`, `max_per_minute` and `variables` are optional. Fractions are saved up per player, so `n / 200` works.

| Mod | Activities |
|---|---|
| any | `advancement` (with `id_prefix` one mod's advancements, e.g. `create:`), `block_placed`, `block_mined` (amount: hardness), `block_experience` (amount: experience the block dropped), `crop_harvested` (ripe crops only, broken or right-clicked), `animal_bred`. The last two give an amount of 1 that falls towards 0.2 the more of the same kind the player did lately |
| any (2.3.0) | `ore_mined` (blocks in `#c:ores`) |
| any (2.2.0) | `biome_discovered`, `structure_discovered` (1 for a new kind, 0.3 for another of a known kind), `dimension_discovered`, `area_explored` (squares of 64x64 blocks): once per player, saved with the player. `stat`: another mod's custom statistic rose, e.g. `id_prefix` `lootr:looted_stat` |
| Hephaestus | `tool_forged` (not repairs), `casting_taken` (by hand) |
| Forbidden & Arcanus | `forge_ritual` |
| Cog & Cultivar | `plant_discovered`; its crops count for `crop_harvested` by species, and for the farmer perks |
| Thaumaturge | `research_stage`, `research_completed`, `theory_learned`, `aspect_discovered`, `item_scanned`, `entity_scanned`, `other_scanned`, `crucible_craft`, `infusion_craft`, `arcane_craft`, `spell_cast`, `taint_kill`, `rift_collapsed`, `warp_gained`, `golem_built` |
| NeoVitae | `self_sacrifice`, `mob_sacrifice`, `altar_craft`, `ritual_activated`, `imperfect_ritual`, `array_craft`, `sigil_used`, `forge_craft`, `tabula_craft`, `spiritus_gained`, `sentient_armour_level`, `dungeon_room` |

What the id and the amount are for each: `xp/Activity.java`. Only what a player does in person counts; machines, hopper-fed
altars and idle rituals pay nothing. `-Dkskills.debugActivities=true` logs every activity and what it paid.

Don't name another mod's stat or damage type in `puffish_skills:` sources: when that mod is missing, none of the trees load. Use
the `stat` activity, or a tag with `"required": false` entries (see `tools/gen_trees.py`).

To add a mod: a line in `Activity`, then `Activities.report(player, activity, id, amount)` from an event listener in
`compat/`, or from a mixin in its own `kskills_perks.<mod>.mixins.json` with `requiredMods` in `neoforge.mods.toml`.

## Ponders
With Ponder and Thaumaturge installed: Salis Mundus, Research Table, Crucible, Infusion Altar and Essentia Smelter have Ponder
scenes. Code in `client/ponder/`; schematics from `tools/gen_ponder_schematics.py`; scene text must also be in `en_us.json`
(`tools/ponder_lang.py`).

## Thief (2.5.0)
Three levels of one perk. Put three skills in any tree, each with its own level; the highest one counts:

```json
{"type": "kskills_perks:perk", "data": {"perk": "thief", "level": 1}}
```

Sneak and right-click a mob with an empty hand to steal one random thing it wears or holds, as it is. Chances (`thief_chance`, 20/60/90%),
the wait after getting caught (`thief_cooldown`, 10 s) and `thief_one_per_mob` are in `kskills_perks-common.toml`. Never from bosses, pets
or gear with a drop chance of 0. Tags: `kskills_perks:cannot_rob` (entity types), `kskills_perks:cannot_steal` (items).

## Building
Java 25. Copy the jars named in `libs/README.txt` into `libs/`, then `./gradlew build`.

Server tests: `./gradlew runPackGameTestServer` runs `devtest/PerkTests` in the pack copied to `run/pack` (its mods, config and
kubejs, without this mod and without JourneyMap, which crashes on test servers); `-Ppack=small` uses `run/small`. They need the eight `kskills` trees, which `tools/gen_trees.py` writes for a pack. Not in the jar.
`tools/client_shots.sh` boots a hidden client and photographs the trees.
