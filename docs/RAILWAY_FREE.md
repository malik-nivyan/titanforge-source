# Railway Free — preferred hosting candidate, not a free-fit promise

Reviewed **2026-12-13** against Railway's current official documentation. Azure is no longer the preferred option; its older guide is retained only as historical optional preparation. **No Railway account/project/service/domain was created, no subscription activated, and no application was deployed.**

## Decision for maximum portfolio value

Use the lightweight **GitHub Pages showcase** as the permanent, no-recurring-fee presentation, and keep the complete React/Spring Boot/MySQL demonstration runnable locally. Railway Free is the first candidate for an **optional, intermittent full-stack demonstration**, subject to the resource gates below. The current application has **not** been proven to fit its limits; do not advertise a permanent free live backend. This preserves the existing architecture instead of switching databases or rewriting the application solely for a free host.

## Current Free limits and costs

The Free plan now includes **USD5 of resource usage each month**, not the older USD1 allowance; this changed on December 4,2026. It does not require a credit card. Unused credit does not roll over. The new-account Trial is a distinct temporary allowance, not evidence of long-term capacity. When monthly credit is exhausted, services stop until the next cycle unless the owner explicitly upgrades; no upgrade is authorized here. [Free plan](https://docs.railway.com/pricing/free-plan), [December 4 change](https://railway.com/changelog/2026-12-04-free-plan-5-dollars).

| Constraint | Current Free allowance | TitanForge consequence |
|---|---|---|
| Services | 1 project, up to 3 services | A combined web/API service plus private MySQL fits the service-count allowance |
| RAM / CPU per service | 0.5GB / 1 vCPU | Must measure both JVM and MySQL separately; shared credit is not a memory quota |
| Persistent storage | 1 volume, up to 0.5GB | Reserved for MySQL, including system files, logs, metadata and growth—not just application rows |
| Ephemeral storage / image | 1GB / up to 4GB | Build output/image size and export temporary files need checks |
| Custom domain on containers | Not included on Free | Use a provider-generated address for the full application |

Resource limits come from [plan specifications](https://docs.railway.com/pricing/plans) and the [Free plan comparison](https://docs.railway.com/pricing/free-plan). A free static Railway Website is a different product: it runs no application container, so it does not host Spring Boot or MySQL.

Current usage rates are **USD10/GB-month RAM**, **USD20/vCPU-month CPU**, **USD0.05/GB egress**, and **USD0.15/GB-month volume storage**. Illustratively, two services averaging 0.25 GB each around the clock use the entire USD5 on **RAM alone**, before CPU/storage/egress; two at 0.5 GB each imply USD10 of RAM usage. These are arithmetic scenarios, **not measured TitanForge usage or a hosting quote**. [Resource pricing](https://docs.railway.com/pricing).

## Real limitations to test, not hide

- Existing Compose preparation budgets **1GiB each for backend and MySQL**, plus 128 MiB Nginx. These are conservative configured limits, not measured consumption, and are not directly compatible with Free's per-service cap. A smaller live demonstration may be possible only after bounded profiling; never reduce security or change the database just to fit.
- A read-only Windows sample found no running Java process at the time of this review. The shared native MySQL server showed roughly 73 MiB working set and 708 MiB private allocation. Windows residency/private allocation are **not container RSS or an isolated MySQL benchmark**, and that server contains more than the demo database. They do not prove a 0.5 GB fit.
- A fresh application schema's logical size does not establish physical volume fit. Check an **empty/new MySQL data directory**, InnoDB system files, redo/undo logs, actual data, startup recovery, backups and headroom against 0.5 GB. Railway counts filesystem metadata too. No working `dump` copy is a deployment input. [Volume limits and billing](https://docs.railway.com/volumes/reference).
- Sleeping is based on outbound inactivity. Open database pools/private-network traffic can keep services awake; cold starts can return 502. Therefore "no visitors" does not guarantee zero compute. Existing Hikari/health behavior needs a measured sleep/wake experiment, not speculative tuning. Do not use uptime pingers to keep the Free app awake. [Serverless behavior](https://docs.railway.com/deployments/serverless).

**Clearance criterion:** both services must start and survive representative auth, refresh, concurrent requests, financial exports and idle/wake cycles within their individual RAM/storage ceilings, while total measured monthly usage stays under the free allowance. No such Railway/container acceptance was executed; Docker/provider access is unavailable in this session. Logs, OOM behavior, database recovery, export temp space and retention must be checked before any owner-approved hosting.

### Narrowly scoped native measurements

Read-only inspection of the retained **tiny Phase 7B synthetic database**, not `dump`, reported **1,310,720 bytes (1.25 MiB)** of table data plus index allocation. Shared native server settings reported a **134,217,728-byte (128 MiB) buffer pool** and **104,857,600-byte (100 MiB) redo capacity**. The legacy log-file-size variable was 50,331,648 bytes (48 MiB); it is **not an additional measured per-service allocation** to blindly add to redo capacity.

These figures do not establish a complete Railway MySQL volume size or container memory footprint. The buffer pool is memory, the data/index estimate omits engine/system/undo/binlog files and free-space allocation, and the host server serves multiple databases. Uploaded assets and backups would add storage if placed on that volume. The only safe quota test is a fresh, independently configured disposable MySQL service's **physical** data directory, measured alongside startup/recovery behavior and growth. No such hosted measurement is claimed.

## Same-origin, private-database candidate

### Local cohosting compatibility measurement

The packaged React production build was served directly by Spring Boot and exercised with synthetic cookie login, protected APIs, two independent sessions and restoration on the disposable native MySQL fixture. After that focused run, a Windows JVM sample showed **261.2 MiB working set / 265 MiB private allocation**, with explicit 192 MiB heap, 128 MiB maximum metaspace and 48 MiB code-cache settings. This is a short native JDK26 sample, not Linux container RSS, a load/export peak, a billing average or proof of the Railway 512 MB ceiling. Do not add the shared MySQL process measurements and call the sum a hosted bill. Container startup, sustained peak memory, exact physical volume size and actual Railway monthly usage remain unexecuted acceptance gates.

```mermaid
flowchart LR
    V[Visitor] -->|Automatic public HTTPS / generated address| W[One service: React production assets + Spring Boot]
    W -->|Private network / restricted runtime account| D[(Separate MySQL service + persistent volume)]
```

Package the existing React production build into the same Java web service. Keep relative `/api` requests and separate staff/member HttpOnly cookies; do not place credentials in `VITE_*`. Only web/API is publicly exposed. MySQL has no public proxy and is referenced through its private service address, with a dedicated CRUD-only application identity and independently generated credentials/keys. Railway documents encrypted private networking, but that does **not** justify disabling the application's existing production database TLS/identity validation. Establish a supported trusted database-certificate configuration first. [Private networking](https://docs.railway.com/networking/private-networking).

Prepared opt-in files:

- [Single-service multi-stage Dockerfile](../deploy/railway/Dockerfile) builds React into Spring Boot's static resources and runs one non-root Java process, not a separate Nginx container.
- [Railway configuration](../deploy/railway/railway.toml) selects that Dockerfile and the generic `/api/health` probe. Select this configuration path explicitly; having it in Git is not deployment authorization.
- [Public placeholder template](../deploy/railway/.env.example) lists provider variables. It contains no actual credentials and is not a file to populate and commit.
- [Backend opt-in profile](../backend/src/main/resources/application-railway.properties) must be activated with **`prod,railway`**, never `cookie-local`. It accepts Railway's assigned `PORT`, serves the SPA through the same origin, keeps schema validation/no seeding and Secure cookie mode, and starts with a small connection pool. JVM/pool/thread budgets are candidate settings, **not tested Free-plan load capacity**.

Before activation, supply the exact assigned `TITANFORGE_PUBLIC_ORIGIN`, a **verified ingress-only** `TITANFORGE_TRUSTED_PROXY_REGEX`, and independent secrets through the provider's protected configuration. Do not guess provider CIDRs or use `.*` to trust arbitrary forwarding headers. Confirm how the current ingress sanitizes and forwards protocol/host/port, then test that spoofed direct forwarding headers cannot create a trusted HTTPS request.

MySQL must present a certificate whose SAN matches the selected private hostname and whose CA is in the configured truststore. The placeholder URL expects a public-CA-only PKCS12 file at `/run/config/mysql-ca.p12`; arrange its approved image/runtime injection and verify readability rather than assuming a provider variable creates a file. A default one-click MySQL service is **not** proven to meet this certificate/hostname contract. Keep `sslMode=VERIFY_IDENTITY`; missing CA support or hostname mismatch is an activation blocker, not permission for an insecure fallback or a new schema migration.

Railway offers automatically renewed HTTPS certificates and provider-generated domains. `https://titanforge.up.railway.app` is a **desired example, not a reserved or availability-verified address**; accept another generated name if necessary. Use the exact assigned origin in CORS/CSRF checks, keep production Secure cookies, and verify the trusted ingress/forwarded-header boundary instead of trusting arbitrary request headers. Configure the assigned service port/health endpoint and same-origin SPA routing before deployment. The existing Docker-Compose fixed-IP proxy trust is not portable to Railway unchanged. [Public networking](https://docs.railway.com/networking/public-networking).

## Zero-cost controls and safe fallback

Before a separately approved trial, verify the account is actually on **Free**, do not add a paid subscription, and use hard usage/resource limits where available. Watch combined CPU/RAM/volume/egress, keep data synthetic and retention small, and retain encrypted local recovery. Private database URLs avoid unnecessary public-network exposure/egress. Never commit the service secret values, generated deployment credentials or database export. [Cost controls](https://docs.railway.com/pricing/cost-control).

If either the 0.5 GB per-service ceiling, 0.5 GB physical MySQL volume or monthly credit cannot support the measured workload, **stop the live-hosting attempt rather than upgrading or weakening controls**. The genuinely free, minimum-maintenance alternative is the static GitHub Pages project showcase plus local full-stack demonstration. GitHub Free supports Pages from a public repository; use a **separate reviewed showcase repository**, preserving the original private repository. Pages is static hosting, not Spring/MySQL hosting, and must not process logins, payments or sensitive transactions. Its published-size limit is 1 GB and soft bandwidth limit 100 GB/month—far above this small screenshot showcase, but subject to current provider terms. [Pages limits](https://docs.github.com/en/pages/getting-started-with-github-pages/github-pages-limits), [Pages overview](https://docs.github.com/en/pages/getting-started-with-github-pages/what-is-github-pages).

No alternative is presented as a guaranteed permanently free managed MySQL+JVM host. Trial credits, student offers, sleeping instances and availability-dependent free VM capacity are not equivalent to such a guarantee.
