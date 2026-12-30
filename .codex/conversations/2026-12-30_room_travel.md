# 2026-12-30 · REDDRAGON07 · Room travel

Planning note on `main` from `e4d382de493c9debb45ea61724fbb841b3ae8772`. Casting .87 remains unchanged.

## User goal and decision

Reduce walking time as ship corridors grow. Players should be able to teleport between rooms of the same TARDIS at a cost in both FE and WE. The tablet picker is a suggestion.

The player confirmed the cost rules after `c724eec`. At the same research level, longer trips consume more FE and more WE. For the same route, researching teleportation efficiency reduces both costs. The formula and discount rates remain open.

## Changes and verification

Added an unchecked item to the [roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md#gemi-içi-ulaşım) and updated the handoff, memory and conversation index. Desktop and GitHub were at the same revision before editing. No gameplay change, build or runtime test.

## Next design step

Compare short and long trips at the same research level. Repeat each route after research and check that both charges drop. Check that a blocked destination or insufficient FE or WE spends nothing.
