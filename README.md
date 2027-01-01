# Kragnoth's Skill Perks (kskills_perks)

Companion mod for the Gearwright's Hollow skill tree (Pufferfish's Skills 0.19+, NeoForge 1.21.1). MIT.

## Reward types

| Type | Data |
|---|---|
| `kskills_perks:perk` | `{"perk": "hex", "level": 1}` - a keystone perk (see `Perk.java`) |
| `kskills_perks:attribute` | `{"attribute": "minecraft:generic.armor", "value": 2, "operation": "add"}` (`add`, `multiply_base`, `multiply_total`) |

Both accept `"while_tags"` and `"unless_tags"` (a string or a list): the reward only works while the player carries every
while-tag and none of the unless-tags. Re-checked once a second. Tags can come from `/tag`, quests, KubeJS or other mods
(Wasteland Vision 0.24+ tags players `wv_<vision>` while a vision is on).

```json
{"type": "kskills_perks:perk", "data": {"perk": "soul_siphon", "while_tags": "wv_occult_foundry", "unless_tags": "gh_escaped"}}
```

## The Hollow (1.2.0)
Gearwright's Hollow's endgame state lives here, saved on the player (survives death): residue tier, held / released, days held,
Escapements made. It is mirrored to tags the pack reads: `gh_hollow_defeated`, `gh_escaped`, `gh_residue_1..n` (quests may still
add `gh_residue_<n>` tags; the highest is taken in). Holding / releasing also runs `/wastelandvision lock|release`.

- `/kskills hollow status|defeat|hold|release|tier|escapements|reset <player>` (op 2; each returns a number for scripts).
- While a player sees the Foundry (`vision_tag`): Foundry Residue from deepslate and undead by tier, Foundry Revenants at tier 5,
  Distilled Residue for released players, the locked-only Hallmarked uniques for held players.
- Friendly/neutral spawns near a player may come up *taken* (tag `gh_hollow_taken`, which a Mob Rules rule turns hostile):
  chance by tier + per day held, capped.
- Hollowed Hallmarked gear goes cold on released players (armor and Curios slots emptied into the inventory; held weapons weaken).
- A small Hollow meter left of the hotbar while the chance is above 0.
- Everything is in the `[hollow]` section of `kskills_perks-common.toml`.

## Corruption visions (1.5.0)

`[corruption_visions]` (off by default). Every `interval` ticks each player's levels are read:
- **thaumic** = Thaumaturge warp (permanent + normal + temporary), plus `flux_boost` x the flux saturation of the chunk they
  stand in once their own warp is at least `flux_min_warp` (flux alone never triggers it)
- **vitae** = NeoVitae soul network LP

Past `*_on` the player is locked into that vision (Wasteland Vision's per-player lock); below `*_off` the lock lifts and the
vision switches off. Both past: the one further past its threshold wins. Op locks and releases are never touched.
Thaumaturge, NeoVitae and Wasteland Vision are all optional (reflection).

## Ponders (1.7.0)
With Create 6 (its bundled Ponder library) installed, items from other mods get Ponder scenes: hold **[W]** over the item
in JEI or the inventory, as with Create's own items. Thaumaturge (when present): Salis Mundus transmutations, the Research
Table, Crucible alchemy, the Infusion Altar and the Essentia Smelter. Code in `client/ponder/`; schematics are made by
`tools/gen_ponder_schematics.py`; scene text must also be in `en_us.json` (`tools/ponder_lang.py` syncs it from the
`text(...)` calls). Ponder and Thaumaturge are optional dependencies.

## Create flux (1.8.0)
`[create_flux]` (enabled, empty list by default). List recipes as `"recipe_id=flux"` (a trailing `*` matches every
id with that prefix; first match wins). When any Create processing machine completes one of them, that much flux is
added to the machine's chunk through Thaumaturge's `AuraHelper.addFlux`. Basins count one per successful craft (their
simulated pass is ignored); belt/ground processing counts per item; a player applying an item by hand counts nothing.
Needs Create 6 and Thaumaturge; without either the feature does nothing.

## Thief (1.9.0)
Three levels of one perk. Put three skills in any tree, each with its own level; the highest one counts:

```json
{"type": "kskills_perks:perk", "data": {"perk": "thief", "level": 1}}
```

Sneak and right-click a mob with an empty hand to steal one random thing it wears or holds, as it is. Chances (`thief_chance`, 20/60/90%),
the wait after getting caught (`thief_cooldown`, 10 s) and `thief_one_per_mob` are in `kskills_perks-common.toml`. Never from bosses, pets
or gear with a drop chance of 0. Tags: `kskills_perks:cannot_rob` (entity types), `kskills_perks:cannot_steal` (items).

## Building
Put `puffish_skills-0.19.2-1.21-neoforge.jar` and `ponder-neoforge-1.0.82+mc1.21.1.jar` (from Create 6.0.10's
`META-INF/jarjar/`) in `libs/`, then `./gradlew build`. Bump `mod_version` in `gradle.properties`
for every change.
