> **Final closeout:** original authorized work is MIT-licensed. The separate sanitized source and static showcase are cleared for owner-controlled manual publication, not yet published. The original private history remains private; earlier phase gates below are historical and do not certify production/binary deployment.

<div align="center">

<img src="frontend/public/forge-mark.svg" width="72" alt="TitanForge mark" />

# TITANFORGE

**One platform identity. Independent gyms. Accountable operations.**

A portfolio-focused multi-gym management platform combining a cinematic discovery experience, independent member/staff sessions, gym-isolated operations and auditable direct-to-gym payment management.

![React 18](https://img.shields.io/badge/React-18.3-149eca)
![Vite 7](https://img.shields.io/badge/Vite-7.3.8-646cff)
![Spring Boot 3](https://img.shields.io/badge/Spring_Boot-3.5.16-6db33f)
![Java 17 target](https://img.shields.io/badge/Java-17_target-orange)
![MySQL 8](https://img.shields.io/badge/MySQL-8-4479a1)
![Status](https://img.shields.io/badge/Status-portfolio_development-ff5722)

[Features](#capabilities) · [Architecture](#architecture) · [Setup](#installation) · [Verification](#testing-and-evidence) · [Release checklist](docs/PUBLIC_RELEASE_SECURITY.md)

</div>

## Purpose and status

TitanForge explores practical full-stack engineering: explicit tenant authorization, safe account linking, exact monetary calculations, transactional verification, independent browser sessions and responsive user interfaces.

**Phase 7C:** a dependency-free [portfolio showcase](showcase/README.md), [Railway Free evaluation](docs/RAILWAY_FREE.md), [domain strategy](docs/DOMAIN_STRATEGY.md), and [license review](docs/LICENSE_REVIEW_7C.md) are prepared. Prefer GitHub Pages for a permanent static presentation and local synthetic full-stack demonstration; an always-on free backend is not promised. No cloud resources, domains or repositories were published.

**Phase 7B:** UI/accessibility polish, a dedicated least-privilege native runtime account, verified fresh MySQL installation, and optional Docker/Azure preparation are complete. Docker execution/cloud hosting and public release remain gated. See [deployment](docs/DEPLOYMENT.md), [Azure for Students](docs/AZURE_STUDENTS.md), [synthetic demo](docs/DEMO.md) and Phase 7B evidence (private verification evidence; not distributed).

**Phase 7A:** focused security fixes and dependency maintenance are activated locally; implementation and actual results (private verification evidence; not distributed). Credential rotation remains gated on confirming whether the server-administrator account is shared. Public release is **not cleared**.

**Current direction:** a professional software-engineering portfolio project with possible future commercialization—not an immediately deployable commercial payments service. Phases 6C/6D/6E/6F are activated locally. Phase 6F extends the existing dashboard with gym-scoped analytics and snapshot-consistent exports; see the latest analytics report (private verification evidence; not distributed) and payment implementation (private verification evidence; not distributed) for verified status and limitations.

TitanForge **does not collect, hold, redistribute or settle customer funds**. It has no payment gateway, commission deduction, automatic collection or gym payout integration. Members pay the gym outside TitanForge. A submitted reference is a claim, not a receipt.

## Product gallery

These are actual application captures from isolated demonstration accounts. The latest home/member captures use a fresh synthetic MySQL installation; retained payment/analytics images use synthetic H2 fixtures. They do not show real customers, bank accounts, transaction records or commercial adoption. No mockup was substituted for a screenshot. See [capture provenance and asset notes](docs/screenshots/README.md).

| Cinematic public experience | Responsive public experience |
|---|---|
| ![TitanForge desktop homepage](docs/screenshots/phase7b-home-desktop.jpg) | ![TitanForge mobile homepage](docs/screenshots/phase7b-home-mobile.jpg) |

| Independent gym membership card | Mobile digital membership |
|---|---|
| ![Synthetic gym membership card](docs/screenshots/phase7b-member-card-desktop.jpg) | ![Synthetic mobile membership card](docs/screenshots/phase7b-member-card-mobile.jpg) |

| Gym-owner configuration (empty receiving fields) | Mobile configuration |
|---|---|
| ![Empty gym payment configuration screen](docs/screenshots/gym-payment-settings-desktop.jpg) | ![Empty mobile gym payment configuration](docs/screenshots/gym-payment-settings-mobile.jpg) |

| Recorded performance analytics | Responsive analytics |
|---|---|
| ![Synthetic desktop performance charts](docs/screenshots/analytics-charts-desktop.jpg) | ![Synthetic mobile performance charts](docs/screenshots/analytics-charts-mobile.jpg) |

| Exact metrics and calculation bases | Mobile metrics |
|---|---|
| ![Synthetic desktop analytics metrics](docs/screenshots/analytics-kpis-desktop.jpg) | ![Synthetic mobile analytics metrics](docs/screenshots/analytics-kpis-mobile.jpg) |

Analytics images contain actual aggregates from isolated demonstration records, not real customers/transactions. Clock zones, missing evidence and metric bases are explicit; no adoption or retention claim is inferred from the gallery.

## Capabilities

### Public website

- Responsive cinematic homepage, lightweight animated CSS atmosphere and reduced-motion controls.
- Database-backed gym directory, name/city discovery, details, trainer profiles, maps and image fallbacks.
- Public plan previews and separate member/staff entry points.
- Lazy-loaded route groups, keyboard-accessible navigation and 404/error/loading states.

### Member portal

- Registration, independent cookie session restoration and logout.
- One verified platform account linked, with explicit consent, to separate gym member records.
- Online requests for explicitly gym-owned packages; pending/rejected/approved/link statuses.
- Digital cards with a public-facing HMAC identifier, gym/package, validity dates and current status.
- Own linked-gym balances and retained payment history; gym-specific receiving instructions.
- Electronic reference submissions for JazzCash, Easypaisa and bank transfer. Staff independently verify actual received funds.
- Favourites, check-in history and an offline rules-based fitness coach/personalization module. No paid AI provider is needed.

### Administration and gym operations

- Platform-wide Admin and explicitly scoped Staff workspaces; no inferred gym ownership.
- Existing members, trainers, packages, requests, check-ins and dashboard/report workflows.
- Package obligations, manual full/partial payments, due dates, outstanding balances, receipts and trash/restore safeguards.
- CSV/XLSX reporting with management-oriented monthly/package collection and status summaries.
- Five gym payment-method labels: **JazzCash, Easypaisa, bank transfer, physical cash, physical card/POS**. Neutral text/icons are used instead of third-party payment logos.
- Explicit payment-owner delegation to already-scoped Staff, versioned receiving-account configuration and audit history. Ordinary Staff cannot redirect a gym's funds by editing its receiving details.
- AES-256-GCM encrypted receiving details/references, idempotent reference submission and independently confirmed receipts using the existing financial ledger.

### Gym performance analytics — Phase 6F

- Monthly/yearly retained Paid receipt collections, exact decimal tables and payment-method breakdowns; no unverified-reference revenue or instalment/obligation join fan-out.
- Current active/expired terms, upcoming expiries, package popularity, outstanding balances and overdue obligations. Current-state metrics are not historical rewinds to a receipt filter end date.
- Recorded gym-association growth and deduplicated repeat-funded activation share. The latter is **not** a true expiry-cohort renewal/retention rate; incomplete historical terms are never fabricated.
- Recorded attendance trends and peak business-clock hours where at least five visits exist. No per-gym timezone is inferred. UTC link/audit events use business-zone boundaries; check-ins remain stored wall times.
- Platform-Admin-only gym comparisons, explicit unassigned-gym collections, date/year/gym controls, responsive charts and tooltips. Ordinary Staff remain restricted to their selected authorized gym.
- Reused CSV/Excel infrastructure with a displayed-snapshot fingerprint. If records change, exports return a refresh-required 409 instead of silently replacing the figures. Exact CSV remains available where amounts exceed Excel numeric precision.
- Existing reminders, ledger exports, payments and security remain; no schema migration or new dependency was needed. Detailed legacy ledger exports retain separately labeled workspace scope.

## Architecture

```mermaid
flowchart LR
    Browser[React member / staff interfaces] -->|same-origin /api proxy| API[Spring Boot REST API]
    API --> Security[Cookie auth · CSRF · origin validation · role and gym scope]
    Security --> Identity[Identity and consent-based gym linking]
    Security --> Enrollment[Membership requests and live card verification]
    Security --> Finance[Obligations · evidence review · receipts · reports]
    Security --> Coach[Offline fitness rules and optional saved plans]
    Identity --> SQL[(MySQL / InnoDB)]
    Enrollment --> SQL
    Finance --> SQL
    Coach --> SQL
    Member[Member] -. pays outside this platform .-> Gym[Gym receiving account / cash desk / POS]
    Staff[Authorized gym staff] -. checks actual received funds .-> Gym
```

React/Vite communicates with the Spring API through `/api`; local Vite preserves the browser-facing host. Spring controllers delegate to scoped services and JPA/JDBC persistence. Authorization is enforced on the backend, not trusted from route visibility or a client-supplied gym header.

### Identity and tenant boundaries

1. A customer registers one platform account and proves mailbox access using the operator-assisted verification flow.
2. Gym Staff locate an existing gym member record; matching email alone never merges records.
3. The member approves a separate in-person linking challenge while signed in.
4. Each gym keeps its own member ID, package, status, term, receipts and payment obligations.
5. Staff access only an explicitly granted workspace. Unassigned historical records stay hidden from gym Staff; the platform Admin can assign them after business review.

Admin is a trusted **platform operator**, not a role to assign to every gym employee. Payment-owner delegation is a separate permission; it does not grant additional gym access.

### Data relationships

```mermaid
erDiagram
    PLATFORM_MEMBER ||--o{ GYM_ACCOUNT_LINK : approves
    GYM ||--o{ GYM_ACCOUNT_LINK : isolates
    MEMBER ||--o| GYM_ACCOUNT_LINK : preserves_identity
    GYM ||--o{ MEMBER : owns
    GYM ||--o{ MEMBERSHIP : offers
    MEMBERSHIP ||--o{ MEMBER : describes_package
    MEMBER ||--o{ PAYMENT_OBLIGATION : owes
    PAYMENT_OBLIGATION ||--o{ PAYMENT : receives_instalments
    PLATFORM_MEMBER ||--o{ MEMBERSHIP_REQUEST : submits
    GYM ||--o{ MEMBERSHIP_REQUEST : reviews
    MEMBERSHIP_REQUEST o|--o{ PAYMENT_SUBMISSION : contextualizes
    PAYMENT_OBLIGATION ||--o{ PAYMENT_SUBMISSION : references
    PAYMENT_SUBMISSION o|--o| PAYMENT : independently_verified_as
    GYM ||--o{ PAYMENT_METHOD : configures
    LOGIN ||--o{ GYM_STAFF_SCOPE : grants
    LOGIN ||--o{ PAYMENT_OWNER : delegated_permission
    GYM ||--o{ PAYMENT_CONFIG_AUDIT : audits
```

Diagram names are conceptual aliases for the existing schema and `tf_*` additive tables. Payment/obligation monetary fields use `DECIMAL(19,2)` with Java `BigDecimal` and decimal-string financial DTOs. Referential restrictions retain history rather than cascading away customers or receipts. No working customer data is supplied in this repository; the [empty-database baseline](backend/src/main/resources/db/portfolio-schema.sql) contains schema only.

### Membership and payment lifecycle

```mermaid
flowchart TD
    A[Verified member chooses a gym-owned package] --> B[Pending membership request]
    B --> C{Authorized Staff review}
    C -->|reject| D[Rejected request retained]
    C -->|approve matching desk record| E[Await separate in-person link consent]
    E --> F[Linked gym membership / digital card]
    F --> G[Staff prepares existing package obligation]
    G --> H[Member pays gym directly outside TitanForge]
    H --> I[Electronic reference submitted: PENDING]
    I --> J{Staff independently checks receiving account}
    J -->|not verified| K[Rejected or still pending; no revenue]
    J -->|verified| L[Existing receipt / instalment service]
    L --> M[Balance and financial reports update]
    M --> N[Separate authorized membership activation policy]
```

**Request ≠ account link ≠ verified receipt ≠ membership activation.** Submission, approval and payment verification do not automatically activate paid access. Cash/POS receipts remain staff-recorded; no card number, PIN, OTP or banking login is requested. Transaction uniqueness and receipt idempotency prevent repeated verification from generating duplicate receipts. Financial reports count verified retained receipts—not unverified references.

### Security design

- Separate staff/member HttpOnly cookies and refresh-session families; no cookie-mode JWT storage in localStorage.
- Short-lived signed access tokens; hashed server-side refresh tokens, rotation, reuse detection and revocation.
- Production Secure cookies, explicit paths/SameSite policies, host-only scope and no permissive CORS wildcard.
- CSRF protection for login, registration, refresh, logout and state-changing business operations.
- Bounded authentication throttling, validation, generic unexpected-error responses and server-side diagnostic logging.
- Gym-specific authorization, opaque card identifiers and live **authenticated** card verification. A card is not a bearer login token or public financial directory.
- Dedicated payment-configuration encryption key, optimistic configuration versions and audit rows without copied bank details. Back up that key separately; losing it prevents decryption. Do not rotate it silently.
- Manual email delivery is operator-assisted; no unsolicited emails or external AI/payment API calls occur.

## Technology stack

| Layer | Implementation |
|---|---|
| Frontend | React 18.3, Vite 5.4, React Router, Axios, CSS design tokens |
| UI modules | Recharts, Leaflet/React Leaflet, existing QRCode React component |
| Backend | Spring Boot 3.5.16, Java 17 target, Spring Security, Bean Validation |
| Persistence | Spring Data JPA, Hibernate, JDBC, MySQL 8 / InnoDB |
| Security | BCrypt, JWT signing, HttpOnly cookies, CSRF, AES-GCM, JDK cryptography |
| Verification | JUnit/Spring tests, MockMvc, real HTTP, H2, disposable MySQL, Node test runner and Chrome/Playwright verification harness |

No animation library, paid provider, payment SDK or new runtime dependency was added for gym payment management. Recent local checks used JDK 26 on Windows while the Maven compilation target remains Java 17.

## Repository layout

```text
backend/
  src/main/java/com/titanforge/gym/
    config/ controller/ dto/ exception/ intelligence/
    model/ repository/ security/ service/
  src/main/resources/
    application*.properties
    db/                         # reviewed additive SQL + schema-only baseline
  src/test/java/                # isolated regression and integration tests
frontend/
  src/
    api/ auth/ context/ hooks/ utils/
    components/ pages/ routes/ styles/
  tests/                        # Node frontend tests
  public/fonts/                 # self-hosted fonts and adjacent OFL notices
  verification/                # reusable launchers, evidence and migration notes
docs/
  screenshots/                 # optimized, synthetic application captures
  PUBLIC_RELEASE_SECURITY.md
```

## Installation

### Prerequisites

- Java 17+ and Maven; use a compatible installed JDK with `JAVA_HOME` set to its root.
- Node.js 20.19+ or 22.12+ (Vite 7 requirement) and npm; recent verification used Node 26.13.1.
- MySQL 8 and an authorized, restricted application account. This project does not change MySQL users or permissions.
- An empty local database for a fresh installation, or an explicitly reviewed migration plan for an existing one.

### Fresh local installation (never run over an existing database)

1. Clone the repository and install frontend packages with `npm ci` inside `frontend`.
2. Create a separately named **empty** database, such as `titanforge`, through your authorized MySQL administration process. Import the schema-only baseline **once**, from the repository root:

   ```text
   mysql --user=YOUR_EXISTING_DB_USER --password --database=titanforge --execute="source backend/src/main/resources/db/portfolio-schema.sql"
   ```

   The password is entered at the MySQL prompt. The baseline has no `DROP`, data rows, passwords, demo logins or owner assignments. It is **not** an upgrade script; do not import it into the working `dump` database or rerun already-applied migrations.
3. Configure backend variables in your shell/IDE secret environment. Spring Boot **does not automatically load `.env` files**. [Backend template](backend/.env.example) values are placeholders, not credentials:

   ```dotenv
   SPRING_PROFILES_ACTIVE=verification,cookie-local
   TITANFORGE_DB_URL=jdbc:mysql://127.0.0.1:3306/titanforge?connectionTimeZone=UTC&forceConnectionTimeZoneToSession=true&sslMode=DISABLED
   TITANFORGE_DB_USERNAME=<restricted-application-user>
   TITANFORGE_DB_PASSWORD=<from-your-local-secret-store>
   TITANFORGE_JWT_SECRET=<at-least-32-random-UTF-8-bytes>
   TITANFORGE_PAYMENT_CONFIG_KEY=<Base64-of-32-random-bytes-from-secret-store>
   TITANFORGE_AUTH_MODE=cookie
   TITANFORGE_MULTIGYM_ENABLED=true
   TITANFORGE_ENROLLMENT_ENABLED=true
   TITANFORGE_GYM_PAYMENTS_ENABLED=true
   TITANFORGE_CORS_ALLOWED_ORIGINS=http://127.0.0.1:5173,http://localhost:5173
   ```

   Loopback HTTP/TLS-disabled MySQL is local-development-only. Production deployment is deferred; it requires HTTPS, Secure cookies, verified MySQL TLS and an independently reviewed operational setup. Never use `cookie-local` to serve a public HTTP site. Never place a DB password, signing secret or encryption key in a `VITE_*` variable.
4. For a fresh first Admin only, use the existing opt-in local bootstrap: provide `TITANFORGE_LOCAL_ADMIN_ENABLED=true`, `TITANFORGE_LOCAL_ADMIN_USERNAME` and a secret `TITANFORGE_LOCAL_ADMIN_PASSWORD` of at least 12 characters. Temporarily add the `local` profile, **but override its schema/seed defaults**:

   ```text
   mvn spring-boot:run -Dspring-boot.run.profiles=verification,cookie-local,local -Dspring-boot.run.arguments="--spring.jpa.hibernate.ddl-auto=validate --spring.sql.init.mode=never"
   ```

   Disable bootstrap and remove `local` on subsequent runs. The normal `local` profile otherwise enables schema updates/catalogue seeds and is unsuitable for checking an existing working database. No predictable demo password is shipped.
5. Create `frontend/.env.local` containing only public flags:

   ```dotenv
   VITE_AUTH_MODE=cookie
   VITE_MULTIGYM_ENABLED=true
   ```

6. Normal backend start (from `backend`, environment already configured): `mvn spring-boot:run`. Normal frontend start, in another terminal (from `frontend`): `npm run dev -- --host 127.0.0.1 --strictPort`.
7. Open **http://127.0.0.1:5173**. The operator must deliberately provision gym/staff/package ownership. No historical relationship is inferred, no customer account is pre-created and no receiving account is preconfigured.


## Phase 7C release clearance

A SHA256-verified Gitleaks release scanned all local Git history and all 1,455 stored blobs (85.5 MB, including 375 unreferenced/unmapped blobs), plus current eligible source. The four historical credential occurrences remain genuine; eight historical scanner matches and four current matches are isolated test fixtures, not active deployment credentials. No values were emitted or history rewritten. Redacted scan result (private verification evidence; not distributed).

The shared administrator credential still requires an owner decision before rotation; the application continues using its dedicated runtime account. Original-code MIT approval is complete. React Leaflet?s terms, backend binary redistribution notices and asset provenance remain separately applicable; the publication copy excludes unverified auth imagery. The static showcase uses only locally licensed fonts and synthetic captures. Full Phase 7C report (private verification evidence; not distributed).

An opt-in `prod,railway` profile and [combined build](deploy/railway/Dockerfile) prepare same-origin production assets without another public process. Production TLS and narrow trusted ingress remain mandatory. This does not change the existing local/Compose setup or activate a Railway deployment.

## Phase 7A security and measured optimization

- Byte-accurate BCrypt input validation on staff/member login and signup; overlong aliases are rejected, never silently truncated. Existing BCrypt hashes remain compatible.
- Bounded JSON parsing and correct generic 400/415 errors for malformed/invalid requests, without internal exception text.
- Control-character-safe local return paths and session/workspace-aware financial downloads that suppress stale responses after logout.
- Patched React Router/Axios/Vite and Spring Boot 3 maintenance dependencies; npm audit has zero reported findings. Three conditional Spring advisories remain documented rather than hidden.
- Current-reminder loading: **9 ? 4 prepared statements** on the same two-gym fixture. Date changes do not reload current-state reminders. No production-latency claim is made.
- Initial gzip JavaScript increased **83,933 ? 91,702 bytes** for the security-maintenance updates. Charts, maps and route groups remain lazy-loaded; this is not a bundle-size improvement.
- No schema change, credential/key rotation, history rewrite, publication or working financial test write. All 25 working tables and schema reconciled unchanged.

See Phase 7A results (private verification evidence; not distributed), [release gates](docs/PUBLIC_RELEASE_SECURITY.md) and [planned history-remediation procedure](docs/PHASE7B_HISTORY_REMEDIATION.md).

## Optional deployment and demonstration

- [Docker/Compose production frontend, private backend/MySQL, TLS, secrets and backup procedure](docs/DEPLOYMENT.md). Container execution is **not yet verified**; Docker is unavailable on the development machine.
- **Preferred optional full-stack candidate (not deployed):** [Railway Free](docs/RAILWAY_FREE.md), one React/Spring same-origin service plus private MySQL. Do not pursue it unless reliable zero-cost compatibility and the documented TLS/proxy gates are demonstrated. GitHub Pages is the release presentation target.
- **Permanent zero-recurring-fee presentation:** [GitHub Pages showcase](showcase/README.md), static HTML/CSS with synthetic captures and no live login/database.
- [Free provider address and optional student .dev domains](docs/DOMAIN_STRATEGY.md); no availability, registration or lifetime-free renewal claim.
- [Azure guide](docs/AZURE_STUDENTS.md) is retained as historical optional preparation, not the preferred hosting recommendation.
- [Fresh synthetic demonstration workflow](docs/DEMO.md); no working database is distributed. The seed is explicit, empty-install-only and never creates paid benefits.
- [Software/asset licensing inventory](docs/ASSET_NOTICES.md). No repository-wide license is asserted.
- [Latest native MySQL dashboard desktop](docs/screenshots/phase7b-dashboard-desktop.jpg) / [mobile](docs/screenshots/phase7b-dashboard-mobile.jpg): actual synthetic aggregates, not commercial results.

```mermaid
flowchart LR
  B[Browser] -->|same-origin HTTPS| N[Nginx / React production]
  N -->|private trusted proxy| A[Spring Boot]
  A -->|verified MySQL TLS / CRUD| D[(Independent persistent database)]
  S[Private mounted configuration] --> A
```

A history-free allowlisted source candidate can be prepared with `node deploy/export-public.mjs --output NEW_LOCAL_DIRECTORY` after reviewing the release gates. It does not initialize Git, publish, rewrite the original private history or copy private verification material. Use the portable setup in a snapshot; the machine-specific working launcher is deliberately excluded.

## Testing and evidence

```text
# backend — isolated H2/mocks by default, not the working MySQL database
mvn test

# frontend
npm test
npm run build
```

Disposable MySQL and browser runs use guarded verification targets and synthetic accounts. MySQL credentials are supplied privately; test guards reject the working database. Tests exercise role/tenant boundaries, email/link consent, replay/duplicate prevention, monetary precision, partial/full receipts, reporting and session security. Phase 6E evidence (private verification evidence; not distributed) distinguishes current results, retained runs, skips and deferred acceptance.

The local Chrome harness expects ignored synthetic fixtures and browser tooling; those are not portable installation credentials. A clone can run the standard Maven/Node suites without the owner's private files. Never request real application credentials merely to run isolated development tests.

| Evidence | Verified result |
| Phase 7B focused backend/configuration | 28 passed across focused runs; existing full Phase 7A evidence reused |
| Phase 7B fresh native MySQL / Chrome | 34 passed, CRUD-only runtime, synthetic data; no working writes |
| Phase 7B frontend | 62 passed; production build passed |
|---|---|
| Phase 7A backend regression | 260 passed; 6 intentional skips; historical-key rejection included |
| Phase 7A disposable MySQL | 26 passed: analytics, verified payments and authorization |
| Phase 7A isolated Chrome | 72 passed: enrollment, cards, payments, analytics, exports, sessions, coach and responsive layouts |
| Latest focused payment service tests | 10 H2 passes; 10 MySQL passes after UTC/package-context corrections |
| Phase 6F analytics | 12 H2 passes + 12 disposable MySQL passes, including month-boundary regression |
| Reporting compatibility | 31 passes; 1 intentional MySQL-only experiment skip |
| Phase 7A frontend regression | 62 passes; Vite 7 production build passed |
| Phase 6F isolated Chrome | 24 passes: charts, dates, authorization, exports, stale snapshots and responsive layouts |
| Phase 6E retained browser evidence | 24 payment checks + 15 enrollment prerequisites passed |
| Phase 7A working-site browser smoke | 15 anonymous/read-only checks passed; verified artifact installed |
| Documentation/empty-schema verification | 4 capture/width checks; 25 empty MySQL tables imported/reconciled |

The backend skips include explicitly opt-in restored-copy checks executed separately and existing optional performance/index experiments. Backend unit/MockMvc/H2, real HTTP, disposable MySQL, synthetic browser and working-site checks are **different evidence classes**. No unexecuted real-account check, actual bank transfer, email delivery or production deployment is claimed as passed. No benchmark or commercial adoption claim is made.

The final Phase 6F artifact was deployed without schema changes. Read-only fingerprints reconciled all 25 working tables; no financial test data was inserted. See runtime evidence (private verification evidence; not distributed), integrity evidence (private verification evidence; not distributed) and synthetic browser evidence (private verification evidence; not distributed). Unrelated full-regression evidence was reused, not rerun for closure.

## Limitations and roadmap

- Real-account authenticated acceptance and actual email delivery are deferred **Phase 7** production requirements, not passes. Mailbox codes require an operator's ordinary mail client. See [Phase 7 acceptance/security gates](docs/PHASE7_ACCEPTANCE.md); Phase 7 preparation is complete; these operational checks remain deferred.
- True historical acquisition and expiry-cohort retention require complete immutable term history. Phase 6F reports defined link growth and observed repeat-funded activation share instead. Historical timestamp provenance/per-gym local-time interpretation still needs review; old rows are never silently converted.
- Unknown historical gym ownership intentionally remains unassigned; packages/staff must be legitimately configured before real gym requests can be used.
- Paid access is a separate authorized workflow, not a side effect of request/reference submission or receipt recording.
- Legacy platform-plan pages and quota rules are retained for compatibility; they are not marketed as universal gym subscriptions. A future gym-only check-in policy needs coordinated review rather than silently changing existing entitlements.
- New online customers still need Staff to create/match a gym desk record through existing registration before in-person linking approval.
- Reference review is manual, not bank reconciliation automation or fraud-proof proof of funds. Operators must check their own receiving accounts and avoid recording the same transfer through an unrelated legacy manual entry.
- Self-service password recovery, account merge/unlink, per-gym Admin roles, automated email, production observability and deployment remain future work.
- Future commercial integrations should use explicit provider adapters/webhooks and idempotent domain services, without conflating unverified events with collected revenue. Centralized collections, universal subscriptions, settlement, commissions and payouts remain deferred.

## Public-release safety and licensing

Review [the public-release security checklist](docs/PUBLIC_RELEASE_SECURITY.md) before changing repository visibility. Current-tree scans do not prove Git history is clean. Do not commit `.env` files, DPAPI credentials/keys, database backups, logs, real customer exports or screenshots containing real data. Public release and Git-history rewriting require explicit owner approval; neither is performed by development scripts.

Self-hosted fonts retain their adjacent [SIL OFL notices](frontend/public/fonts/README.md). Payment-provider names are descriptive labels, not logos, endorsements or affiliations. Remote gym photography/map tiles are not redistributed as documentation assets; verify their licenses, attribution and service terms independently before public distribution/deployment. The documentation gallery uses the application's CSS atmosphere, synthetic gym/card data and empty receiving fields.

TitanForge?s original code is licensed under the [MIT License](LICENSE), explicitly approved by the owner. [License scope](LICENSE_SCOPE.md) preserves third-party licenses, restrictions, copyrights and attribution. Dependencies and assets are not blanket-relicensed; future binary releases require their own compliance review.

Phase 6F reviewed the four historical configuration occurrences: they are two real literals repeated across two commits, not harmless placeholders. The DB password matched the protected local credential at review and needs owner-approved coordinated rotation. The historical JWT literal differs from the current key; verify retirement elsewhere instead of rotating the current key unnecessarily. No values were displayed, credentials rotated, history rewritten or visibility changed. Redacted findings (private verification evidence; not distributed) and [remediation actions](docs/PHASE7_ACCEPTANCE.md) remain publication gates.

## Author

[malik-nivyan](https://github.com/malik-nivyan) — confirmed from this repository's GitHub remote metadata. No personal email address is published here.

## Final publication preparation

Use the [separate GitHub Desktop publication instructions](docs/PUBLISH_WITH_GITHUB_DESKTOP.md), not this original private repository. The prepared source-only and static-only folders have no old Git history and are independently assessed. No publication, push, history rewrite or administrator rotation has been performed. The owner has approved MIT for original code; publication itself remains an owner-controlled manual action. [Third-party notices](docs/THIRD_PARTY_NOTICES.md) retain upstream terms; the public copy replaces the unverified authentication photograph with original SVG atmosphere. The working application is unchanged. [Security applicability](docs/RELEASE_APPLICABILITY.md) distinguishes current non-triggering advisories from future deployment requirements.

## Publication closeout

Two independent history-free publication folders are finalized outside the original private repository. Publish the sanitized source first as `malik-nivyan/titanforge-source`, then the static showcase as `malik-nivyan/titanforge-showcase`; these are planned repository coordinates, not a claim of existing public repositories. The showcase links to that source and explicitly has no live application yet. [Manual publication instructions](docs/PUBLISH_WITH_GITHUB_DESKTOP.md) cover GitHub Desktop and free github.io Pages. [Repository descriptions/topics](docs/REPOSITORY_METADATA.md) are ready to copy. No automated publication, deployment, administrator rotation, domain purchase or paid subscription occurred. Development is concluded; unverified operational acceptance remains documented.
