# Phase 7 — deferred production acceptance and security gates

These are **deferred requirements, not passed checks**. They do not require repeatedly collecting real credentials for ordinary development tests. Continue using isolated synthetic accounts for mutations and authorization tests.

## Operational acceptance

### Phase 7B status

The application now uses a newly prepared dedicated native runtime account (loopback, TLS, CRUD on its working schema only). Existing administrator credentials/grants were not changed or rotated, and historical exposure is still a release blocker. A separate empty MySQL installation with an independent CRUD account passed synthetic browser workflows; that does not satisfy real-account or actual mailbox delivery acceptance. Container images/Compose startup and production proxy/TLS behavior remain unexecuted because Docker is unavailable locally. No cloud resources or public repository were created.

### Phase 7A status

Real-account staff/member acceptance and controlled actual mailbox delivery remain **deferred/unverified**. Isolated synthetic authentication, linking, session, payment and coach checks passed; no real credentials were requested, no password reset performed and no email sent. These distinct production gates are not silently converted to passes.

The exposed database credential belongs to a server-wide administrator account. Other-project ownership cannot be established from the absence of unrelated active connections. One consolidated owner decision was requested; conditional rotation remains pending. Current JWT/payment encryption keys were retained; an actual-validator test rejects a synthetic token signed with the historical JWT key. See Phase 7A (private verification evidence; not distributed) and the [Phase 7B procedure only](PHASE7B_HISTORY_REMEDIATION.md).

- Real-account staff/member authentication, session restoration and independent logout on an approved deployment.
- Actual operator-assisted mailbox-code delivery to the intended address, sender identity and spam/delivery behavior. Do not send unsolicited test email.
- Confirm real gym ownership, package mapping, Staff scopes, payment-owner delegation and receiving instructions through business review. Unassigned historical records remain unassigned until confirmed.
- Validate real manual payment-verification duties and reconciliation outside TitanForge; a submitted reference is not bank confirmation. No centralized collections or automatic settlements are proposed.

## Confirmed history findings from Phase 6F

The four identified occurrences are **two distinct literal secrets repeated in two commits**, not harmless template placeholders:

1. The database password occurrences match the **current protected local DB credential** by constant-time comparison. No login attempt using Git history was made, and no values/hashes were printed. Owner-approved rotation is required.
2. The historical JWT signing literal does **not** match the current local signing secret. Do not rotate the current key merely to repeat retirement. Verify the old value is retired everywhere it was reused; rotate any remaining affected environment through approval.

Current example-file angle-bracket/environment placeholders are documentation, not these exposed runnable configuration values. This review covers those four occurrences, not every object/ref in history. See redacted evidence (private verification evidence; not distributed).

### Database credential remediation — approval first

- Inventory the existing account and dependent clients through secure configuration; if shared by academic projects, coordinate every client. Do not print its identity/password or change permissions as a side effect.
- Schedule a maintenance window and confirm recovery material. An authorized MySQL administrator rotates the credential through a secure process **after explicit approval**.
- Replace the protected local MySQL startup credential and other affected secret stores. Keep the dedicated receiving-details encryption key unchanged.
- Restart only confirmed TitanForge processes and verify safe DB reads/authentication. Do not create artificial working financial transactions.
- Review all Git refs with an approved scanner and decide on history remediation separately. Rewriting history, changing visibility and automatic rotation remain unauthorized.

No password, JWT key, receiving-details key, MySQL permission, Git history or repository visibility changed during this review.

## Data and analytics acceptance

- A true expiry-cohort renewal/retention rate needs complete immutable term history. The dashboard reports **observed repeat-funded activation share**, not inferred customer retention.
- Check-ins are stored business-clock wall times; link/audit times use UTC. There is no per-gym timezone field. Confirm timestamp provenance and business-clock configuration before local-time peak comparisons; never silently reinterpret historical rows.
- Membership status and balances are current snapshots, not historical rewinds to a receipt end date. Operators must understand these bases.
- Complete load/operations review before commercialization; development results are not a production performance benchmark.

## Publication gates

- Retire exposed credentials through approval, review all history/refs, screenshots/logs/exports and asset terms.
- Make a deliberate repository software-license decision. No automatic MIT/open-source claim is made.
- Keep actual data dumps, protected keys/credentials and private integrity baselines out of Git. Documentation screenshots remain synthetic.
