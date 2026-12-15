# Public editorial fonts

Self-hosted Latin WOFF2 faces from Google Fonts, downloaded November 29, 2026:

- Space Grotesk, normal 700 — brand/wordmark.
- Syne, normal 800 — prominent editorial headings.
- Playfair Display, italic 500 — short accent lines.

Phase 3G also self-hosts the previously remote faces: Inter variable 400–700,
Oswald variable 400–700 and JetBrains Mono 500 (Latin WOFF2). Their adjacent SIL
licenses are included; sources are `ofl/inter`, `ofl/oswald` and `ofl/jetbrainsmono`
in the same Google Fonts repository. The unused Caveat stylesheet request was
removed. No remote Google font stylesheet is required. Inter and Space Grotesk
are preloaded, all faces use `font-display: swap`, and existing system fallbacks
remain. Only faces used on a page are fetched.

Each adjacent `*-LICENSE.txt` contains its SIL Open Font License and copyright notice. Sources: [Google Fonts repository](https://github.com/google/fonts) (`ofl/spacegrotesk`, `ofl/syne`, `ofl/playfairdisplay`), served through the corresponding Google Fonts CSS2 family endpoints. No fonts were modified. Public CSS supplies system/Georgia fallbacks and `font-display: swap`. Existing Inter and administrative font configuration are retained.
