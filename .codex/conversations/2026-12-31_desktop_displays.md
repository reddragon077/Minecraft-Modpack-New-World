# 2026-12-31 — desktop — Bridge display concepts

Status • design preview verified, implementation pending

Branch • main, started at `fd78d455d7b9f7afe9f8a7ae1c0b2d731dd1d2fb`

## User goal and starting state

Pause laptop sync. Show three visual designs before implementing native bridge displays and retiring ComputerCraft. Desktop .94 and Doctor 5.8.21, [build hashes](2026-12-31_desktop_auxiliary.md) unchanged.

## Decisions and changes

Three Turkish panel mockups, prompt set and offline gallery in `docs/gorseller/kopru`. Added links to the hardware guide, roadmap, memory and handoff. Values and artwork are illustrative. The miner has its own switch and brake status. Keep the current owner checks, controllers and player layouts. No release files, saves or instances changed.

## Verification

- Clean main after git fetch and fast-forward check. Read the stock console NBT from the Doctor JAR with Python zipfile, gzip and struct. At template coordinates, the north-facing main display covers X 13–19, Y 22–27 at Z 51. Side displays cover Y 24–27, Z 37–41 at X 30 (navigation, facing west) and X 2 (mining, facing east). There are 82 monitor blocks, three labeled computers and 74 cable blocks.
- Compared the three saved PNGs byte for byte and checked the local five-file ZIP. Rendered the gallery in headless Chrome at 1500 × 810. The three panels fit side by side. No Minecraft build or game test for these concepts.

## Next executable step

Implement the displays against authoritative ship snapshots and preserve the existing tablet actions. In a staging profile, replace the template and test migration on a copy without overwriting player blocks. Remove the CC Lua resources from both forks, peripheral registration and loader dependencies, optional add-on Advanced Peripherals, runtime pins, configs and recipe hooks. Adapt the five optional quests preserving progression IDs. Verify fresh start, relog, disconnected state and brake release before deployment. Keep laptop sync paused.
