#!/usr/bin/env python3
"""Syncs ponder scene text into src/main/resources/assets/kskills_perks/lang/en_us.json.
Ponder reads scene text through I18n (kskills_perks.ponder.<scene>.header / .text_N, N counting text() calls per scene
in program order), so the strings in client/ponder/*Scenes.java must also be in the lang file. Re-run after editing
a scene; it replaces every kskills_perks.ponder.* key."""
import json, re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
LANG = ROOT / "src/main/resources/assets/kskills_perks/lang/en_us.json"
SRC = ROOT / "src/main/java/com/kragnoth/kskillsperks/client/ponder"
STR = r'"((?:[^"\\]|\\.)*)"'

def main():
    keys = {}
    for f in sorted(SRC.glob("*Scenes.java")):
        scene, n = None, 0
        for m in re.finditer(r'scene\.title\(' + STR + r',\s*' + STR + r'\)|\.text\(' + STR + r'\)', f.read_text()):
            if m.group(1) is not None:
                scene, n = m.group(1), 0
                keys[f"kskills_perks.ponder.{scene}.header"] = json.loads(f'"{m.group(2)}"')
            else:
                n += 1
                keys[f"kskills_perks.ponder.{scene}.text_{n}"] = json.loads(f'"{m.group(3)}"')
    lang = json.loads(LANG.read_text())
    lang = {k: v for k, v in lang.items() if not k.startswith("kskills_perks.ponder.")}
    lang.update(keys)
    LANG.write_text(json.dumps(lang, indent=2, ensure_ascii=False) + "\n")
    print(f"{len(keys)} ponder keys")

if __name__ == "__main__":
    main()
