# Synthetic portfolio demonstration

Use a separate empty installation, never `dump`. See [Docker preparation](DEPLOYMENT.md) and the root README for native setup. Demo identities are **synthetic**, not real customers:

- `portfolio-admin`: platform-wide operator.
- `portfolio-staff`: assigned only to Forge North Demo, with explicit payment-owner permission there.
- `member@example.invalid`: two prelinked **inactive** memberships, one at each demo gym.
- `applicant@example.invalid`: unlinked applicant with an existing North desk member record (ID6313).

Passwords are independently generated in an ignored local secret file; no predictable password is documented or shipped. Retrieve them privately through the owner's local secret-management process, never send them in chat or put them in screenshots. The seed utility rejects nonempty databases and never auto-runs. Remove demonstration access before any real public hosting.

## Walkthrough (10–15 minutes)

1. Browse the public homepage/directory and inspect mobile navigation/keyboard focus. Gym imagery gracefully falls back where the synthetic catalogue has no image. No fake adoption statistics or reviews.
2. Sign in as the member. Observe both independent inactive digital cards, date/package fields, account shortcuts and session restoration. Card IDs are public identifiers, not authentication tokens. No paid check-in is granted.
3. In a separate browser context, sign in as Admin. Search the applicant in Gym access, issue a one-time email-verification code, and hand it **only to the synthetic fixture**. Confirm it as the applicant. This exercises manual operator-assisted verification, **not actual email delivery**. Real operators must deliver codes to the verified intended mailbox, not trust a claimed address or disclose codes to an unverified visitor.
4. As applicant, choose North and its server-priced package; submit an online request. As North staff review the request against existing member6313. Approve for linking, then complete the applicant's separate in-person consent code. Pending requests/links do not activate paid benefits.
5. As North staff, create an obligation for demo member6311/package6301. Record a verified synthetic manual partial payment and due date only in this demo installation. Inspect remaining balance, receipt/history and filtered exports. Explain that a submitted electronic reference is a claim, not bank confirmation; staff independently confirm actual received funds in real operations.
6. Admin can configure gym ownership/payment-owner delegation. North staff must not see Harbor members/finances or change unrelated receiving accounts. Unassigned historical records are never guessed into a gym.
7. View dashboard totals, monthly/yearly grouping, package/method breakdowns and CSV/XLSX exports. Figures come from the recorded synthetic transactions; zero/unknown metrics remain explicit. Observed repeat-funded activation share is not a fabricated cohort-retention rate.
8. Try the offline coach with synthetic preferences, then test independent member/staff logout. No external AI provider or payment gateway is used.

For screenshots, capture only synthetic pages. Hide passwords, verification codes, cookies, headers, receiving account fields and private logs. Current gallery captures are actual browser output; see [provenance](screenshots/README.md). Real-account and actual mailbox acceptance remain deferred in [Phase 7 acceptance](PHASE7_ACCEPTANCE.md).
