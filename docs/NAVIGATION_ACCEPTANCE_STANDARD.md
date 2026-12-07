# GH-V54-A — Navigation acceptance standard (P0)
Owner physical-device feedback, December 7, 2026: back and menu navigation are not convenient, straightforward or consistent where applicable (METT-TC); player must not depend on Android system navigation. Eleven owner screenshots show differing Home/Back/Atlas labels, overlapping classic/expanded routes, and screen-space constraints. Screenshots alone do not establish every broken transition.

## Commander's intent
Every screen offers a discoverable in-game exit or return appropriate to its purpose. Android Back is an equivalent convenience, not a prerequisite. Maintain accessibility, save preservation and future non-Android usability. Consistency of behavior is more important than identical buttons everywhere.

## Navigation contract
- Back returns to the logical preceding screen; nested overlay closes first. Home is an explicit destination, not a synonym for Back.
- Atlas selects world; world selects chapter; chapter selects/resumes mission. Resume bypasses menus. Continue advances only when appropriate.
- Gameplay exits preserve committed progress; confirmation only for destructive or genuinely lossy actions. Never silently reset or overwrite.
- Modal Close dismisses only that modal. System Back mirrors the appropriate in-game action.
- Prefer stable header placement and familiar arrow with readable label. Retain adequate touch target and accessibility semantics. No dependence on gesture-only controls.
- Quick Play, Custom Play, Academy, settings, Music Corner, map guide and journal require complete return paths.
- QA classic/expanded chooser is transitional; preserve independent saves and access during development; public consolidation requires migration acceptance.
- METT-TC adaptation: mission/purpose determines applicable destinations, environment/device and available screen space determine layout, player experience and accessibility determine clarity, time determines how quickly common routes can be completed. Do not add every button to every screen.

## Verification matrix
Audit actual route graph and state ownership before changing implementation. Test each entry route, on-screen Back and system Back equivalence, modal dismissal order, Home shortcut, resume from cold start, partially completed and completed missions, locked chapters, custom replacement cancellation, orientation and large text. Check both direct and indirect entry routes for Atlas/world/chapters, Settings/Music Corner/Map Guide, Quick Play/Custom Play, Academy, journal and QA lab. Verify no dead ends, loops or destructive writes. Capture actual screenshots and record device/build. Physical owner confirmation is required before closing P0.

## Sequencing
1. Inventory existing screen transitions and reproduce inconsistencies.
2. Establish logical parent/return destinations and shared header conventions.
3. Implement in small acceptance-tested slices; preserve QA785 baseline (run 47893214638).
4. Consolidate public campaign navigation after search-first campaign content is validated.
5. Publish reusable navigation lessons to Eden hub after verified resolution.
This document records a proposed contract, not implemented navigation fixes.
