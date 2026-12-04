# GH-V47-F — Shared GridMates soundtrack decision

Owner direction, 2026-12-03: reuse Crossroads' soundtrack in Grid Hunt; Sudoku and Word Search form the other shared soundtrack pairing. Preserve independent offline games, settings and game-specific sound cues. Do not create a second exploration album.

## Reference and source boundary
- Reference: EdenP-Development/GridMates-Crossroads, branch feature/beta-audio-02-runtime-soundtrack, draft PR #126.
- Inspected TabletopSoundtrack.kt, CrossroadsAudio.kt and docs/BETA_AUDIO_OWNER_BUILD.md.
- Crossroads source QA 1130 passed; production soundtrack packaging, owner signing and physical acceptance are explicitly not confirmed in its handoff.
- Shared Tabletop Strategy v0.1 runtime order:
  1. tabletop-05 — Tabletop Treasury — tabletop_05.m4a
  2. tabletop-01 — Whimsy in the Woods — tabletop_01.m4a
  3. tabletop-02 — Tabletop Adventure — tabletop_02.m4a
  4. tabletop-03 — Race Across the Map — tabletop_03.m4a
  5. tabletop-04 — Cozy Woodland Path — tabletop_04.m4a
  6. tabletop-06 — Tabletop Discovery — tabletop_06.m4a

## Integration direction
Reuse the same six privately maintained audio masters and pinned member hashes; no public raw audio commits, private archive locators or keys. Preserve source-only QA builds, fail closed for soundtrack-equipped distribution candidates if required assets are absent, compressed, unexpected or hash-mismatched. Confirm rights for reuse and distribution. No soundtrack bytes imported by this checkpoint.

Adapt the existing Crossroads MediaPlayer/AudioFocusRequest and SoundPool architecture to Grid Hunt, not its dice/match logic. Separate music and effect volumes, manual pause, track selection, sequential/shuffle/repeat, lifecycle/focus interruption, bounded streams, silent missing-asset QA behavior. Keep random playlist independent of puzzle generation and preferences isolated from saves. Grid Hunt cues: selection, accepted discovery, completion; avoid intrusive wrong-answer effects. Audit the actual private packaging contract and approved build route before owner signing. Do not publish or merge without authorization.
