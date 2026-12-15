# Documentation screenshot provenance

## Phase 7B fresh-install captures

The `phase7b-home-*`, `phase7b-member-card-*` and `phase7b-dashboard-*` JPEGs were captured from actual Chrome at 1440/375 CSS-pixel widths after fresh initialization of a separately named disposable MySQL database. A dedicated CRUD-only account ran the backend. Every account, gym, member and receipt is synthetic. The dashboard shows one actual synthetic PKR100 partial receipt and PKR200 remaining balance, calculated by the application; no business figures were painted into images. Memberships remain inactive. Card/QR identifiers are public verification IDs, not auth tokens.

Home captures use a separate anonymous context. Member cards and aggregate dashboard KPIs are component captures, avoiding personal contacts, receiving details, credentials, verification codes and transaction references. JPEG quality76 keeps source captures compact. All six captures were visually inspected; no real working data or email is involved. Fresh browser checks cover 375/768/1024/1440 widths and the tooltip-overflow correction. These are native MySQL/Chrome results, not Docker/cloud deployment evidence.

## Phase 6F analytics captures

The analytics-charts-desktop/mobile and analytics-kpis-desktop/mobile JPEGs are actual dashboard views backed by isolated synthetic H2 records. They contain aggregate demonstration figures, not real transactions/customers. Values were computed by the application, not painted into charts. Fixed navigation and focused skip-link helpers are excluded from component captures only; product keyboard navigation is unchanged.

Charts/KPIs identify the recorded business-clock zone. UTC links/audit events are grouped into that business zone; check-ins remain stored wall times. Zero-link months mean zero recorded links, not invented acquisition. Renewal percentage is observed repeat-funded activation share, not retention. Exact CSV/Excel data and stale-snapshot protection are covered by browser evidence (private verification evidence; not distributed).

All four captures are JPEG quality 76 at actual 1440/375 CSS-pixel widths. They include no passwords, receiving accounts, session tokens, personal contacts, raw attendance/member identities or real financial records.

## Earlier gallery

The JPEG gallery is captured from the actual React/Spring application at an isolated loopback verification deployment backed by disposable **in-memory H2**. Accounts, gym names and membership records are synthetic fixtures. Nothing was captured from the working MySQL customer data, and no real money or unsolicited email was involved.

- `home-desktop.jpg` / `home-mobile.jpg`: real public homepage at 1440/375 pixels; CSS atmosphere, synthetic gym catalogue, no third-party gym photography in the captured viewport.
- `member-card-desktop.jpg` / `member-card-mobile.jpg`: synthetic inactive membership card. The displayed/QR identifier is a public card identifier, **not** an authentication/session token. No transaction or receiving account is displayed.
- `gym-payment-settings-desktop.jpg` / `gym-payment-settings-mobile.jpg`: empty Harbor gym configuration form. No receiving details were entered for that gym. The sticky login header is excluded from these component captures. They deliberately contain no account number, personal contact, transaction reference or financial record.

Screenshots are captured directly as JPEG at quality 78–80 with Playwright/Chrome; there is no AI image generation, mockup substitution or image-editing dependency. The member-card images are component captures; homepage images are actual desktop/mobile viewports, not a full-device emulator claim. See browser evidence (private verification evidence; not distributed).

Fonts are the repository's self-hosted faces with adjacent SIL OFL licenses. Branding/CSS are the application's existing implementation. Method labels are neutral text, not third-party payment logos. The gallery demonstrates local engineering work and makes no commercial adoption claim.
