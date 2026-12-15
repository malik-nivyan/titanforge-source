# Software and asset licensing review

**Final closeout:** the owner explicitly approved MIT for original authorized TitanForge work; see [license scope](../LICENSE_SCOPE.md). Earlier inventory statements about pending original-code selection describe the pre-approval review. Third-party terms and future binary obligations remain unchanged.

This is an inventory/gate, not legal certification or permission to publish.

- **Project software:** MIT has been explicitly approved for original code by the owner. Do not extend that MIT grant to upstream components or invent copyright ownership. Retain their terms and the confirmed author attribution.
- **Fonts:** bundled Inter, Space Grotesk, Syne, Oswald, JetBrains Mono and Playfair Display faces have adjacent license files under `frontend/public/fonts`. Retain those files and copyright notices in source distributions. Verify every added font variant has matching terms.
- **Frontend libraries:** React/React DOM, Vite, Axios, React Router, Leaflet, React Leaflet, Recharts and QR-code rendering have their own licenses/notices. Retain the resolved dependency/license inventory during release review; a project's license does not replace dependency terms.
- **Backend libraries/images:** Spring, Apache POI, Jackson, logging libraries, JJWT, MySQL Connector/J, Java distribution and base images have independent terms. MySQL/server/Connector redistribution obligations need owner review; an image pull is not a blanket sublicense. Inspect resolved versions and image notices/digests before distribution.
- **Photography/video:** current pages reference remote Unsplash imagery; gym-specific URLs are supplied by catalogue owners. A URL, successful download or screenshot is not proof that every gym image/model/property is licensed for redistribution. Obtain provenance/permission or replace unverified imagery before publication. No new licensed video is claimed.
- **Maps:** preserve Leaflet/OpenStreetMap attribution and comply with selected tile-provider usage/rate policies. Offline availability is not promised for map tiles or remote photos.
- **Payment branding:** neutral professional labels/icons are used, not unlicensed bank/wallet logos. TitanForge does not imply endorsement by JazzCash, Easypaisa or a bank/card network.
- **Documentation captures:** actual synthetic views, with no real member/financial data. Phase 7B captures use a fresh isolated MySQL installation and separate runtime credentials. Public card identifiers are not session tokens. See the screenshot provenance document.

Before publication, review current license text and third-party service terms, select a project license, record image provenance, and include notices in the sanitized source/artifacts. No repository visibility or history was changed during this review.
