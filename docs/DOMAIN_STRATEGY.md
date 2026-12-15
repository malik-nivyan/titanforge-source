# Domain strategy — free address first, custom domain optional

Reviewed **2026-12-13**. No domain search availability claim, reservation, registration, purchase, account login, DNS change or certificate issuance at a public provider was performed.

## Preferred addresses

| Presentation | Address strategy | Cost/compatibility |
|---|---|---|
| Optional live full-stack demo | `titanforge.up.railway.app` **if assigned/available**, otherwise another generated address | Included provider address and automatic HTTPS; runtime still subject to Free resource limits |
| Permanent static portfolio | `https://<owner>.github.io/<showcase-repository>/` | Free provider-generated address for a reviewed public showcase repository on GitHub Free |
| Optional branding | `titanforge.dev` or `titanforgefit.dev` | Only after eligibility, availability, first-year offer and renewal review; neither is claimed available |

Railway's Free documentation currently allows provider-generated domains, but **not custom domains on container services**. A free static Railway Website permits one custom domain; that separate product does not run Spring/MySQL. Thus a student `.dev` registration cannot be assumed attachable to the live full-stack service without a paid-plan change—which is not authorized. Prefer the generated live-demo address and optionally use a custom domain for the static showcase instead. [Railway Free comparison](https://docs.railway.com/pricing/free-plan), [Railway public networking](https://docs.railway.com/networking/public-networking).

GitHub Pages supports its provider address or an owner-controlled custom domain. The Free plan's public-repository requirement applies to the **new showcase**, not permission to publish the original private application repository. [GitHub Pages overview](https://docs.github.com/en/pages/getting-started-with-github-pages/what-is-github-pages).

## GitHub Student Developer Pack + Name.com

GitHub's current Pack lists Name.com select-domain benefits including `.dev`. Name.com's offer is **one standard first-year registration per customer**, with `.dev` among eligible extensions. Its eligibility page requires actively verified full-time student/faculty status through GitHub Education. A registrar account/contact verification and selection of a qualifying name are required; eligibility is not established merely because this project is academic. Premium or excluded names may not qualify, and the offer is not a promise that either desired name is free or available. [GitHub Pack listing](https://education.github.com/pack), [Name.com offer and eligibility](https://www.name.com/partner/github-students).

The published redemption procedure starts from the Pack, authenticates the eligible GitHub account, and applies the promotion to a Name.com checkout. Do not create accounts, supply personal contact details or complete checkout autonomously. Do not claim two free domains from a one-per-person offer. [Official redemption instructions](https://www.name.com/tr-tr/support/articles/360036364834-signing-up-for-github-student-developer-pack), [duplicate-redemption restrictions](https://www.name.com/support/articles/57778971326995-how-to-fix-common-errors-when-using-the-github-student-developer-pack).

### First year versus renewals

- **First year:** potentially USD0 for one qualifying standard registration, only after the provider confirms eligibility and applies the offer.
- **Later years:** not included in the first-year promotion. Treat renewal as a **recurring paid expense**, not a permanent zero-cost strategy. Student status renewal does not establish free annual domain renewal.
- **Exact renewal price:** not verified in the official public rendering available during this review. Name.com's `.dev` and general pricing pages showed renewal headings but did not expose a dependable numeric quote; third-party comparison figures were deliberately not substituted for an official quote. Obtain the exact chosen-name/currency/tax/renewal/add-on total from Name.com's current pricing/checkout **before owner approval**. The generic table warns that premium domains and individual names can differ. [Name.com `.dev` pricing](https://www.name.com/domains/dev), [standard pricing and premium caveat](https://www.name.com/pricing).
- Check whether optional Domain Safe, privacy, email, SSL products or auto-renew would become chargeable; decline unnecessary add-ons and document any enabled renewal commitment. If the owner wants strictly zero recurring costs, keep the provider address primary and decline the domain offer rather than risk an unwanted renewal.

## HTTPS and hosting compatibility

`.dev` is on the HSTS preload list: browsers require a valid HTTPS certificate **before the site will load**. Registration does not itself provide a functioning application host or authorize bypassing certificate validation. The extension works with standard HTTPS-capable hosting; it does not mandate Name.com hosting. [Google Registry `.dev` facts and FAQ](https://www.registry.google/domains/dev/).

After separate approval and ownership verification, a `.dev` could point to the static GitHub Pages showcase using GitHub's documented DNS/custom-domain workflow and HTTPS enforcement. If a later approved Railway plan allows custom domains for the app, follow the provider's assigned verification records and automatic certificate process, then update exact application origins and retest cookie/CSRF/forwarded-header behavior. Do not widen CORS or downgrade production cookies to make a new domain work. Keep provider-generated URLs documented so the portfolio survives a decision not to renew the optional domain.

**Recommendation:** provider-generated addresses are the default, zero-recurring-cost choice. `.dev` is optional first-year branding with an owner-accepted renewal obligation—not a prerequisite for a professional portfolio or for continuing development.
