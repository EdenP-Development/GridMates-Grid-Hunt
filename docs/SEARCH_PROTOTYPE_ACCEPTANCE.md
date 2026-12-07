# GH-V52-F — Search expedition acceptance and formative playtest

## Evidence checkpoint
Source 6698c6ff1b1b00f72e27ed67ea12d2100bf286f9; [run 47881127850](https://github.com/EdenP-Development/GridMates-Grid-Hunt/actions/runs/47881127850).
Observed build job 146845949789 successful: update-policy checks, JVM tests, instrumentation compilation, debug and unsigned beta builds, package/signing checks, soundtrack-free source QA checks and rejection gates, startup and launcher artwork, artifact upload.
At checkpoint emulator job 146845950464 and signed install-over job 146848611792 were still running. Do not mark them passed until final exact-run evidence. Earlier run 47880321038 canceled after workflow guard correction. No release or public save change.

## Test scope
Internal Expanded Adventure > Search expedition lab. Four stages: 6x6 one discovery, 10x10 two, 12x12 three, 10x10 one. Temporary symbolic artwork. Existing campaign separate. Current prototype tests grid entry, sequential unlock and partial resume; actual search enjoyment, gesture usability, landscape and artwork remain unproven. Do not extrapolate timing to full campaign.

## Physical/formative playtest
Use an accepted QA APK only; record build/source, device, orientation, display/font size, prior experience. Include small phone and larger tablet where available. Play without answer key initially. For each mission record active time (exclude interruptions), wrong entries, zoom/pan use, whether target swatch was understood, visibility issues, hints requested (not implemented yet), completion/abandonment, challenge 1–5, enjoyment 1–5, desire to continue. Compare the milestone to the recovery stage: did pressure decrease while search still felt meaningful? Ask whether difficulty was from finding/ reasoning or reading/interacting. Try background/resume, rotation, back/reopen, keyboard open/closed, see all, edge targets and repeated play. Do not clear existing saves for testing. Use separate QA device/profile or explicitly scoped lab reset once available.

## Findings template
Mission | device/orientation | active minutes | errors | zoom/pan | visibility/control friction | challenge | enjoyment | next mission? | notes.
Distinguish observed behavior, player comment, hypothesis and verified fix. Small samples are formative, not representative. No production telemetry. No mandatory timer. No target completion-time claims from automated input.

## Next gates
1. Inspect exact Android and install-over results; fix only evidenced failures; preserve completed CI by avoiding concurrent source pushes.
2. Improve search lab presentation, replay, map navigation and graduated hints; validate independently.
3. Replace temporary glyphs with recognizable shared map/guide illustrations and meaningful terrain relationships; keep canonical coordinates.
4. Physical playtest and iterate before reauthoring Field Notes and scaling other chapters.
5. Separate release signing, soundtrack delivery and owner approval remain required.
