# GH-V47-F5D5 — Trusted remote signing contract

## Current acceptance evidence
Packaging checkpoint 6a839c25f094e8fc231a4197f6817da67c523602, Actions 47586906338: 24/24 Python tests, JVM/build and signed QA install-over passed; emulator job still running at time of record. QA756 remains the last fully green baseline until all jobs finish.

## Deployment boundary
Use GitHub-first development and the existing Grid Hunt Beta organization secrets. No Codex requirement. The historical signer proof at 46b529fa7bc162f187d36fc7e90a71f9bc09aab5 provides the certificate and alias contract. No new key or secret values requested here.

A credential-bearing workflow must be manually dispatched from a reviewed trusted workflow ref; pin the approved candidate source and manifest, require a complete successful QA checkpoint and an independently allocated increasing channel version. Never grant signing credentials to pull-request or arbitrary input code. Use separate build and sign jobs. The signing job must run reviewed signing/verification scripts from the trusted workflow ref, not arbitrary candidate code. Verify the exact unsigned artifact SHA-256 from the build receipt before invoking scripts/sign_verified_beta.sh. Confirm the expected certificate and package, independently verify all six soundtrack hashes before and after signing, and preserve exact output receipt. No official release or public upload without owner authorization.

## Outstanding asset dependency
The original Crossroads Tabletop Strategy runtime ZIP (13,548,650 bytes, pinned SHA256 e8f5c886cedb81881d23a4a8075ed33aa803ff9be77ffa2d58bc276099875fcd) remains unrecovered in this chat. Private Drive folder metadata was found but listing did not return members. Library searches returned no matching archive. No inference of deletion. Recover from prior Crossroads transfer evidence or owner-controlled storage; do not regenerate or duplicate masters, widen Drive sharing, or commit raw audio to public Git. A controlled runner transfer must be selected and verified before allowing private import in CI; existing source-only rejection safeguards remain active.

## Next actions
1. Let current consolidated workflow finish without superseding it.
2. Recover the exact ZIP and establish approved private delivery.
3. Implement manual trusted build/sign workflow using existing secret names and receipt checks; verify selected-repository scope and backup recovery status.
4. Deliver only a cumulative signed, soundtrack-equipped owner candidate after acceptance; physical testing and publication remain separate.

This checkpoint is documentation only. No signing credentials accessed, no signing performed, no publication, no private archive transferred.
