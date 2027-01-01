# 2027-01-01 — REDDRAGON07 — ME from raw ingredients

**Status** · Single-player acceptance

**Branch** · main from `818978aa3c65026507a2a39ba30dfc52fdb11967`

**Build** · `NewWorldCore-1.21.1-NeoForge-0.5.107.0-alpha-machine-ports.jar` · SHA-256 `38e6fac9e991c82c5cb572cb9c9a76db933d8272108064105d0419e320f157dd`

## User goal

Order 64 Köprü Sandviçi once at the ME terminal. Start from wheat, raw salmon and hydroponic carrots grown after the order.

## Starting state

Clean main, fetch and fast-forward check passed. The desktop instance passed `tools/test-newworld-instance.ps1` on NeoForge 21.1.268 with 320 pins and 312 active JARs. The previous [machine check](2027-01-01_desktop_machine_ae2.md) used prepared ingredients. Ran the full pack with AE2 19.2.20 in separate disposable ship copies with one test-only observer and setup mod. Kept the owner aboard, cleared three old test beds, and used creative AE power for the grids. The devices paid ship FE.

## Decisions

- Three hobs, one sink, one shared blocking provider serving four lamp-lit trays. Reserve one carrot per tray. A separate filtered import bus and write-only storage bus pair returns each seed to its source. Keep seed stock out of the main system.
- Count only the product face for the carrot pattern. Require the server CPU to return idle, the client to show 64, every raw and intermediate SKU to be depleted, and every tray to hold one seed. The client used the ME terminal's AUTO_CRAFT, amount and confirmation menus. The server observed work, with no direct crafting calls, manual replenishment or timer edits after submission.
- Sprint the integrated server after 300 ordinary ticks. Record game ticks and the equivalent at 20 TPS separately from elapsed time. The 100-tick sampling interval limits timing precision.

## Changes

Updated the player wiring guide, terminal captures, maintenance procedure, roadmap, memory, handoff and index. No runtime changes. Personal worlds, profile, JARs and lock remain untouched. No laptop sync.

## Verification

### Passed

- First completed job with a dedicated cable for kitchen providers. The main network held 64 sandwiches and 64 empty buckets at tick 58,700. The trays contained one seed carrot and 16 empty bottles each. The CPU was idle. Normal speed equivalent 48 min 55 s. Elapsed time with sprint 103.5 s.
- Repeated on a fresh copy with four extra glass-only import buses on the lamp tops. At 58,700 ticks (106.2 s with sprint), the CPU was idle. ME held 64 sandwiches, 64 glass bottles and 64 buckets. Each tray had exactly one carrot in its input and no returns. Each completed 16 harvests. Kitchen devices and all four monitored food counts in the player bag were empty. Captures are from this second job.
- Both live plans used 1,168 bytes each. Checked the .107 hash in both clients. A local log checker verified one real order per run, monotonically increasing stock bounded by actual harvests, terminal receipt and fees. Each job had 64 successful charges each of 100, 150 and 450 FE plus 192 charges of 300 FE (64 salmon, 128 growth stages). Total 102,400 FE each, excluding AE power and unrelated ship loads.

### Failed and investigated

- The initial fixture showed only the carrot pattern. No order started. Moving the drive and CPU off the provider branch and connecting that branch by cable directly to the controller made all five outputs craftable. No change to the pack.
- AE2 Crafting Time reported 15 delayed-carrot messages per completed run. The reported intervals were shorter than the three-minute growth cycle. No stalls, no manual intervention, warnings still enabled.

### Not tested

Power interruptions, offline owner, unloading, multiplayer, unsprinted wall time, long-term throughput and powering the AE grids from a survival setup.

## Next executable step

Repeat with a survival power source, interrupt the grid while a crop is growing, reload and reconcile ingredients, seeds, vessels and CPU state after power returns.

## References

[Wiring and screenshots](../../docs/Gemi_Mutfagi.md#hammaddeden-tek-sipariş) · [Repeat procedure](../../tools/chapter1/README.md#repeat-from-raw-stock) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md)
