# 2027-01-01 — REDDRAGON07 — ME power cut and reload

**Status** · Verified on the integrated server

**Branch** · main from `f21e47fb61a353522f51a0c2e37970c5e313067f`

**Build** · `NewWorldCore-1.21.1-NeoForge-0.5.107.0-alpha-machine-ports.jar` · SHA-256 `38e6fac9e991c82c5cb572cb9c9a76db933d8272108064105d0419e320f157dd`

## User goal

Continue the saved plan. Complete the [next raw-stock test](2027-01-01_desktop_me_harvest.md#next-executable-step) without a second order.

## Starting state

Clean main. Fetch and fast-forward check passed. Desktop verification passed with 320 pinned entries, 312 active JARs, NeoForge 21.1.268 and AE2 19.2.20. The two isolated, instrumented clients matched the desktop core hash. Each opened a disposable copy.

## Decisions

- Switch the owner to survival after constructing the rig. Supply three vibration chambers on the main network and one per seed loop with coal blocks. The four isolated loops have cells. Ship FE and seed return power remain available.
- Submit one real terminal order from raw stock. Use ordinary growth and processing costs. Sprint the integrated server after the first 300 ticks. The test observer saves the starting tick, bag counts, link ID, harvest counters and tray descriptions for comparisons only. AE2 and the machines persist their own state.

## Changes

Added the two-log verifier in `tools/chapter1/check_me_restart.py`, instructions in the tools README and recovery guidance in the galley guide. No machine changes. Kept the local test harness and saved worlds outside Git.

## Verification

### Passed

- One non-simulated 1,168-byte plan. Four sandwiches and four first harvests at tick 4,700. Removed only the three main generators. The main buffer hit zero and the terminal went offline at tick 5,058. Saved at tick 5,158 with all four trays growing again. Clean server stop.
- Reopened that save offline with all tray stages and contents unchanged. Restored the generators at tick 5,241. At tick 5,300 the drive reported zero stock while reconnecting. At 100 and 240 ticks after power returned the crafting link, 4 delivered sandwiches, 60 bread, 60 cooked salmon, remaining inputs and outstanding amounts matched the cut.
- At tick 58,800 the server and client confirmed 64 sandwiches, 64 bottles and 64 buckets. The CPU was idle. All four trays had completed 16 harvests apiece and retained one seed each. No food reached the owner's inventory. The other machines were empty. At 20 TPS this is 49 minutes of simulated time, excluding the application restart.
- The two logs contain 64 charges each of 100, 150 and 450 FE plus 192 charges of 300 FE. Total 102,400 FE, excluding AE generation and other ship loads. `python -B tools/chapter1/check_me_restart.py` passed on these logs. Sixteen in-memory negative cases rejected missing evidence, duplicate submission, wrong link, changed stocks, wrong fees, missing returns and other inconsistent states.

### Failed

No failed order. The drive's transient zero was limited to reconnection. The earlier delayed-carrot messages did not appear in this run. Keep those warnings enabled.

### Not tested

A simultaneous loss of ship FE and all seed loops, owner disconnect on a running dedicated server, chunk unload, in-flight processing, fuel economy and multiplayer.

## Next executable step

Use a separate copy of the completed save. Take one sandwich from the grid and test the full eight-minute Yeryüzü timer and discovery notices.

## References

[Player guidance](../../docs/Gemi_Mutfagi.md#sipariş-sırasında-elektrik-kesilirse) · [Test procedure](../../tools/chapter1/README.md#cut-power-and-resume-the-order)
