# Adventure chapter level standard — GH-V48-B5B

## Revised owner direction — December 6, 2026

Supersedes the November 25 working target of 12 levels per chapter. Grid Hunt Beta 1 is intended to be a substantial, self-contained game with enough longevity for the owner to focus on other projects while Beta 2 develops gradually from feedback and refinements.

- Working target: 24 meaningful authored levels per chapter, three chapters per world, 72 levels per world, 144 across Little Woodland and Whispering Coast if both reach acceptance.
- Do not advertise these counts as implemented. Current content inventory, actual level definition, maps, clues, difficulty, and publication scope must be verified.
- The owner explicitly accepts resetting their existing unreleased internal QA campaign progress to facilitate retesting. A complex migration solely to retain that experimental progress is no longer a blocker. Do not remotely delete actual saves, reset unrelated preferences or qualifications, alter signing identity, or silently reset future public player saves. Prefer an explicit scoped development reset or versioned namespace if needed; preserve stable authored identities where practical. From first public Beta 1 onward, normal player-save compatibility is a release requirement.
- Prioritize campaign depth, varied skills, replayable Quick Play and Custom Play, and complete onboarding before new peripheral systems.
- A level is an independently meaningful playable puzzle with a clear answer contract, not merely an inflated count of clicks or repeated identical objectives.
- No new world publication, merge or storefront release implied by this planning decision.

## Proposed 24-level chapter pacing

1–4: orientation and introduction of the chapter's location and skills.
5–8: grid and landmark interpretation with useful variation.
9–12: reverse reading, directional reasoning and clue combinations.
13–16: increasingly independent exploration and mixed objectives.
17–20: advanced application and more demanding multi-clue puzzles.
21–24: synthesis, narrative discoveries and satisfying chapter conclusion.

Adapt this progression per chapter and region; do not force identical templates or unsupported mechanics. No mandatory time pressure. Author coherent clues, stable IDs, map bindings and verifiable answers. Use level selection/checkpoints and preserve legitimate progression. Review map capacity before adding objectives; expand meaningful landmark/terrain content rather than padding repeated squares. Existing four-objective chapters remain development inventory pending expansion. Assess actual playtime and replay variety before release.

## Owner clarification — chapter identity, mission range and longevity

Twenty-four levels is a working content-depth target, not a quota to fill with repetitions. Give players time to enjoy each chapter's theme, establish familiarity with terrain and landmarks, and experience a coherent journey before advancing. Balance objective types, mission length, challenge, clue complexity and atmosphere independently. A level is a meaningful mission and may contain multiple objectives; do not conflate level and objective counts.

Use a varied difficulty rhythm with approachable introductory missions, moderate application, occasional harder challenges, recovery/breather missions, and a satisfying conclusion. Avoid monotonic difficulty, compulsory time pressure, filler, identical mission templates, or repeated solutions disguised by wording. Vary mission duration: short discoveries, standard hunts, and longer connected expeditions. As a provisional authoring mix per 24-level chapter, consider 6 short, 12 standard and 6 extended missions, with approximate playtime targets 1–3, 3–6 and 7–12 minutes respectively; calibrate by actual playtests rather than advertising estimates. This mix is a design proposal, not a rigid quota or implemented mechanic.

Use existing validated mechanics first: grid plotting, reverse references, landmark identification, checklist, mixed objectives and directional reasoning where supported. Introduce additional mission types only with authored answer contracts and independent acceptance. Give each chapter its own narrative arc, landmark selection, terrain, clue variety and discovery milestones; avoid forcing every chapter into the same pacing template. Assess thematic coherence, actual mission completion times, frustration, replay interest, accessibility and overall content fatigue alongside correctness. Preserve offline play and meaningful progress; no artificial grind.

## Owner clarification — story-driven chapter identity

The expanded 24-mission chapter target also creates room for coherent chapter adventures, narrative development, purposeful tasks, and brainstorming distinct future themes. Treat World → Chapter → Mission → Objective as separate design layers. Worlds establish environment and atmosphere; chapters have a central expedition purpose and their own narrative arc; missions advance that arc or provide meaningful supporting assignments; objectives specify validated playable actions. Do not equate objective count with mission count.

Prefer lightweight environmental storytelling, field notes, expedition briefings, journal discoveries, recurring landmarks and connected tasks over mandatory lengthy dialogue or cutscenes. Individual missions should have understandable purpose beyond solving an arbitrary grid reference. Allow discoveries to inform later missions where fair, without requiring players to memorize undocumented clues. Include setup, exploration, complications, meaningful discoveries, resolution and a satisfying conclusion; vary structure by chapter. Preserve replayability and optional assistance. Keep narrative context concise and accessible, with clear actionable puzzle instructions and no invented mechanics presented as available.

Brainstorm future chapter themes and worlds in a separate concept backlog before selecting or publishing them. Illustrative concepts: forgotten woodland trail, expedition logistics and surveying, lighthouse keeper/coastal navigation, mountain ridge expedition, old mill mystery. These are unapproved concepts, not renames of existing authored chapters or commitments to new Beta 1 worlds. Inventory current campaign stories first, then prepare chapter briefs with setting, purpose, narrative beats, mission mix, difficulty/duration range, authored landmarks and answer contracts. Resolve cumulative regression failures before implementation and independently validate content before release.

## Execution order

Resolve current cumulative QA failures first (run 47594468585: external Maven HTTP 429, Academy Adventure destination assertion, Quick Play completion visual assertion; 91/93 instrumentation passed). Inventory existing classic and expanded content; decide level model and scoped pre-release reset strategy, author in batches of six, validate answers and difficulty, then run complete Android acceptance. Maintain hub release/signing/asset safeguards, original soundtrack integration and physical playtest requirements.

## Historical standard (superseded scope; retained for provenance)

# Adventure chapter level standard — GH-V41-B

Owner direction 2026-11-25: eventually each chapter should contain at least 10 or 12 levels. Working target: 12 independently meaningful puzzle levels per chapter; minimum 10 for a mature chapter. Three chapters per world gives a target of 36 levels per world, 72 across Woodland and Coast. Current four-objective chapters are development scope, not the final content target.

## Design
- A level is one authored puzzle with a stable objective ID, an explicit answer contract, and a journal discovery or useful feedback. Do not pad with repeated answers or artificial waits.
- Proposed 12-level arc: 1–3 orientation and recall; 4–6 landmark and grid interpretation; 7–9 directional reasoning and combined clues; 10–12 synthesis and chapter conclusion. Adapt to each chapter's story, map and accessibility needs.
- Preserve existing four objectives and journal discoveries. New content should feel coherent with the chapter, not like a disconnected appendix; author and review all clues before publication.
- Use varied modes appropriate to the map, no invented marker or feature dependencies. Golden marker data must be authored and validated per map. Avoid mandatory time pressure.

## Save compatibility gate
Existing saves are integer objective steps in chapter-specific namespaces. Simply changing a four-objective chapter to twelve changes the meaning of completion and may relock downstream chapters. Never ship that change directly.
- Preserve stable chapter and objective identities. Never reorder or insert before existing progress without a tested explicit migration.
- Recommended approach: preserve legacy completion as a durable earned entitlement and track expansion progress separately, with a versioned migration plan. A completed legacy chapter stays completed for unlock purposes; additional levels remain optional until a new-player policy is approved. An incomplete legacy chapter retains its earned objectives, and no downstream access already earned is removed.
- Do not implement or write migration data yet; first design exact semantics, UI labels, schema and rollback behavior. Read existing saves without mutation until approved. Test every old step 0–4, malformed/missing data, completed downstream chapters, restart and signed install-over, including all eleven baseline preference maps.
- No automatic expansion of Beta 1 scope, no public release or merge without owner approval.

## Sequence
Finish map/scene binding and coastal runtime foundations, then build a level-selection and progress model and expand content in reviewed batches. Do not publish a twelve-level count until all twelve actual puzzles exist and pass answer and UI tests.
