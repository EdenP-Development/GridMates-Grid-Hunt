# GH-V67 — Game-wide visual cohesion and acceptance

Owner direction, 2026-12-14: after planned feature and artwork integration, conduct a whole-game visual audit before the consolidated Beta 1 physical playtest. Everything should look and feel like one game. Do not turn this into repeated physical playtests or speculative redesigns.

## Scope
- All regions, maps, terrain, landmarks, decorations and zoom levels.
- Home, atlas, adventure selection, campaign journal, mission briefings and recaps, rewards, quick/custom play, Academy, settings, Music Corner, startup and dialogs.
- Portrait/landscape, small screens, accessibility and touch feedback.
- Typography, spacing, palette, illustration treatment, iconography, shadows, borders, animation and transitions.

## Acceptance
Use actual integrated Android screenshots and existing VisualCaptureTest/EDT visual evidence first; compare against established Woodland style and existing visual-language documents. Regional palettes may differ, but rendering style, UI hierarchy and recognizable silhouettes must remain cohesive. Check clipping, contrast, readability, touch targets, decorative clutter, landmark distinction (especially round pond versus reed pool), scale and terrain integration. Preserve canonical coordinates, puzzle answers, save schemas and offline behavior. Classify defects as blocking, polish or future; fix material defects and verify regression evidence. No automatic release approval. Physical visual and performance acceptance occurs in the consolidated owner playtest.

Coastal scenic sheet is a journal/postcard candidate only, not a map sprite or approved runtime asset. Preserve useful originals separately; do not silently introduce a conflicting style. Reuse hub ARTWORK_PIPELINE.md, SESSION_INITIALIZATION.md and existing visual QA infrastructure. No new redundant audit system required.

Status: owner-directed audit planned; not executed. Complete artwork/feature integration first.
