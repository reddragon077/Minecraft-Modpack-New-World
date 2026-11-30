# 2026-11-30 — laptop — Portal black-screen diagnosis

Status: `candidate config fix applied; portal retest pending`
Branch: `main`
Starting commit: `96dc3d8fe8d903ec19f54748d149407e1a9f75b1`

## User goal / observed failure

User entered the updated world, opened the CelesTech Holotablet and supplied a working home-screen screenshot. Looking toward the portal then turned the entire world view black while the HUD, minimap, Jade block tooltip and held tablet remained visible. Portal world acceptance FAILED; this is separate from the previously fixed startup crash.

## Evidence and decision

- Existing Minecraft 1.21.1 / NeoForge 21.1.268; CelesTech 0.1.12-alpha (embedded 0.601.5), ImmPtl CE 6.1.3.1, Sodium 0.8.12, FFA 0.116.14. No JAR/version changes in this fix.
- Iris config has enableShaders=false. CelesTech config had [suavizado] activo=true. Its Suavizado.class references RenderLevelStageEvent.AFTER_LEVEL, Minecraft.getMainRenderTarget and PostChain. Its shader chain reads minecraft:main plus main depth, then writes back to main. This makes the post-process a strong candidate for the world-only blackout, not a proven root cause before retest.
- Published CF project 1817785 / file 9708108 targets this CelesTech/ImmPtl blackout. Downloaded only for inspection: celestech-immersive-portals-aeronautics-compat-0.3.1.jar, 3363 bytes, SHA-256 cf395ae54447ae6c3c82999fd12cb46d7485d65d2abe77bd6564646c2e487228. Its actual embedded name is Diagnostics v0.3.1; the website display title says 1.0.0. No Aeronautics dependency is declared. Code only registers client ticks and sets Suavizado.forzar=Boolean.FALSE via reflection; no Mixins or portal-renderer repair. The diagnostic JAR was NOT installed.
- Applied the equivalent existing CelesTech setting: config/celestech-client.toml [suavizado] activo=false. Single semantic boolean verified against hash-backed original; no speculative renderer/network changes alongside it. NewWorldCore/Doctor, worlds, cooldowns and Portal config untouched.

## Verification / preservation

- Before-change backup: backups/config-tests/portal-postprocess-20261130-01, original CelesTech/ImmPtl config plus current log. Config SHA-256 28b2416bae53daa9a50cf96f14e6c941e32a6f0be4fa4431429c92745f307ec4 matched backup. File-only diff check passed (true -> false, line-ending normalization ignored).
- User had closed the game normally at 10:18:00; config was changed at 10:18:42. A fresh launch is needed to evaluate the candidate, including clearing any in-memory smoothing override. The existing config watcher is enabled, but no live reload or visual success is claimed.
- World entry logged 10:11:39; KubeJS Server loaded 2/2 with 0 errors/warnings, added 82 recipes with 0 failed recipes. Broader EMI/JEI and stale emijeicompat recipe diagnostics exist; these are not evidence of a framebuffer failure and were not fixed in this scoped change.
- User screenshot confirms tablet HOME screen only, not every tablet application. Basic world entry is observed; full save/registry/portal/custom-ship compatibility is not accepted wholesale.

## Next executable step

User requested to relaunch, look at the same portal and report whether the blackout clears. If clear, test crossing and return while preserving tablet usability, then accept only that scope. If still black, keep this result as a negative experiment and isolate one other renderer path at a time with backups; do not install random patches or blanket-update the held Sodium/FFA versions. Keep Stage 12 feature state unchanged.

## Reference

[Published compatibility addon](https://www.curseforge.com/minecraft/mc-mods/celestech-immersive-portals-aeronautics); inspected local JAR is primary evidence for its actual behavior.
