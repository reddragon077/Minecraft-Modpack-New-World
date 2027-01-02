"""Read a stopped solo world's Chapter 1 evidence without loading or changing it."""

import argparse
import json
import re
from pathlib import Path
from uuid import UUID

from quests import NS, QUANTITIES, ROWS, node, uid


def counter_map(text, name):
    """Parse only the flat ID -> long maps in the pinned FTB Quests save format."""
    sections = re.findall(rf"^\s*{name}\s*:\s*\{{([^{{}}]*)\}}", text, re.M)
    if len(sections) != 1:
        raise ValueError(f"Expected one {name} map")
    counts = {}
    for line in sections[0].splitlines():
        if not line.strip():
            continue
        row = re.fullmatch(r"\s*([0-9A-F]{16}):\s*(\d+)L\s*", line)
        if not row or row[1] in counts:
            raise ValueError(f"Unsupported or duplicate entry in {name}")
        counts[row[1]] = int(row[2])
    return counts


def load(world):
    players = list((world / "advancements").glob("*.json"))
    teams = list((world / "ftbquests").glob("*.snbt"))
    if len(players) != 1 or len(teams) != 1 or UUID(players[0].stem) != UUID(teams[0].stem):
        raise ValueError("Expected one solo player and a matching individual FTB save")
    advancements = json.loads(players[0].read_bytes())
    if not isinstance(advancements, dict):
        raise ValueError("Expected a Minecraft advancement map")
    team = teams[0].read_text(encoding="utf-8-sig")
    return advancements, counter_map(team, "task_progress"), counter_map(team, "completed")


def compare(advancements, progress, completed):
    passed, pending, failed = set(), {}, {}
    for key, parents, *_ in ROWS:
        task = uid("task." + key)
        record = advancements.get(NS + node(key), {})
        if not isinstance(record, dict):
            raise ValueError(f"Invalid advancement record for {key}")
        proof = record.get("done") is True
        amount = progress.get(task, 0)
        needed = QUANTITIES.get(key, 1)
        task_done = completed.get(task, 0) > 0
        quest_done = completed.get(uid(key), 0) > 0
        blocked = [k for k in parents.split() if not completed.get(uid(k))]
        if proof and amount >= needed and task_done and quest_done and not blocked:
            passed.add(key)
        elif proof and blocked and not (amount or task_done or quest_done):
            pending[key] = " ".join(blocked)
        elif proof or task_done or quest_done or amount >= needed:
            failed[key] = (f"advancement={proof}, progress={amount}/{needed}, "
                           f"task={task_done}, quest={quest_done}, unmet={blocked}")
    return passed, pending, failed


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("world", type=Path)
    parser.add_argument("--require", nargs="+", choices=[row[0] for row in ROWS], default=[],
                        metavar="KEY", help="Require these quest keys to pass, even if still locked")
    args = parser.parse_args()
    try:
        passed, pending, failed = compare(*load(args.world))
    except (OSError, ValueError) as exc:
        parser.error(str(exc))
    print(f"{len(passed)} matched, {len(pending)} waiting for prerequisites, {len(failed)} mismatches")
    for key, missing in pending.items():
        print(f"WAIT {key} needs {missing}")
    for key, reason in failed.items():
        print(f"FAIL {key} {reason}")
    for key in args.require:
        print("PASS" if key in passed else "MISSING", key)
    return int(bool(failed or set(args.require) - passed))


if __name__ == "__main__":
    raise SystemExit(main())
