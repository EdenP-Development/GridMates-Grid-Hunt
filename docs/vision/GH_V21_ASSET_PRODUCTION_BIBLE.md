# GH-V21 — Grid Hunt asset production bible
Owner-approved direction, 2026-11-24. Establish functional layouts first, then replace provisional programmatic illustrations with a cohesive original art library. Companion: GH_V20_VISUAL_LANGUAGE.md.

## Art direction
Cozy woodland field journal meets illustrated cartography. Warm parchment, muted forest and moss greens, bronze, ochre and cream. Soft hand-painted texture, gently imperfect ink outlines, restrained shading, clear silhouettes, friendly but not childish. Avoid military styling, glossy 3D, noisy textures, mismatched clip art and generic emoji. Existing QA238 artwork is a layout reference, not a final art-quality reference.

## Production inventory (ordered batches)
| Batch | Assets | Acceptance |
|---|---|---|
| A core UI | parchment texture, subtle wood/paper frames, button states, plaques, tabs, dividers | scalable borders, quiet surfaces, readable text, no baked labels |
| B tools | zoom in/out, fit, guide, clear, hint, more, home, journal, settings, confirm, lock, optional cardinal arrows | recognizable at 24dp; shared meaning and accessible labels |
| C woodland map | evergreen, broadleaf, shrub, mushroom nook, buttercup glade, acorn nook, old waystone, trail details | distinct silhouette, exact canonical anchors, readable at map fit and zoom |
| D Adventure | woodland postcard, chapter destination badges, field journal pages, supply illustrations | consistent scenery, no baked route geometry or chapter text |
| E Quick Play | Trail Treasures grid, Golden Spots marker, Treasure Checklist, identification magnifier | distinguish modes at small card size |
| F Academy | school crest, Bronze Compass, compass diagram, grid-reading diagram, lesson illustrations | accurate teaching, qualification remains tied to earned state |
| G rewards | discovery stamp, completion seal, future qualification family | no invented unlocks; same palette and line treatment |
| H expansion | new biome kits and school families | reuse approved reference sheet and asset rules |

## Asset contract
- Native drawable/vector or transparent PNG/WebP as appropriate. Suggested source masters: icons 256px square, landmark sprites 512px, badges 512px, illustrations 1536px or higher, textures seamless 512–1024px. Export device-appropriate sizes after inspection; don't ship source masters automatically.
- Each sprite isolated with consistent padding, clear alpha edges, no sheet borders, accidental neighboring objects, watermarks or text. UI panels designed for stretch/tile or nine-slice; keep typography live.
- Maintain registry with asset ID, file, category, role, dimensions, version, anchor, provenance, approval and fallback. Use stable semantic filenames such as tool_zoom_in, landmark_buttercup_glade, academy_bronze_compass. Map world coordinates remain in canonical model; sprite anchor cannot change answer geometry.
- Preserve live grid lines, coordinates, dynamic progress, selection, camera, hit targets, accessibility semantics and puzzle state in code. Simple vector utility icons may remain if cleaner than painted equivalents.
- Record generation prompts and approved reference images in repository alongside asset manifest. Generate contact sheets in small coherent batches; inspect individual assets at actual scale, reject inconsistent or malformed outputs, regenerate as needed. No full pack generated until the layout gate is satisfied.

## Gates
1. Touchscreen-first gameplay and short contextual training integrated, stable CI, physical acceptance.
2. Inventory actual required slots and dimensions; approve a small reference sheet before producing the full pack.
3. Produce batches A–G, reviewing cohesion and legibility each time; do not blindly replace good assets.
4. Integrate incrementally with fallback, compare screenshots, check alpha/cropping, contrast, performance, APK size, offline behavior and unchanged saves/landmark positions.
5. Final phone review and owner approval before release or PR merge.

This document is the production plan, not a claim that generated assets exist. Existing native visuals remain functional until approved replacement artwork is integrated.


## Revision 2 — Whole-game art cohesion (GH-V68, 2026-12-14)

Owner authorizes material visual overhaul, including replacing existing artwork when needed; preserve prior masters and stable gameplay identities. QA872 screenshots are integrated evidence, not final visual acceptance. The existing hand-painted woodland field-journal direction remains the identity; do not blindly accept the latest generated batch as the anchor. Establish a small reference set from inspected actual assets, then review any proposed replacement against those anchors at real gameplay scale. Reference Sudoku's Collection and Mode Art Bibles for comparison discipline, not its portrait geometry or mandatory visual duplication. Hub reviewed at 1bc0fa52b2c5ffef1fd83df5c6655b0e90ab832c; apply ESIP and ARTWORK_PIPELINE.md.

### Canonical visual grammar
- World: cozy illustrated cartography, warm matte materials, controlled natural palette, gently imperfect readable contours, coherent elevated perspective, consistent diffuse daylight and contact shadows. Avoid photorealism, glossy 3D, generic clip art, heavy black sticker outlines and gratuitous detail.
- Map landmarks: recognizable primary silhouette, deliberate optical mass and canonical anchor. Do not confuse decoration and searchable landmarks. Compare forked oak versus ordinary trees, cairn versus arch, round pond versus reed pool, bridge versus gate. Keep terrain and landmarks spatially coherent; no duplicate Old Jetty sprite over the terrain pier.
- Environment: terrain, water, trails, vegetation and buildings should feel physically situated in one world. Regional colors may vary (woodland moss/timber; coast sand/sea/weathered wood), but perspective, material treatment and lighting stay coherent. Scenic illustrations may carry richer detail than small map symbols.
- Interface: map-first field journal, cream paper, forest ink, restrained brass accents, reusable controls and typography, compact contextual actions. No arbitrary platform-purple controls, unnecessary repeated headings, giant empty panels or baked labels. Preserve accessible names, contrast, 48dp targets, readable clues, large-font/narrow-screen alternatives and actual live coordinates.
- Tool icons and rewards: distinct semantic symbols, common stroke/optical scale, no generic emoji or mandatory decorative frames. Keep selected/disabled/pressed states readable without color alone.
- Journal, atlas and region cards: consistent framing and narrative treatment, live titles and progress; do not reuse map sprites as stretched hero illustrations. Coastal scenic sheet is an unapproved journal candidate, not runtime map artwork.

### Golden reference set and decision ledger
First inspect existing original oak/pine/waystone, environment pond/log, new forked-oak/cabin/split-boulder, actual QA872 map captures, shared tool controls, journal/atlas and regional postcard. Compare a representative tree, building, rock, water feature, tool icon, button, journal panel and scenic illustration. Record exact asset paths/revisions and hashes when selecting anchors; no blanket acceptance from this document. Use four verdicts: RETAIN (compatible), REFINE (specific defect), REPLACE (material mismatch), REPURPOSE (suitable elsewhere); uninspected assets are HOLD. Technical validity is separate from appearance. Inspect each candidate beside original relatives at fit, zoom, actual selector sizes and normal/large text where applicable. Preserve old masters and fallback until replacement is proven.

### Implementation order
1. Small reference set and actual-screen comparisons; identify strongest anchors, not arbitrary new style.
2. Establish shared map-first UI tokens and compact controls through actual representative screen improvements.
3. Refine woodland terrain and landmark integration; resolve indistinguishable sprites and clipping; then apply coherent coastal kit.
4. Refine atlas, journal, rewards, mission briefing/recap and remaining screens.
5. Execute GH_V67_VISUAL_ACCEPTANCE.md whole-game audit, correct material defects, then consolidated owner physical playtest. No repeated intermediate owner installs required. Preserve canonical coordinates, answers, save compatibility, signing, offline behavior and regression gates.

Status: Revision 2 direction documented; golden reference verdicts, overhaul implementation and final visual approval are open. No existing artwork is silently approved or discarded by this revision.


### GH-V68-B — Owner-selected Production Style V1 direction
Owner response to the integrated map/asset-library concept (generation bb3d3ef9-c65e-433a-8cd6-22bc1fc95dc9): "okay yeah i think thats better". Adopt its simplified illustrated, elevated top-down, modular map direction as the working production target. Earlier richer painterly board is scenic inspiration only. Maintain square orthogonal coordinate geometry, north-up readability, coherent elevated object perspective, controlled contours and shading, continuous terrain and natural transitions. Separate terrain from object sprites and contact shadows; avoid pasted-on grass islands and obvious repeated stamps. Use restrained vegetation variants, distinct searchable silhouettes, richer scenic art only in presentation surfaces. Do not introduce concept-only props, markers or mechanics automatically. The selected image is a composite concept, not a transparent sprite pack, verified seamless tile set or actual native screenshot. Exact original preservation/hash and independent retrieval remain pending; no runtime replacement approved. Next: isolate a small real sprite batch, test alpha, scale, anchors, layering and terrain integration on existing canonical map geometry; compare actual Android captures against the selected direction. Owner acceptance of production assets and integrated visuals remains separate.


### GH-V68-C — Production direction accepted after cross-family test (2026-12-14)
Owner explicitly accepts the direction after vegetation, structures and previously unrepresented highland geology trials: "okay i think its kind of simular. i think we're good to adopt this direction". This is artistic direction approval, not blanket runtime asset approval.
References: vegetation 7df613d3-a365-4033-b598-2ead15c8c28b; structures 1f37bd03-51a0-4553-8b76-d633c5b389ba; geological hill 3e2e9a6a-bbcf-42e9-82ff-7a28893cd8cc, peak f17d1037-cb19-47dd-ac1f-39d0b24478f1, saddle febff9a5-9fd9-484f-a00f-6cad78147aec, spire 80b96e1b-2d15-45be-91b5-a9cb48da9800. Prior composite reference bb3d3ef9-c65e-433a-8cd6-22bc1fc95dc9 remains composition guidance. These identifiers are provenance references, not verified archived binaries.
Owner rejects pixel-like appearance and poorly cropped composite sheets. Smooth non-pixel illustrated storybook art; simplified repeatable silhouettes, elevated top-down, restrained matte shading, consistent material and contour treatment. Geological trial shows useful cross-family transfer but softer outlines and more realistic facets than structures; normalize against approved anchors before runtime acceptance. Do not mistake art style transfer for demonstrated repeatability across arbitrary future generations.
Production: one intentional asset family at a time; prefer separate transparent masters, generous gutters, no baked labels/UI/map previews, unnecessary ground platforms or scenery. Preserve native resolution originals; derive normalized 512px review masters and appropriate runtime sizes, record alpha bounds, anchor and hash. Inspect actual fit/zoom render, tile seams, contact shadows, visual weight and terrain transitions. Do not crop crowded concept boards into production assets. Keep previous source assets and canonical coordinates, clues, saves, and fallback behavior. New highland concepts are transfer tests, not authorization to add Beta 1 regions or mechanics.
Next: preserve reference originals through existing hub artwork pipeline; inventory and classify current assets, then begin intentional Woodland vegetation production and native map composition proof. Preserve approved direction in subsequent handoffs. Final full-game cohesion audit and consolidated physical playtest remain required.


### GH-V68-D — Owner-approved production-family references and terrain constraint
Owner accepted vegetation trial 2d4ed165-d606-4f80-81e0-b030455f5a5f ("looks good") and reacted positively to structures/natural details 6f0a0bf7-c061-4bc9-9221-1250786954a1 ("SICK"). Natural-details trial d62e8c5e-167a-4373-b60d-4b6de9f14d9c contains unwanted square tiles; owner explicitly rejects need for traditional tileset, confirmed again in follow-up. Retain dynamic continuous terrain, trails, waterways, shoreline and live grid geometry; optional seamless surface texture only if justified, not a tile-based map rewrite. Do not adopt unrequested props, baked water/terrain patches, or extra mechanics from sheets. Smooth non-pixel illustrated vegetation/wood/stone style is the working reference. Actual alpha, cropping, hashes, individual asset fit and originals backup remain open. Preserve generated originals separately; no runtime approval inferred.
Roadmap: (1) preserve masters and inventory/classify; (2) normalize small vegetation/landmark sample and integrate one representative canonical Woodland map as composition benchmark; verify actual fit/zoom Android captures, readable grid and stable anchors; (3) extend to remaining Woodland and Coast only after benchmark passes; (4) shared interface system, Home/Atlas/Journal/Academy/Quick/Custom/Settings/Music/rewards; (5) finish 24-mission campaign and reliability gates, including intermittent Golden Spots/Treasure Checklist progression diagnostics; (6) full visual cohesion audit and consolidated physical playtest; (7) signed Beta 1 package and evidence after acceptance. No premature release or scope expansion. Existing renderer and saves remain protected.
