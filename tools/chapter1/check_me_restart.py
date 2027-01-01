"""Reconcile the two instrumented client logs from the isolated 64-sandwich outage test."""
import argparse
from collections import Counter
from pathlib import Path
import re


def require(condition, message):
    if not condition:
        raise ValueError(message)


def events(log, prefix):
    return [s for s in log if s.startswith(prefix)]


def chain(text):
    require("CHAIN FAIL" not in text and "Machine paused" not in text, "probe or machine error")
    lines = [s.partition("CHAIN ")[2].strip() for s in text.splitlines() if "CHAIN " in s]
    require(lines and lines[-1] == "exit true", "missing clean probe exit")
    return lines


def once(lines, prefix):
    rows = events(lines, prefix)
    require(len(rows) == 1, f"expected one {prefix}, got {len(rows)}")
    return rows[0]


def time_of(row):
    return int(row.split("time=")[1].split()[0])


def check(first, second):
    before, after = chain(first), chain(second)
    for marker in ("SETUP DONE survival coal", "start bag 0/0/0/0", "client AUTO_CRAFT",
                   "client amount ", "client confirm ", "CPU accepted at "):
        once(before, marker)
        require(not events(after, marker), f"unexpected second {marker}")
    require("amount 64 " in once(before, "client amount ") and
            "newworldcore:bridge_sandwich" in once(before, "client amount "), "wrong order")
    require("simulation=false" in once(before, "client confirm "), "simulated order")

    running = once(before, "RUNNING ")
    cut = once(before, "CUT ")
    dark = once(before, "DARK ")
    save = once(before, "SAVE ")
    reopen = once(after, "REOPEN ")
    restore = once(after, "RESTORE coal at ")
    restored_at = int(restore.split()[3])
    restarts = events(after, "RESTART ")
    require(restarts and time_of(running) < time_of(cut) < time_of(dark)
            and time_of(dark) + 100 <= time_of(save) <= time_of(reopen)
            <= restored_at < time_of(restarts[0])
            and after.index(reopen) < after.index(restore) < after.index(restarts[0]),
            "missing sustained cut, save or restart")
    for row in (dark, save, reopen):
        require("online=false terminal=false buffer=0 " in row, "grid still powered")
    beds = re.compile(r"(?:north|east|south|west)=[12]\[[^\]]*]")
    require(len(beds.findall(save)) == 4 and beds.findall(save) == beds.findall(reopen),
            "growing trays changed on reload")
    job = once(after, "PASS SAME JOB ").split()[-1]
    require(re.fullmatch(r"[0-9a-fA-F]{8}(?:-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}", job), "missing crafting link")
    for row in (running, cut, *restarts):
        require("online=true terminal=true " in row and f" JOB {job} " in row,
                "wrong job or inactive terminal")
    inventory = cut.partition(" ME/CPU/await ")[2]
    require("bridge_sandwich=4/0/0" in inventory and "bread=0/60/0" in inventory
            and "cooked_salmon=0/60/0" in inventory
            and all(inventory == row.partition(" ME/CPU/await ")[2] for row in restarts),
            "ME, crafting CPU or outstanding counts changed on restart")

    # A disconnected drive can temporarily report zero. Only compare online samples.
    samples = events(before, "job ") + events(after[after.index(restarts[-1]):], "job ")
    previous = None
    for sample in samples:
        tick, stock, *counts = map(int, re.findall(r"\d+", sample.split(" busy=")[0]))
        require(len(counts) == 4 and stock <= sum(counts), "stock exceeds harvests")
        if previous is None:
            require([tick, stock, *counts] == [0] * 6, "non-empty starting stock")
        else:
            require(tick > previous[0] and all(a >= b for a, b in zip([stock, *counts], previous[1:])),
                    f"lost stock or harvests at tick {tick}")
        previous = [tick, stock, *counts]
    require(previous and previous[1:] == [64, 16, 16, 16, 16] and "busy=false" in samples[-1],
            "incomplete harvest or busy CPU")
    require(once(after, "PASS inputs ") == "PASS inputs cleared, CPU idle, player food 0/0/0/0, "
            "seeds 4, ME empty glass 64, ME buckets 64, harvest 64", "inventory mismatch")
    once(after, "CLIENT RECEIVED 64")
    require(once(after, "finish t=").startswith(f"finish t={previous[0]} "), "finish time mismatch")
    work = first.partition("CHAIN CPU accepted at ")[2] + second.partition("CHAIN finish t=")[0]
    fees = Counter(int(f) for f in re.findall(r"KITCHEN_FEE (\d+)", work) if f not in {"2000", "4000"})
    require(fees == {100: 64, 150: 64, 300: 192, 450: 64}, f"unexpected charges {fees}")
    return previous[0], sum(amount * count for amount, count in fees.items())


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("before", type=Path)
    parser.add_argument("after", type=Path)
    args = parser.parse_args()
    try:
        ticks, fe = check(*(p.read_text(encoding="utf-8", errors="replace") for p in (args.before, args.after)))
    except (ValueError, IndexError, OSError) as error:
        parser.error(str(error))
    print(f"PASS 1 job, 64 sandwiches, 64 bottles, 64 buckets, 4 seeds, {fe} FE, {ticks} ticks")
