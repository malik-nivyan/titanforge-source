# Public-release security checklist


**Publication closeout:** original authorized code now has explicit MIT approval. The separate history-free source-only and static-only artifacts are cleared for manual owner publication with retained third-party terms. This does not clear original private history, future binary redistribution or live-production requirements. Nothing has been published or deployed.

This is a release gate, not a claim that every item is complete. Do not publish the repository, rewrite history or rotate existing credentials without explicit owner approval. Current development uses synthetic verification accounts and no payment gateway.

## Git and secrets

**Phase 7C dedicated scan:** verified Gitleaks8.30.1 with built-in rules plus weak Spring-literal detection, full redaction and no blanket test exclusion. All locally reachable history and all 1,455 stored blobs (85,532,842 bytes, including 375 unreferenced/unmapped blobs) were checked; current eligible source was also scanned. Twelve historical patch findings classify as four genuine credential occurrences plus eight test-fixture occurrences. Whole-object results deduplicate to two historical literal secrets and five test-fixture versions; current source has four isolated test-fixture findings. No additional production secret was identified. A tool exit1 records findings, not a clean scan or execution failure. This is not proof against every unknown secret or a review of remote-only refs/forks/caches. The shared administrator exposure is **not retired** without the consolidated owner decision; original private history is preserved. See redacted evidence (private verification evidence; not distributed).

Licensing clearance must include the nonstandard React Leaflet terms, Maven binary/source/notice obligations and original-code ownership, not merely a new MIT label. The OSM endpoint/linked attribution was corrected. [Verified inventory](LICENSE_REVIEW_7C.md). The separate static showcase is a safer permanent zero-recurring-fee candidate; full-app Railway Free fit remains conditional. No publication is authorized by preparing a sanitized candidate.

**Phase 7B:** all 14 locally available refs were inventoried; the targeted heuristic reviewed 917 bounded text blobs and rediscovered the two historical secret-bearing blob locations. This is not full dedicated-scanner certification. The original repository/history remains unchanged. The local public source candidate is an allowlisted, history-free copy with no working database, private reports, DPAPI files, secrets/TLS directories or logs. It is **not publication-approved**. The dedicated working runtime account reduces application privileges but does not remediate the shared administrator exposure. Preserve privacy and complete owner-coordinated credential retirement, independent redacted scanning and license approval before publication.

**Phase 7A update:** current tracked/non-ignored files have no matches to the protected local secret values under the documented in-memory/contextual check; private DPAPI configuration and integrity baselines are ignored. This does not certify all history. The actual current JWT validator rejects historical-key signatures. Database-password rotation is pending the consolidated owner decision about shared administrator-account use. No key, permission or history change occurred. Configured-origin GitHub metadata returned unauthenticated 404, so visibility is **unconfirmed**, not proven private. See the actual results (private verification evidence; not distributed) and [Phase 7B preparation procedure](PHASE7B_HISTORY_REMEDIATION.md).

**Dependency gate:** npm audit reports zero findings after maintenance updates. Three version-level Spring advisories remain on unused HTML/SSE/XSLT view features; do not describe the backend dependency graph as clean. A separately reviewed maintenance path is required before commercial deployment. No software license or third-party asset approval is inferred from passing tests.

**Phase 6F classification:** four occurrences represent two real historical literals, not harmless placeholders. The DB password still matches protected local configuration; approved rotation is required. The old JWT literal differs from the current local key; verify retirement elsewhere rather than rotating the current key unnecessarily. No values were printed or rotated. See [Phase 7 actions](PHASE7_ACCEPTANCE.md).

- [ ] Review **all branches, tags and Git history** with an approved secret scanner. A clean current diff is insufficient. Prior hardcoded credential exposure was recorded during Phase 1; verify retirement/rotation of those values independently. Do not print discovered values in issues, chat, logs or reports.
- [ ] Review targeted historical-configuration findings in the Phase 6E release review. Treat matches as candidates, not proof of valid credentials. Owner must approve any history rewrite; coordinate backups/forks/caches before it.
- [ ] Confirm current tracked files include no real `.env`, local IDE environment, DPAPI credential/key, PEM/private certificate, signing secret or API key. Placeholder-only examples may be shared.
- [ ] Confirm no confidential value is embedded in a `VITE_*` variable: Vite values are public client code.
- [ ] Validate `.gitignore` protection for dependency/build outputs, logs, private verification directories, local configuration, backups and exports. Ignoring a file does not untrack a previously committed file.
- [ ] Inspect staged changes again before any future commit. No stage, commit or push was performed by this task.

## Database, encryption and logs

- [ ] Never publish SQL **data** dumps, restored customer copies, receipt CSV/XLSX exports, private manifests or decrypted backup material. The reviewed `portfolio-schema.sql` is empty-database DDL only, not a data dump or upgrade script.
- [ ] Retain encrypted recovery backups outside public documentation and verify restoration privately. Current Windows DPAPI files require the same user's machine/profile; they are not a portable backup strategy for a future commercial deployment.
- [ ] Back up the dedicated payment-configuration encryption key separately from the encrypted database. Do not regenerate/rotate it silently; re-encryption and recovery require review. Never reuse it as a JWT key or expose it to JavaScript.
- [ ] Review logs, exception text, SQL tracing, request captures and test reports for credential values, cookies, personal contacts, transaction references and receiving accounts. Do not enable body/bind logging casually.
- [ ] Verify production TLS, Secure cookies, explicit origins, least-privileged DB access, migration ownership and reliable secret storage before a future deployment. Local HTTP settings are intentionally loopback-only.

## Screenshots and documentation

- [ ] Use only isolated demonstration accounts and synthetic data. Inspect every exported image at desktop/mobile sizes.
- [ ] Exclude real names/contacts, passwords, session/access/refresh/CSRF tokens, transaction records and receiving account details. Do not screenshot live administrative sessions.
- [ ] Documentation gallery images must match the running application. Do not generate mockups or invent customer adoption, reviews, ratings, benchmark results or commercial transactions.
- [ ] Ensure receiving-details screenshots are empty/redacted and never show banking credentials, card PANs, OTPs or PINs—even in example fields that could be mistaken for real data.
- [ ] Label synthetic screenshots and distinguish H2/MockMvc, real HTTP, MySQL, browser, working-site and deferred production acceptance evidence.

## Asset and code licensing

- [ ] Select and approve a repository-wide software license before redistribution; no automatic MIT license is asserted.
- [ ] Retain bundled font OFL licenses and dependency notices. Check external map tiles, photography, service terms and attribution separately before public redistribution/deployment.
- [ ] Payment methods use professional neutral text labels/icons; do not imply official JazzCash/Easypaisa/bank partnerships or distribute unlicensed provider logos.
- [ ] Ensure third-party photographs are not accidentally redistributed through screenshots. Current documentation captures use synthetic gym records without photographs and the app's CSS background.

## Production acceptance still deferred

- [ ] Real-account authenticated acceptance and actual operator-assisted mailbox delivery.
- [ ] Confirm real gym ownership, payment-owner delegation and receiving instructions through independent business review. Never infer ownership or grant access to unassigned historical rows.
- [ ] Verify receiving-account changes and reference-review staff duties; a reference is not proof of received funds. Review duplicate handling across legacy manual entry and new reference review before real financial operations.
- [ ] Establish operational backup recovery, logging retention, monitoring and incident procedures before commercialization. No centralized fund collection, automatic settlement, commission or payout is implemented.
