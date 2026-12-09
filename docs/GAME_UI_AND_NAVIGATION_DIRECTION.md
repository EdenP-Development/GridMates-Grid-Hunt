# GH-V54-D — Game-first UI and unified navigation direction
Owner direction December 7, 2026: streamline everything, make UI visually intuitive, and make menus and gameplay look and feel like a game. Prior owner feedback requires discoverable in-game navigation without depending on phone system Back. Apply METT-TC rather than uniform controls regardless of context.

## Intent
A cohesive illustrated exploration game, not a collection of utilities or development menus. Home prioritizes continue/resume, Adventure Atlas, Quick Play and Custom Play. Academy and Settings remain discoverable secondary actions. Atlas is the proposed canonical Adventure world/chapter gateway, not a competing Adventure menu. Regional modes may remain accessible where useful, without redundant mandatory steps. Keep existing QA classic/expanded routes isolated until content and migration acceptance; no premature publication of draft worlds.

## Visual and interaction requirements
- Preserve established woodland field-guide palette, illustrated parchment and readable typography; unify regional art direction without erasing individual world identity.
- Distinguish primary actions from secondary controls; reduce repeated copy, nested cards, redundant titles and needless transitions.
- Use familiar icons with readable labels where ambiguity exists, consistent header/return placement and minimum comfortable touch targets.
- Preserve map space; adapt portrait, landscape, tablet and large text. Never clip key controls merely to avoid scrolling.
- Use restrained feedback animations and existing sound cues where appropriate; avoid obstructing gameplay, honor audio and accessibility preferences.
- Home resume bypasses menus and preserves progress. Back returns to logical parent; explicit Home is a distinct action. Overlay dismissal precedes screen departure.
- Hide development experiments from public menus; keep a discoverable internal Grand Expedition demonstration as documented in CUSTOM_PLAY_AND_GRAND_EXPEDITION.md.

## Implementation order
1. Finish navigation correctness and parity tests for current routes.
2. Establish shared header/control conventions, compact Home and logical menu hierarchy.
3. Validate unified Atlas entry with published catalog, locked worlds, resume, independent saves and QA access. Preserve rollback until verified.
4. Optimize gameplay controls, search hints, replay and map area; capture device screenshots.
5. Grand Expedition demonstration and formative playtest, then campaign and later Custom Play redesign.
6. Publish applicable verified design/navigation lessons to Eden Development Standards.

## Acceptance
Test all onscreen exits, system Back equivalence, overlay order, resume and progress preservation, small phone/tablet, landscape, larger font, touch targets, and clear primary/secondary actions. Compare actual before/after screenshots; seek owner feedback. The proposed Home hierarchy is design direction, not an implemented layout. No release approval implied.

## Game-native screen navigation — owner clarification
Avoid webpage-like continuous vertical scrolling where it does not suit a game screen. Consider the Word Search shelf navigation as inspiration for thematic, bounded interactions, not a mandatory copied widget. Explore compass/radial selectors for small destination sets, illustrated world carousels with visible arrows and position indicators, chapter route maps with accessible node controls, and paged field journals. These are candidates, not approved layouts. Prefer one coherent visible decision per screen, stable navigation controls, explicit tap alternatives to swipes, and predictable Back behavior. Use scrolling for genuinely long content, large-text fallback, and appropriate configuration lists; never hide essential actions or force fixed-height clipping. Distinguish map pan/zoom from menu browsing. Prototype and compare alternatives on actual phone/tablet and landscape layouts; assess discoverability, number of taps, readability, responsiveness, accessibility, and visual game identity. Retain simple direct buttons when faster or clearer. Do not introduce wheel navigation merely for novelty. Document selected approach and acceptance evidence before broader rollout.

## Owner device screenshot review — December 8, 2026
Four owner screenshots show legacy stacked Home destinations, single-region Atlas with extensive unused vertical space, The Lost Supplies gameplay at 1/4, and illustrated Adventure route followed by repeated chapter cards. Chapter 1 complete, Chapter 2 1/4 visibly retained. Exact installed build not independently identified; Home is visually the pre-4aa5383 layout. No interaction or new-build acceptance inferred. Candidate refinements: make Home resume primary and consolidate competing Adventure entries; use large illustrated Atlas selection with explicit paging only when multiple regions exist; replace duplicated chapter card feed with selectable route nodes and one contextual chapter panel (retain locked status, replay, accessible explicit actions and large-text fallback); compact gameplay header and remove repeated clue instructions without losing useful context. Preserve map viewport and existing zoom controls. Apply shared hub toolkit/GAME_UI_NAVIGATION_STANDARD.md. Compare actual post-change captures before acceptance. QA796 at 01129d1, run 47970589926, all three jobs successful; compact Home commit 4aa5383 workflow 48229103305 completed successfully; physical visual acceptance separate.
