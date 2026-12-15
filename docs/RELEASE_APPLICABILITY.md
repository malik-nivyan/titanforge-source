# Final source-release security assessment


**Publication closeout:** original authorized code now has explicit MIT approval. The separate history-free source-only and static-only artifacts are cleared for manual owner publication with retained third-party terms. This does not clear original private history, future binary redistribution or live-production requirements. Nothing has been published or deployed.

Reviewed 2026-12-14. This is a source/candidate assessment, not a production certification. Existing successful Phase7A–7C suites are reused; no database, account permission or credential change is needed for this assessment.

| Version-level advisory | Required behavior | Current applicability |
|---|---|---|
| CVE-2026-59281 | HTML-escaped binding errors rendered with affected field-error accessors | Not triggered by the current JSON error DTOs rendered as React text; no EscapedErrors/HTML-escaping flow found |
| CVE-2026-47890 | Server-sent events carrying rendered view fragments controlled by an attacker | No SSE/view-fragment implementation found |
| CVE-2026-47884 | XsltView with an implicit view name through a broad mapping | No XsltView; the optional SPA controller explicitly forwards to static index.html |

Primary notices: [escaped errors](https://spring.io/security/cve-2026-59281/), [SSE fragments](https://spring.io/security/cve-2026-47890/), [XSLT](https://spring.io/security/cve-2026-47884/). The dependency version remains flagged; do not call it patched or give an unrestricted clean dependency bill. Reassess before enabling these features. A paid enterprise patch or major framework upgrade is not introduced merely to remove a non-applicable alert from this source release.

## Separate release boundaries

- **Original private repository:** contains known historical secrets. Keep private; no history publication/rewrite is authorized. Treat the administrator account as potentially shared and do not rotate it without separate explicit approval. Preserve the dedicated runtime account and protected recovery stores.
- **New source-only candidate:** no Git history, actual deployment secret, working data, backups, logs, dependency directories or compiled application binaries. The four scanner matches are reviewed isolated test fixtures, not active credentials. Original-history exposure does not become part of this new snapshot. Original-code licensing, third-party terms and final owner publication approval still apply.
- **Independent static showcase:** does not contain the backend, authentication code, MySQL driver, React Leaflet runtime, private history, login forms or actual customer information. It uses original HTML/CSS/branding, local fonts with retained OFL notices and synthetic captures. Full-stack hosting/real-account/email acceptance is not a prerequisite for a truthful static presentation, but original-work licensing and owner publication approval are still required.

The public source-copy preparation substitutes the unverified remote authentication photograph with the project's decorative SVG. It does not alter the private working authentication page. No working gym images/data are exported. Future gym-owner images require their own provenance review; copying an image URL is not proof of a redistribution license.

## Still unverified

Real-account authenticated acceptance, controlled actual email delivery, production hosting/TLS/proxy behavior, Docker image security/notice compliance, recovery operations and Railway zero-cost fit remain deferred. They must not be represented as passed checks or advertised as a live hosted platform. Railway is optional; no additional deployment work or subscription is authorized here.

Protected temporary Phase7C audit copies remain untouched after the prior cleanup-policy rejection. They are excluded from both publication folders. Publication instructions never point GitHub Desktop at the original repository or those copies.
