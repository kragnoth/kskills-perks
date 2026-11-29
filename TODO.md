# TODO

- **Night vision toggle (Hollowed set).** The Hollowed set's 4-piece bonus gives permanent Night Vision
  (Hallmarked set bonus, `kubejs/data/dying_world/sets/hollowed.json` in the pack). Add a keybind (client -> server
  packet) that toggles it per player: while off, suppress/strip the set's night_vision effect; keep the choice in
  player data so it survives relogs and death. Show the state in a short action-bar message on toggle.
