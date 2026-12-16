#!/usr/bin/env python3
"""Validate the recovered ULTIMATE LARP module catalogue without building the mod."""
from collections import Counter
from pathlib import Path
import csv

path = Path(__file__).resolve().parents[1] / "src/main/resources/ultimate_larp/modules.tsv"
with path.open(encoding="utf-8", newline="") as stream:
    rows = list(csv.DictReader(stream, delimiter="\t"))

ids = [row["id"] for row in rows]
assert len(ids) == len(set(ids)), "Duplicate module IDs found"
assert all(row["id"] and row["name"] and row["collection"] for row in rows), "Blank required field"
for row in rows:
    assert row["editions"] in {"BOTH", "FULL_ONLY"}, (row["id"], row["editions"])
for collection in ("NOVA", "BUNNY"):
    entries = [row for row in rows if row["collection"] == collection]
    assert entries, f"No {collection} entries found"
    assert all(row["editions"] == "BOTH" for row in entries), f"{collection} contains a non-BOTH entry"
full_only = [row for row in rows if row["editions"] == "FULL_ONLY"]
print(f"Validated {len(rows)} entries: {Counter(row['collection'] for row in rows)}")
print(f"Nova + Bunny BOTH compatibility: PASS; FULL-only entries: {len(full_only)}")
print(f"Unverified labels: {sum(row['status'] == 'unverified' for row in rows)}")
