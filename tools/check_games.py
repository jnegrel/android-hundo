#!/usr/bin/env python3
"""Checks every game file in app/src/main/assets/games: valid JSON, required fields, unique ids.
Run before committing a data change:  python3 tools/check_games.py"""
import json, pathlib, re, sys

root = pathlib.Path(__file__).resolve().parent.parent / "app/src/main/assets/games"
errors, game_ids = [], set()
# Icon names known to the app (app/src/main/java/no/jene/hundo/ui/Icons.kt).
ICONS = {"heart", "drop", "map", "frog", "anchor", "star", "spider", "heart-piece", "bottle",
         "tank", "missile", "bolt", "beam", "crystal", "ghost"}
for path in sorted(root.glob("*.json")):
    try:
        g = json.loads(path.read_text(encoding="utf-8"))
    except json.JSONDecodeError as e:
        errors.append(f"{path.name}: invalid JSON: {e}"); continue
    for key in ("id", "title", "platform", "categories"):
        if key not in g: errors.append(f"{path.name}: missing '{key}'")
    if g.get("id") in game_ids: errors.append(f"{path.name}: duplicate game id {g['id']}")
    game_ids.add(g.get("id"))
    cat_ids, item_ids, total = set(), set(), 0
    for c in g.get("categories", []):
        if c.get("id") in cat_ids: errors.append(f"{path.name}: duplicate category id {c.get('id')}")
        cat_ids.add(c.get("id"))
        if "icon" in c and c["icon"] not in ICONS:
            errors.append(f"{path.name}: unknown icon '{c['icon']}' in {c.get('id')} (known: {sorted(ICONS)})")
        if "color" in c and not re.fullmatch(r"#[0-9A-Fa-f]{6}", c["color"]):
            errors.append(f"{path.name}: color must be #RRGGBB in {c.get('id')}")
        for it in c.get("items", []):
            total += 1
            if not it.get("id") or not it.get("name"):
                errors.append(f"{path.name}: item without id/name in {c.get('id')}")
            if it.get("id") in item_ids: errors.append(f"{path.name}: duplicate item id {it.get('id')}")
            item_ids.add(it.get("id"))
    print(f"{path.name}: {len(cat_ids)} categories, {total} items")
for e in errors: print("ERROR", e)
sys.exit(1 if errors else 0)
