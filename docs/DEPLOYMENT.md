# Optional Docker deployment — prepared, not deployed

The working `dump` database is **never** a deployment input. Preserve the original private repository. Docker is unavailable on the current development machine, so image builds, Compose startup and container TLS remain **unexecuted acceptance checks**. A separate native MySQL fresh installation was tested; see the Phase 7B report for actual results.

## Architecture

```mermaid
flowchart LR
    Browser -->|HTTPS 443 / same origin| N[React production assets / Nginx]
    N -->|private network / forwarded HTTPS| B[Spring Boot / non-root]
    B -->|verified TLS / CRUD account| M[(MySQL persistent volume)]
    S[Independent secret files] --> B
    S --> M
    M -->|encrypted backup / separate recovery keys| R[Private recovery storage]
```

Only frontend ports are published, bound to loopback by default. Backend/MySQL have no host ports. JWTs remain HttpOnly cookies; frontend production mode is cookie/multi-gym at build time. Nginx overwrites forwarded headers. Tomcat and rate limiting trust only the configured frontend private IP, not arbitrary clients. If changing the fixed Docker subnet, update **all** IP/trust settings together and rerun origin/forwarded-header tests. Do not mix `prod` with `local`/`cookie-local`.

## Prepare a new isolated installation

Requirements: Linux containers, Docker Engine/Desktop with Compose v2, Node for the preparation utility, OpenSSL and a JDK with keytool. Host target: x86-64 Linux, 2 vCPU/4 GiB RAM and 32–64 GiB persistent disk for a small portfolio demonstration. Build images locally if a small VM cannot accommodate compilation. These are planning estimates, not measured load capacity.

From the repository root:

```sh
cp deploy/.env.example deploy/.env
node deploy/prepare-local.mjs --local-tls
docker compose --env-file deploy/.env config --quiet
docker compose --env-file deploy/.env build
docker compose --env-file deploy/.env up -d mysql
docker compose --env-file deploy/.env --profile demo run --rm demo
docker compose --env-file deploy/.env up -d backend frontend
docker compose --env-file deploy/.env ps
```

The generator refuses to overwrite any existing secret/TLS directory. It creates independent random root/runtime DB credentials, JWT, payment encryption key and demo password; no values are printed or reused from the working installation. `.env` has public routing settings only. Spring explicitly imports Compose's mounted configuration tree—Spring does not auto-load `.env` files. [Compose secrets](https://docs.docker.com/compose/how-tos/use-secrets/) provide per-service file mounts, not a cloud secret vault or automatic at-rest encryption.

On Windows set `JAVA_HOME` and, if OpenSSL is not on PATH, `OPENSSL_BIN` to the installed executable. Restrict `deploy/secrets` and `deploy/tls` NTFS access to the operator/required Docker service before generation. On Linux the secret directory is owner-only (0700); mounted secret files are readable by non-root containers, but host users cannot traverse the directory. Compose file-secret `uid`/`mode` remapping is not portable. Store these directories outside shared/synced folders.

The MySQL service must be able to read its private server key. Confirm the selected image's mysql UID/GID (`docker run --rm --entrypoint id mysql:8.0 mysql`), then set ownership/read permission of `deploy/tls/mysql/server-key.pem` for that identity; retain an operator-only parent directory and do not make the CA signing key readable to the server. Only the server certificate/key and public CA/truststore need mounting; keep the CA signing key outside that mount for a real deployment. On Docker Desktop confirm bind-mount readability rather than assuming Linux ownership mappings.

TLS details:

- Local frontend certificate is self-signed for localhost/127.0.0.1 and expires after 30 days. Default URL: `https://localhost:8443`. It is **not** a production certificate. Do not disable system/browser verification globally; use a narrowly scoped local test or explicitly trust only your local demonstration certificate.
- MySQL certificate has `DNS:mysql` SAN and a private local CA. Connector/J uses `sslMode=VERIFY_IDENTITY` and an explicit PKCS12 truststore containing **only a public CA**, no private key. Its `public-ca-only` integrity password is a non-secret label, not a DB credential. Do not replace this with unverified TLS in production.
- For a real hostname, replace frontend TLS files with an authorized certificate chain/key, set `PUBLIC_ORIGIN=https://your-hostname`, `HTTPS_PORT=443`, `HTTP_PORT=80`, and deliberately change `BIND_ADDRESS` after firewall review. Nothing here obtains a domain, provisions a certificate service or opens the host firewall automatically.
- Secure cookies remain enabled in `prod`. The internal HTTP `/api/health` probe is the only explicit transport exemption; it returns generic UP/DOWN. Other cookie API requests still require trusted forwarded HTTPS. Nginx `/healthz` is frontend liveness; backend readiness checks a real pooled DB connection.

MySQL initializes the 25-table **schema-only** baseline and CRUD-only `titanforge_runtime` account on an empty volume. No `ALL`, DDL, grant option or global privilege is assigned. It requires SSL. Administrative initialization is separate from application runtime. Existing volumes are not reinitialized; never run `down -v` to repair a failure. Inspect partial initialization privately and recover through a reviewed process. Image tags are maintained-family tags, not immutable security certification: resolve approved digests and scan images before hosting. Review MySQL's supported maintenance line before commercialization.

### Existing native developer installation

Phase 7B prepared a separate loopback-only, TLS-required CRUD runtime account for `dump` and saved it in the ignored Windows DPAPI runtime credential store. The existing startup helper prefers that store and uses local MySQL TLS. A runtime login failure is **not** retried with administrator credentials. The old protected administrator store remains for approved recovery, not ordinary application access. Existing account privileges/passwords and all business records are unchanged. This mitigates runtime privilege exposure but **does not retire the historically exposed administrator password**; shared-account owner coordination remains a release blocker. Container deployments use different independently generated credentials, never either native credential store.

The demo CLI is an explicit optional profile, never an application startup seed. It locks and checks all 25 tables are empty, then inserts synthetic gyms/accounts/inactive memberships transactionally. It refuses a second run or a `dump` URL. No payment receipt or active paid access is seeded. Disable/remove the demo service and credentials from a real installation; create approved real operators through a controlled onboarding process instead.

## Backup and restore drill (Linux Bash)

Keep encrypted backups and payment-encryption-key recovery copies private and separate. Compose volumes are persistence, **not backups**. Before executing these commands, ensure the selected project is the intended independent deployment, not another installation.

```sh
mkdir -p deploy/backups
chmod 700 deploy/backups
set -o pipefail
docker compose --env-file deploy/.env exec -T mysql sh -c \
 'MYSQL_PWD="$(cat /run/secrets/root-password)" exec mysqldump --user=root --single-transaction --routines --triggers --events --no-tablespaces titanforge' \
 | openssl enc -aes-256-cbc -salt -pbkdf2 -iter 600000 -out deploy/backups/titanforge.sql.enc
```

OpenSSL prompts for a separate encryption passphrase; never put it in arguments/history. Verify both pipeline exits. Encryption success alone does not prove a good backup. Restrict the encrypted file and keep its passphrase outside this directory.

Restore into a **new**, separately named database, never over the source:

```sh
docker compose --env-file deploy/.env exec -T mysql sh -c \
 'MYSQL_PWD="$(cat /run/secrets/root-password)" exec mysql --user=root --execute="CREATE DATABASE titanforge_restore_check CHARACTER SET utf8mb4"'
openssl enc -d -aes-256-cbc -pbkdf2 -iter 600000 -in deploy/backups/titanforge.sql.enc \
 | docker compose --env-file deploy/.env exec -T mysql sh -c \
 'MYSQL_PWD="$(cat /run/secrets/root-password)" exec mysql --user=root titanforge_restore_check'
```

Then compare table counts, constraints, business-row fingerprints, exact receipt/obligation reconciliation and key-dependent decryption privately. Retain the source unchanged. Use a new restore-check name for each drill; do not drop or overwrite a previous database automatically. Standard SQL backups may contain personal/financial data and must never enter a public snapshot or image.

## Acceptance before cloud use

Verify image builds, startup order, proxy origin/Host handling, HTTP→HTTPS redirects, cookie attributes/CSRF, refresh/replay, two independent sessions, tenant isolation, readonly health output, volume persistence across ordinary restart, encrypted restoration and controlled shutdown. Native tests do not substitute for these container checks. Real-account/mailbox acceptance, historical credential remediation, licensing and remaining Spring advisories are still release gates. No cloud or public deployment is authorized by this document.
