# TitanForge static portfolio showcase

This directory is a **self-contained static site**, prepared but not published. It has no JavaScript dependency, backend, database, login form, tracking, third-party network request or recurring infrastructure requirement. Asset and section URLs are relative; ordinary GitHub source links are explicit external navigation. It works at a project Pages prefix such as `/REPOSITORY/` as well as a custom domain root.

## Preview

Serve this folder with any local static HTTP server. A dependency-free Node preview is included; from the repository root:

```text
node showcase/preview.mjs
```

To test project-prefix paths use `node showcase/preview.mjs --base=/TitanForge/` instead. Opening `index.html` directly also works; HTTP preview is preferable for final browser checks. There is no build step or package installation.

## GitHub Pages preparation — owner action, not performed

1. The owner has explicitly approved MIT for original authorized work; retain that license and the font notices. Publication is still a manual owner action and has not occurred.
2. Publish only a reviewed static candidate, preserving the original private repository. Do not publish private history, backups, configuration, working database, credentials or internal reports.
3. Configure an approved Pages artifact containing `index.html`, `styles.css`, `.nojekyll` and `assets/` **at the artifact root**. The local preview server and verification notes are not required in the published artifact. No automatic deployment workflow is installed by this task. The owner can later choose an Actions workflow or a separate public Pages repository after approval; do not point Pages at the application's entire private tree.
4. Confirm the generated Pages URL, relative asset loading at the repository prefix, mobile/keyboard/reduced-motion behavior, and HTTPS. No domain registration or live server link is assumed.

GitHub Pages hosts static presentation files only. It does not host Spring Boot or persistent MySQL. The showcase explicitly directs visitors to a local synthetic demonstration rather than advertising a nonexistent live demo. A provider-generated full-stack URL must be added only after a deployment is authorized, verified and actually available.

## Asset provenance

- `assets/home-desktop.jpg`, `dashboard-desktop.jpg`, and `member-card-mobile.jpg` are exact copies of the corresponding `docs/screenshots/phase7b-*` captures. They show a separately initialized synthetic MySQL demonstration, not the working database. The dashboard's PKR100 receipt/PKR200 balance are actual synthetic calculations, not real financial records or adoption claims.
- The QR/card identifier is public-facing and is not a session/access token. No password, verification code, personal contact, receiving account or real customer appears.
- `forge-mark.svg` is the existing project mark. Original-work MIT permission has been explicitly approved; third-party/trademark rights are not expanded.
- Inter and Space Grotesk are self-hosted existing font assets with their adjacent SIL OFL license files retained here. No web font CDN is contacted.
- CSS/HTML provide the architecture diagram and visual treatments. No screenshot was fabricated, regenerated or edited.

Local verification results are recorded separately by the implementation agent. No public deployment, custom domain, commercial readiness or operational acceptance is claimed by the static site.

## Actual local verification

Headless Chrome at a simulated `/TitanForge/` Pages project prefix passed **23 checks**: local image/font loading, section links, skip-link keyboard focus, navigation, static-only disclosures, absence of forms/runtime scripts/external requests, no uncaught errors/missing responses, source-image identity and widths **375/768/1024/1440px**. After visually reviewing desktop/mobile captures, the mobile headline was compacted and all four widths passed a focused recheck. Detailed local verification reports and preview captures are retained privately; they are deliberately not included in this public source candidate. No hosted verification is claimed.

## Final publication closeout

Original authorized work is MIT-licensed; retain the root LICENSE when preparing a standalone showcase. Publish the separate sanitized `malik-nivyan/titanforge-source` repository first, then the showcase. The Source code navigation and View source on GitHub button target that planned source URL; it is not claimed to exist before publication. Update those links if the owner/repository name changes. The LIVE_APPLICATION_LINK comment is reserved for a separately authorized, verified live deployment; the current page explicitly says no live app is deployed.

Descriptions/topics and exact free Pages instructions are in the parent repository?s publication documents. No custom domain, Azure, paid service or automatic workflow is needed. The prior23 checks remain historical evidence; closeout tests cover the changed navigation/CTA layout only.
