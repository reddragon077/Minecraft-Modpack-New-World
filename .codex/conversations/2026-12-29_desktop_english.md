# 2026-12-29 — REDDRAGON07 — English player guide

Status • Documentation verified on `main` from `4d017c60e15cb16e0b0d3be94b4b58df4bc8b26a`.

## User goal

Give English-speaking modpack authors a way to review the opening, ship systems and first jump.

## Starting state

Casting .87 shipped a Turkish introduction and 13 screenshots. Both builds are unchanged.

- `NewWorldCore-1.21.1-NeoForge-0.5.87.0-alpha-casting.jar` (3919453 bytes) SHA-256 `62acbd3ecf4c12d5a2a29abe1eea6012ebaeaf4045d0f67305ad05d9a59989ef`
- `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.21-Voyage.jar` (4781299 bytes) SHA-256 `cf4b6d582c76775843235b9ef552710997ac3e8077421c8bd9092dba439819dc`

## Decisions

Keep Turkish as the default. Explain the labels readers see in the Turkish screenshots. No game translation, new binaries or changes to either installation.

## Changes

Added [README_EN.md](../../README_EN.md), reciprocal language links, an entry in the documentation index and a note in the roadmap. Updated project memory and handoff.

## Verification

### Passed

PowerShell `ConvertFrom-Markdown` rendered both guides. Checked reciprocal navigation, 38 local references, 13 images, six tables and two expandable sections. Cross-checked player instructions against the ship, casting, warp and installation guides.

### Failed

None in the documentation checks.

### Not tested

No new runtime tests. The [Casting validation record](2026-12-29_desktop_casting.md) still applies.

## Next executable step

Check first-time reader feedback on the ship tour and the preparation required for the first jump. The open survival test remains on the [roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md).

## References

[Turkish overview](../../README.md) · [Gallery](../../docs/Galeri.md) · [Handoff](../HANDOFF.md)
