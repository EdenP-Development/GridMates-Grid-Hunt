# GH-V53-A — Search landmark art and terrain standard

Development design checkpoint, not implemented artwork. Preserve active QA run 47881127850 on source 6698c6f; documentation-only change.

## Intent
Search through a coherent woodland environment, not a board of interchangeable badges. Maintain the existing warm field-guide art style, canonical world coordinates, north-up grid and optional survey presentation. Use map-specific art bindings with the same symbol/illustration in the map and target swatch. Do not reveal active targets via special scale, halos or contrast. Distinguish objects at normal and zoomed scales, including on small phones.

## Canonical prototype inventory
Existing four woodland landmarks retain artwork and coordinates. New features (medium 10x10 includes first eight; large 12x12 includes all sixteen):
| ID | Reference | Proposed recognizable silhouette |
| --- | --- | --- |
| forked-oak | 2339 | two trunks, broad split canopy |
| stone-arch | 3042 | open stone doorway |
| wooden-bridge | 2736 | plank deck, two rails |
| reed-pool | 3037 | irregular water edge with reeds |
| survey-cabin | 2343 | closed walls, pitched roof |
| fallen-log | 3140 | horizontal trunk with cut end |
| fern-patch | 2635 | several feather-shaped leaves |
| stone-cairn | 2744 | three stacked rocks |
| lookout | 2245 | elevated platform on legs |
| trail-shelter | 3144 | open-sided roof |
| round-pond | 2136 | round uninterrupted water edge |
| split-boulder | 3240 | two rock halves with visible gap |
| wildflower-bank | 2934 | clustered blossoms along bank |
| trail-gate | 2234 | two posts with horizontal gate |
| hollow-stump | 3245 | short trunk with visible hollow |
| water-wheel | 2142 | circular wheel with spokes |

## Visual layering and terrain
Ground and vegetation patches first, water and trails second, decorative scenery third, canonical landmarks last, grid and solved feedback above terrain. Keep landmark silhouettes unobstructed, particularly bridge, wheel, fern, cairn and boulder. Candidate terrain must be coherent: water-wheel adjacent to authored water, bridge crossing authored stream, gate connected to path; these relationships are design requirements, not current data facts. Author terrain geometry before writing clues that depend on it. Decoration is not a target unless promoted into canonical data. Avoid repeated decorative copies that could be mistaken for unique named targets.

## Delivery
Start with shared vector illustrations in the existing Compose DrawScope path; no new dependency, asset pipeline or external generated art required for initial experiment. Separate per-ID rendering and explicit allowlist; unknown IDs fail closed. Reuse same illustration in swatch. Preserve original four landmark sprites and published scenes. Test all 16 bindings plus existing landmarks, fit/zoom legibility, viewport clipping, portrait/landscape and target-neutral drawing. Capture actual emulator screenshots before owner review. Add detailed production art only after visual acceptance. This is a provisional implementation approach; physical playtest and owner feedback decide final style.

## QA sequencing
Do not push gameplay code to the active acceptance branch until its emulator job completes. Alternatively stage experimental rendering on a separate branch from the verified source, with no claim of acceptance until consolidated run. Existing chapter draft remains a prototype. No public release or save changes.
