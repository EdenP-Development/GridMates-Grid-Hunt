# GH-V47-F5C3 — Local soundtrack owner-build acceptance

## Verified checkpoint
QA756 (47500438984) is the last full Android acceptance baseline. Packaging source commit 20b5446747a79ccbd2647d6afac1cf839313cb8c passed workflow 47580909139: 18 Python tests, JVM/build, both source-only APK exclusion checks and three Gradle rejection gates. Emulator and upgrade jobs skipped on that packaging run.

## Owner-only prerequisites
Use the exact original Crossroads Tabletop Strategy v0.1 ZIP (13,548,650 bytes; see distribution/tabletop-soundtrack-v1.json). Keep it outside the checkout. Do not upload it or its path to GitHub. Owner has stated commercial soundtrack use is covered by their Pro workflow; retain source/license evidence privately. No production signing or publication is authorized by this procedure.

Use JDK 17, Android SDK 35 and Python 3.11+ on TUBER. From the packaging branch checkout with a clean working tree, set the local archive path in PowerShell:

```powershell
$archive = Read-Host "Absolute path to the original private soundtrack ZIP"
$pin = Get-Content distribution/tabletop-soundtrack-v1.json -Raw | ConvertFrom-Json
if ((Get-Item -LiteralPath $archive).Length -ne $pin.archive.bytes) { throw "Wrong archive size" }
if ((Get-FileHash -LiteralPath $archive -Algorithm SHA256).Hash.ToLowerInvariant() -ne $pin.archive.sha256) { throw "Wrong archive hash" }
.\gradlew.bat :app:assembleBeta "-PgridhuntSoundtrackZip=$archive" --no-build-cache --no-daemon
if ($LASTEXITCODE -ne 0) { throw "Build failed" }
python scripts/check_soundtrack_apk.py app/build/outputs/apk/beta/app-beta-unsigned.apk
if ($LASTEXITCODE -ne 0) { throw "Soundtrack verification failed" }
Get-FileHash app/build/outputs/apk/beta/app-beta-unsigned.apk -Algorithm SHA256
git rev-parse HEAD
```

This unsigned beta is not installable or publishable as-is. Record source SHA, APK hash, six-track verifier result and package/version identity. Existing QA uses a different package; no uninstall or data clearing to bypass incompatible identities. Owner signing is separate and must verify the exact signed APK again (including soundtrack, identity, version and signature). Never distribute a source-only APK. Local versionCode must be checked against the intended installed beta before signing; without GITHUB_RUN_NUMBER it defaults to 10000.

## Negative owner acceptance
Use disposable copies outside the repository. Invoke :app:prepareTabletopSoundtrack with an absent path (missing/size mismatch), truncated ZIP (size mismatch), and same-length one-byte corruption (archive hash mismatch). Require a nonzero result and the specific expected failure; no generated soundtrack files may remain. Do not change the pinned manifest to make a corrupt archive pass. Exact member rejection is separately guarded in the importer; the outer hash rejects altered member archives first. APK synthetic tests cover missing, duplicate, unexpected, modified and compressed members. After a positive owner build, run source-only assembly with --no-build-cache, verify both generated soundtrack directory and APK are empty of audio, then re-import the original archive if another owner build is needed.

## Physical acceptance after approved signing
Check all six tracks, next/previous, sequential/shuffle/repeat, independent volumes, mute, background/resume, temporary and permanent focus loss, wired/Bluetooth disconnection, discovery/completion cues, offline operation, and save-preserving upgrade on compatible phone/tablet. Record failures and device/build identities. Do not claim playback from ZIP inspection alone.
