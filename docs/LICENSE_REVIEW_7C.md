# Phase 7C — dependency, asset and advisory verification

**Final closeout:** the owner explicitly approved MIT for original authorized TitanForge work; see [license scope](../LICENSE_SCOPE.md). Earlier inventory statements about pending original-code selection describe the pre-approval review. Third-party terms and future binary obligations remain unchanged.

Reviewed 2026-12-13 against the actual resolved local installation and primary upstream terms. **Inventory complete for the recorded dependency set; publication clearance is not complete.** No project license, permission, credential, dependency or repository visibility was changed by this review.

## Verified scope and findings

| Review | Actual result |
|---|---|
| npm lockfile | **187 non-root entries**, every entry has license metadata |
| Actually installed npm packages | **138**, every installed package has a declared license |
| Maven classpath, including tests | **114 coordinates**, license declarations resolved for all using local POM/parent inheritance |
| Actual extracted backend runtime | **77 JARs**: 76 of those coordinates plus Spring Boot's extraction tool |
| Packaged JAR license/notice filenames | **60/77** contain recognizable LICENSE/NOTICE/COPYING filenames; 17 need notice/source-material collection from upstream before artifact redistribution |
| Bundled fonts | **6 WOFF2 faces**, each has an adjacent copyright notice and SIL OFL1.1 text |
| Original-code license | **MIT approved at final closeout**; upstream licenses unchanged |

Metadata verification does not mean every obligation is automatically fulfilled by a Vite build or fat JAR. The inventory includes build/test/optional packages not necessarily distributed at runtime. It does not certify Docker images, a modified third-party fork, image/model releases or legal compatibility of an owner's future licensing choice.

## Important license decisions

1. **React Leaflet is not MIT.** The installed `react-leaflet@4.2.1` and `@react-leaflet/core@2.1.0` declare **Hippocratic-2.1**, with attribution and human-rights/ethical-use conditions. Their actual installed license files were read. Do not describe the whole frontend as permissive MIT software or replace these terms with the project's future license. Owner must review/accept the exact terms for the intended distribution, or authorize replacing the wrapper while retaining the existing BSD-licensed Leaflet map functionality. No replacement was performed by this review. [Exact v4.2.1 upstream license](https://raw.githubusercontent.com/PaulLeCam/react-leaflet/v4.2.1/LICENSE.md).
2. **Connector/J is GPLv2 with the Universal FOSS Exception**, not an ordinary Apache/MIT dependency. Installed version9.7.0 POM and packaged notices identify those terms. The exception is conditional on eligible FOSS combinations; do not infer it covers every closed-source/commercial distribution. Preserve the connector's terms and review them together with the owner's chosen project license. The old pre-2018 MySQL FOSS exception is deprecated, not the applicable modern exception. [Universal FOSS Exception](https://oss.oracle.com/licenses/universal-foss-exception/), [Oracle's replacement notice](https://www.mysql.com/about/legal/licensing/foss-exception/).
3. **Hibernate ORM6.6.53.Final remains LGPL2.1-or-later.** Do not apply the newer ORM7 Apache license retroactively to this installed version. Retain applicable notices and review source/relinking/replacement obligations for distributed binaries. The project is not being upgraded just to alter license terms. [Hibernate licensing](https://hibernate.org/community/license/).
4. **caniuse-lite@1.0.30001806 is CC-BY-4.0** data used in build tooling, not MIT source. Retain its attribution if distributing the database/tooling. Logback has EPL2.0/LGPL2.1 choices; Jakarta and other libraries also have their own dual-license conditions. [caniuse-lite license](https://github.com/browserslist/caniuse-lite/blob/main/LICENSE).
5. **Owner's original code:** the owner has now explicitly approved MIT for original authorized TitanForge work. This does not relicense upstream components. Keep the standard project license and retained notices together.

## Assets and services

**Implementation note:** Phase 7C corrected the existing map component to the policy's exact tile URL and linked OSM attribution. No map library was replaced or relicensed; the nonstandard React Leaflet terms remain separately applicable.

- **Fonts:** Inter, JetBrains Mono, Oswald, Playfair Display Italic, Space Grotesk and Syne each have matching adjacent OFL/copyright text. Existing provenance notes say Google Fonts; no font was changed. The review confirms files/notices, not byte-for-byte upstream binary reproducibility. Keep the license/copyright files with distributed fonts, respect reserved-name conditions if modifying them, and do not sell a font alone. [OFL terms](https://openfontlicense.org/).
- **Unsplash:** the authentication layout contains one hardcoded remote photo URL. The general Unsplash license allows many free uses but does not establish that every arbitrary catalogue image is actually from Unsplash or that releases/trademarks are cleared. Gym-image URLs come from data owners and cannot be globally approved from source. Record author/source/license provenance or replace unverified images before publication; do not copy real working image/data records into a public fixture. [Unsplash license](https://unsplash.com/license).
- **Map tiles:** current mapping code retains an OSM attribution string, but the reviewed source used `{s}.tile.openstreetmap.org`; current policy calls for the exact `https://tile.openstreetmap.org/{z}/{x}/{y}.png` endpoint and visible linked attribution. The parent implementation can apply that small compliance correction. Respect browser caching/Referer and no bulk/offline tile download. Free tile availability has no SLA. [OSM tile policy](https://operations.osmfoundation.org/policies/tiles/).
- **Branding/screenshots:** existing TitanForge branding and synthetic captures are project output, not proof of trademark or contributor rights. No third-party wallet/bank logo is introduced. Screenshots contain synthetic demonstration records, not live business data; retain their provenance. No photograph/model/property clearance is inferred merely from its presence in a screenshot.
- **Base images:** the requested Java, Node, Nginx and MySQL images have their own software layers/notices. Docker is unavailable locally; actual image SBOM/license/security scanning remains unexecuted. Do not mark image redistribution cleared from Java/npm metadata alone.

## Remaining Spring advisories — rechecked, not erased

Installed Framework6.2.19 remains in three upstream affected ranges. These are Framework Web/WebMVC advisories, not evidence of a newly demonstrated Spring Security session/RBAC bypass:

| Advisory | Trigger reviewed | Current application assessment |
|---|---|---|
| [CVE-2026-59281](https://spring.io/security/cve-2026-59281/) | EscapedErrors HTML rendering | JSON REST responses + React text rendering; no matching feature use found |
| [CVE-2026-47890](https://spring.io/security/cve-2026-47890/) | SSE carrying view fragments | No SSE/view-fragment feature found |
| [CVE-2026-47884](https://spring.io/security/cve-2026-47884/) | XsltView with implicit wildcard view resolution | No XSLT/view-resolver feature found |

Source search for EscapedErrors, XsltView, SseEmitter, text/event-stream and fragment-rendering APIs returned no matches under backend main source. That limits present reachability; it does **not** repair the vulnerable version or promise future endpoints are safe. Official notices list Framework7.0.9 as public fixes and 6.2.20 as enterprise-only. With zero recurring costs and minimal maintenance, do not buy enterprise support or rush an untested Boot4 rewrite. Keep these conditions excluded, retain the documented residual risk and schedule a separately tested supported free maintenance path before commercial use. No framework change was made here.

## One consolidated owner decision for the parent report

Bundle these with the historical database-account rotation decision, rather than asking separately:

- Confirm rights to original contributions and select the project license; review/accept React Leaflet's exact terms **or** authorize a small wrapper replacement. Confirm the intended distribution model for Connector/J and LGPL obligations.
- Confirm/provide provenance for images intended for release, or approve removal/replacement of unverifiable imagery. A general statement that all remote gym photos are licensed is insufficient without provenance.
- Credential retirement remains a separate owner-coordinated action; no credential values or hashes belong in licensing evidence.

Until the necessary decision and artifact notices are completed, this is a reviewed **public candidate**, not publication approval. Git history, visibility, registrations and paid services remain unchanged.

## Resolved inventory

The following tables record observed metadata, not a project-wide relicensing grant. “Installed” is the current Windows dependency tree; other optional platform packages remain in the lockfile. Maven license inheritance is resolved from the recorded local parent POMs. Spring Boot's packaged extraction tool is identified separately below.


<details>
<summary>npm lockfile inventory ? 187 entries</summary>

| Package | Version | Declared license | Installed here |
|---|---|---|---|
| @babel/code-frame | 7.29.7 | MIT | Yes |
| @babel/compat-data | 7.29.7 | MIT | Yes |
| @babel/core | 7.29.7 | MIT | Yes |
| @babel/generator | 7.29.7 | MIT | Yes |
| @babel/helper-compilation-targets | 7.29.7 | MIT | Yes |
| @babel/helper-globals | 7.29.7 | MIT | Yes |
| @babel/helper-module-imports | 7.29.7 | MIT | Yes |
| @babel/helper-module-transforms | 7.29.7 | MIT | Yes |
| @babel/helper-plugin-utils | 7.29.7 | MIT | Yes |
| @babel/helper-string-parser | 7.29.7 | MIT | Yes |
| @babel/helper-validator-identifier | 7.29.7 | MIT | Yes |
| @babel/helper-validator-option | 7.29.7 | MIT | Yes |
| @babel/helpers | 7.29.7 | MIT | Yes |
| @babel/parser | 7.29.7 | MIT | Yes |
| @babel/plugin-transform-react-jsx-self | 7.29.7 | MIT | Yes |
| @babel/plugin-transform-react-jsx-source | 7.29.7 | MIT | Yes |
| @babel/runtime | 7.29.7 | MIT | Yes |
| @babel/template | 7.29.7 | MIT | Yes |
| @babel/traverse | 7.29.7 | MIT | Yes |
| @babel/types | 7.29.7 | MIT | Yes |
| @esbuild/aix-ppc64 | 0.28.2 | MIT | No ? optional platform |
| @esbuild/android-arm | 0.28.2 | MIT | No ? optional platform |
| @esbuild/android-arm64 | 0.28.2 | MIT | No ? optional platform |
| @esbuild/android-x64 | 0.28.2 | MIT | No ? optional platform |
| @esbuild/darwin-arm64 | 0.28.2 | MIT | No ? optional platform |
| @esbuild/darwin-x64 | 0.28.2 | MIT | No ? optional platform |
| @esbuild/freebsd-arm64 | 0.28.2 | MIT | No ? optional platform |
| @esbuild/freebsd-x64 | 0.28.2 | MIT | No ? optional platform |
| @esbuild/linux-arm | 0.28.2 | MIT | No ? optional platform |
| @esbuild/linux-arm64 | 0.28.2 | MIT | No ? optional platform |
| @esbuild/linux-ia32 | 0.28.2 | MIT | No ? optional platform |
| @esbuild/linux-loong64 | 0.28.2 | MIT | No ? optional platform |
| @esbuild/linux-mips64el | 0.28.2 | MIT | No ? optional platform |
| @esbuild/linux-ppc64 | 0.28.2 | MIT | No ? optional platform |
| @esbuild/linux-riscv64 | 0.28.2 | MIT | No ? optional platform |
| @esbuild/linux-s390x | 0.28.2 | MIT | No ? optional platform |
| @esbuild/linux-x64 | 0.28.2 | MIT | No ? optional platform |
| @esbuild/netbsd-arm64 | 0.28.2 | MIT | No ? optional platform |
| @esbuild/netbsd-x64 | 0.28.2 | MIT | No ? optional platform |
| @esbuild/openbsd-arm64 | 0.28.2 | MIT | No ? optional platform |
| @esbuild/openbsd-x64 | 0.28.2 | MIT | No ? optional platform |
| @esbuild/openharmony-arm64 | 0.28.2 | MIT | No ? optional platform |
| @esbuild/sunos-x64 | 0.28.2 | MIT | No ? optional platform |
| @esbuild/win32-arm64 | 0.28.2 | MIT | No ? optional platform |
| @esbuild/win32-ia32 | 0.28.2 | MIT | No ? optional platform |
| @esbuild/win32-x64 | 0.28.2 | MIT | Yes |
| @jridgewell/gen-mapping | 0.3.13 | MIT | Yes |
| @jridgewell/remapping | 2.3.5 | MIT | Yes |
| @jridgewell/resolve-uri | 3.1.2 | MIT | Yes |
| @jridgewell/sourcemap-codec | 1.5.5 | MIT | Yes |
| @jridgewell/trace-mapping | 0.3.31 | MIT | Yes |
| @react-leaflet/core | 2.1.0 | Hippocratic-2.1 | Yes |
| @rolldown/pluginutils | 1.0.0-beta.27 | MIT | Yes |
| @rollup/rollup-android-arm-eabi | 4.62.3 | MIT | No ? optional platform |
| @rollup/rollup-android-arm64 | 4.62.3 | MIT | No ? optional platform |
| @rollup/rollup-darwin-arm64 | 4.62.3 | MIT | No ? optional platform |
| @rollup/rollup-darwin-x64 | 4.62.3 | MIT | No ? optional platform |
| @rollup/rollup-freebsd-arm64 | 4.62.3 | MIT | No ? optional platform |
| @rollup/rollup-freebsd-x64 | 4.62.3 | MIT | No ? optional platform |
| @rollup/rollup-linux-arm-gnueabihf | 4.62.3 | MIT | No ? optional platform |
| @rollup/rollup-linux-arm-musleabihf | 4.62.3 | MIT | No ? optional platform |
| @rollup/rollup-linux-arm64-gnu | 4.62.3 | MIT | No ? optional platform |
| @rollup/rollup-linux-arm64-musl | 4.62.3 | MIT | No ? optional platform |
| @rollup/rollup-linux-loong64-gnu | 4.62.3 | MIT | No ? optional platform |
| @rollup/rollup-linux-loong64-musl | 4.62.3 | MIT | No ? optional platform |
| @rollup/rollup-linux-ppc64-gnu | 4.62.3 | MIT | No ? optional platform |
| @rollup/rollup-linux-ppc64-musl | 4.62.3 | MIT | No ? optional platform |
| @rollup/rollup-linux-riscv64-gnu | 4.62.3 | MIT | No ? optional platform |
| @rollup/rollup-linux-riscv64-musl | 4.62.3 | MIT | No ? optional platform |
| @rollup/rollup-linux-s390x-gnu | 4.62.3 | MIT | No ? optional platform |
| @rollup/rollup-linux-x64-gnu | 4.62.3 | MIT | No ? optional platform |
| @rollup/rollup-linux-x64-musl | 4.62.3 | MIT | No ? optional platform |
| @rollup/rollup-openbsd-x64 | 4.62.3 | MIT | No ? optional platform |
| @rollup/rollup-openharmony-arm64 | 4.62.3 | MIT | No ? optional platform |
| @rollup/rollup-win32-arm64-msvc | 4.62.3 | MIT | No ? optional platform |
| @rollup/rollup-win32-ia32-msvc | 4.62.3 | MIT | No ? optional platform |
| @rollup/rollup-win32-x64-gnu | 4.62.3 | MIT | Yes |
| @rollup/rollup-win32-x64-msvc | 4.62.3 | MIT | Yes |
| @types/babel__core | 7.20.5 | MIT | Yes |
| @types/babel__generator | 7.27.0 | MIT | Yes |
| @types/babel__template | 7.4.4 | MIT | Yes |
| @types/babel__traverse | 7.28.0 | MIT | Yes |
| @types/d3-array | 3.2.2 | MIT | Yes |
| @types/d3-color | 3.1.3 | MIT | Yes |
| @types/d3-ease | 3.0.2 | MIT | Yes |
| @types/d3-interpolate | 3.0.4 | MIT | Yes |
| @types/d3-path | 3.1.1 | MIT | Yes |
| @types/d3-scale | 4.0.9 | MIT | Yes |
| @types/d3-shape | 3.1.8 | MIT | Yes |
| @types/d3-time | 3.0.4 | MIT | Yes |
| @types/d3-timer | 3.0.2 | MIT | Yes |
| @types/estree | 1.0.9 | MIT | Yes |
| @vitejs/plugin-react | 4.7.0 | MIT | Yes |
| agent-base | 6.0.2 | MIT | Yes |
| asynckit | 0.4.0 | MIT | Yes |
| axios | 1.20.0 | MIT | Yes |
| baseline-browser-mapping | 2.11.5 | Apache-2.0 | Yes |
| browserslist | 4.28.7 | MIT | Yes |
| call-bind-apply-helpers | 1.0.2 | MIT | Yes |
| caniuse-lite | 1.0.30001806 | CC-BY-4.0 | Yes |
| clsx | 2.1.1 | MIT | Yes |
| combined-stream | 1.0.8 | MIT | Yes |
| convert-source-map | 2.0.0 | MIT | Yes |
| cookie | 1.1.1 | MIT | Yes |
| csstype | 3.2.3 | MIT | Yes |
| d3-array | 3.2.4 | ISC | Yes |
| d3-color | 3.1.0 | ISC | Yes |
| d3-ease | 3.0.1 | BSD-3-Clause | Yes |
| d3-format | 3.1.2 | ISC | Yes |
| d3-interpolate | 3.0.1 | ISC | Yes |
| d3-path | 3.1.0 | ISC | Yes |
| d3-scale | 4.0.2 | ISC | Yes |
| d3-shape | 3.2.0 | ISC | Yes |
| d3-time | 3.1.0 | ISC | Yes |
| d3-time-format | 4.1.0 | ISC | Yes |
| d3-timer | 3.0.1 | ISC | Yes |
| debug | 4.4.3 | MIT | Yes |
| decimal.js-light | 2.5.1 | MIT | Yes |
| delayed-stream | 1.0.0 | MIT | Yes |
| dom-helpers | 5.2.1 | MIT | Yes |
| dunder-proto | 1.0.1 | MIT | Yes |
| electron-to-chromium | 1.5.397 | ISC | Yes |
| es-define-property | 1.0.1 | MIT | Yes |
| es-errors | 1.3.0 | MIT | Yes |
| es-object-atoms | 1.1.2 | MIT | Yes |
| es-set-tostringtag | 2.1.0 | MIT | Yes |
| esbuild | 0.28.2 | MIT | Yes |
| escalade | 3.2.0 | MIT | Yes |
| eventemitter3 | 4.0.7 | MIT | Yes |
| fast-equals | 5.4.1 | MIT | Yes |
| fdir | 6.5.0 | MIT | Yes |
| follow-redirects | 1.16.3 | MIT | Yes |
| form-data | 4.0.6 | MIT | Yes |
| fsevents | 2.3.3 | MIT | No ? optional platform |
| function-bind | 1.1.2 | MIT | Yes |
| gensync | 1.0.0-beta.2 | MIT | Yes |
| get-intrinsic | 1.3.0 | MIT | Yes |
| get-proto | 1.0.1 | MIT | Yes |
| gopd | 1.2.0 | MIT | Yes |
| has-symbols | 1.1.0 | MIT | Yes |
| has-tostringtag | 1.0.2 | MIT | Yes |
| hasown | 2.0.4 | MIT | Yes |
| https-proxy-agent | 5.0.1 | MIT | Yes |
| internmap | 2.0.3 | ISC | Yes |
| js-tokens | 4.0.0 | MIT | Yes |
| jsesc | 3.1.0 | MIT | Yes |
| json5 | 2.2.3 | MIT | Yes |
| leaflet | 1.9.4 | BSD-2-Clause | Yes |
| lodash | 4.18.1 | MIT | Yes |
| loose-envify | 1.4.0 | MIT | Yes |
| lru-cache | 5.1.1 | ISC | Yes |
| math-intrinsics | 1.1.0 | MIT | Yes |
| mime-db | 1.52.0 | MIT | Yes |
| mime-types | 2.1.35 | MIT | Yes |
| ms | 2.1.3 | MIT | Yes |
| nanoid | 3.3.20 | MIT | Yes |
| node-releases | 2.0.51 | MIT | Yes |
| object-assign | 4.1.1 | MIT | Yes |
| picocolors | 1.1.1 | ISC | Yes |
| picomatch | 4.0.7 | MIT | Yes |
| postcss | 8.5.24 | MIT | Yes |
| prop-types | 15.8.1 | MIT | Yes |
| prop-types/node_modules/react-is | 16.13.1 | MIT | Yes |
| proxy-from-env | 2.1.0 | MIT | Yes |
| qrcode.react | 4.2.0 | ISC | Yes |
| react | 18.3.1 | MIT | Yes |
| react-dom | 18.3.1 | MIT | Yes |
| react-is | 18.3.1 | MIT | Yes |
| react-leaflet | 4.2.1 | Hippocratic-2.1 | Yes |
| react-refresh | 0.17.0 | MIT | Yes |
| react-router | 7.18.7 | MIT | Yes |
| react-router-dom | 7.18.7 | MIT | Yes |
| react-smooth | 4.0.4 | MIT | Yes |
| react-transition-group | 4.4.5 | BSD-3-Clause | Yes |
| recharts | 2.15.4 | MIT | Yes |
| recharts-scale | 0.4.5 | MIT | Yes |
| rollup | 4.62.3 | MIT | Yes |
| scheduler | 0.23.2 | MIT | Yes |
| semver | 6.3.1 | ISC | Yes |
| set-cookie-parser | 2.7.3 | MIT | Yes |
| source-map-js | 1.3.0 | BSD-3-Clause | Yes |
| tiny-invariant | 1.3.3 | MIT | Yes |
| tinyglobby | 0.2.17 | MIT | Yes |
| update-browserslist-db | 1.2.3 | MIT | Yes |
| victory-vendor | 36.9.2 | MIT AND ISC | Yes |
| vite | 7.3.8 | MIT | Yes |
| yallist | 3.1.1 | ISC | Yes |

</details>

<details>
<summary>Maven resolved classpath inventory ? 114 coordinates</summary>

| Coordinate | Declared/inherited license | In packaged runtime |
|---|---|---|
| ch.qos.logback:logback-classic:1.5.34 | EPL-2.0 OR LGPL-2.1-only | Yes |
| ch.qos.logback:logback-core:1.5.34 | EPL-2.0 OR LGPL-2.1-only | Yes |
| com.fasterxml:classmate:1.7.3 | Apache License, Version 2.0 | Yes |
| com.fasterxml.jackson.core:jackson-annotations:2.21 | The Apache Software License, Version 2.0 | Yes |
| com.fasterxml.jackson.core:jackson-core:2.21.9 | The Apache Software License, Version 2.0 | Yes |
| com.fasterxml.jackson.core:jackson-databind:2.21.9 | The Apache Software License, Version 2.0 | Yes |
| com.fasterxml.jackson.datatype:jackson-datatype-jdk8:2.21.9 | The Apache Software License, Version 2.0 | Yes |
| com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.21.9 | The Apache Software License, Version 2.0 | Yes |
| com.fasterxml.jackson.module:jackson-module-parameter-names:2.21.9 | The Apache Software License, Version 2.0 | Yes |
| com.github.virtuald:curvesapi:1.08 | BSD License | Yes |
| com.h2database:h2:2.3.232 | MPL 2.0 OR EPL 1.0 | No ? test/compile only |
| com.jayway.jsonpath:json-path:2.9.0 | The Apache Software License, Version 2.0 | No ? test/compile only |
| com.mysql:mysql-connector-j:9.7.0 | The GNU General Public License, v2 with Universal FOSS Exception, v1.0 | Yes |
| com.sun.istack:istack-commons-runtime:4.1.2 | Eclipse Distribution License - v 1.0 | Yes |
| com.vaadin.external.google:android-json:0.0.20131108.vaadin1 | Apache License 2.0 | No ? test/compile only |
| com.zaxxer:HikariCP:6.3.3 | The Apache Software License, Version 2.0 | Yes |
| com.zaxxer:SparseBitSet:1.3 | The Apache Software License, Version 2.0 | Yes |
| commons-codec:commons-codec:1.18.0 | Apache-2.0 | Yes |
| commons-io:commons-io:2.21.0 | Apache-2.0 | Yes |
| io.jsonwebtoken:jjwt-api:0.12.6 | Apache License, Version 2.0 | Yes |
| io.jsonwebtoken:jjwt-impl:0.12.6 | Apache License, Version 2.0 | Yes |
| io.jsonwebtoken:jjwt-jackson:0.12.6 | Apache License, Version 2.0 | Yes |
| io.micrometer:micrometer-commons:1.15.12 | The Apache Software License, Version 2.0 | Yes |
| io.micrometer:micrometer-observation:1.15.12 | The Apache Software License, Version 2.0 | Yes |
| io.smallrye:jandex:3.2.0 | Apache License, Version 2.0 | Yes |
| jakarta.activation:jakarta.activation-api:2.1.4 | EDL 1.0 | Yes |
| jakarta.annotation:jakarta.annotation-api:2.1.1 | EPL 2.0 OR GPL2 w/ CPE | Yes |
| jakarta.inject:jakarta.inject-api:2.0.1 | The Apache Software License, Version 2.0 | Yes |
| jakarta.persistence:jakarta.persistence-api:3.1.0 | Eclipse Public License v. 2.0 OR Eclipse Distribution License v. 1.0 | Yes |
| jakarta.transaction:jakarta.transaction-api:2.0.1 | EPL 2.0 OR GPL2 w/ CPE | Yes |
| jakarta.validation:jakarta.validation-api:3.0.2 | Apache License 2.0 | Yes |
| jakarta.xml.bind:jakarta.xml.bind-api:4.0.5 | Eclipse Distribution License - v 1.0 | Yes |
| net.bytebuddy:byte-buddy-agent:1.17.8 | Apache License, Version 2.0 | No ? test/compile only |
| net.bytebuddy:byte-buddy:1.17.8 | Apache License, Version 2.0 | Yes |
| net.minidev:accessors-smart:2.5.2 | The Apache Software License, Version 2.0 | No ? test/compile only |
| net.minidev:json-smart:2.5.2 | The Apache Software License, Version 2.0 | No ? test/compile only |
| org.antlr:antlr4-runtime:4.13.2 | BSD-3-Clause | Yes |
| org.apache.commons:commons-collections4:4.5.0 | Apache-2.0 | Yes |
| org.apache.commons:commons-compress:1.28.0 | Apache-2.0 | Yes |
| org.apache.commons:commons-lang3:3.18.0 | Apache-2.0 | Yes |
| org.apache.commons:commons-math3:3.6.1 | Apache License, Version 2.0 | Yes |
| org.apache.logging.log4j:log4j-api:2.25.5 | Apache-2.0 | Yes |
| org.apache.logging.log4j:log4j-to-slf4j:2.25.5 | Apache-2.0 | Yes |
| org.apache.poi:poi-ooxml-lite:5.5.1 | Apache License, Version 2.0 | Yes |
| org.apache.poi:poi-ooxml:5.5.1 | Apache License, Version 2.0 | Yes |
| org.apache.poi:poi:5.5.1 | Apache License, Version 2.0 | Yes |
| org.apache.tomcat.embed:tomcat-embed-core:10.1.63 | Apache License, Version 2.0 | Yes |
| org.apache.tomcat.embed:tomcat-embed-el:10.1.63 | Apache License, Version 2.0 | Yes |
| org.apache.tomcat.embed:tomcat-embed-websocket:10.1.63 | Apache License, Version 2.0 | Yes |
| org.apache.xmlbeans:xmlbeans:5.3.0 | The Apache Software License, Version 2.0 | Yes |
| org.apiguardian:apiguardian-api:1.1.2 | The Apache License, Version 2.0 | No ? test/compile only |
| org.aspectj:aspectjweaver:1.9.25.1 | Eclipse Public License - v 2.0 | Yes |
| org.assertj:assertj-core:3.27.7 | Apache-2.0 | No ? test/compile only |
| org.awaitility:awaitility:4.2.2 | Apache 2.0 | No ? test/compile only |
| org.eclipse.angus:angus-activation:2.0.3 | EDL 1.0 | Yes |
| org.glassfish.jaxb:jaxb-core:4.0.9 | Eclipse Distribution License - v 1.0 | Yes |
| org.glassfish.jaxb:jaxb-runtime:4.0.9 | Eclipse Distribution License - v 1.0 | Yes |
| org.glassfish.jaxb:txw2:4.0.9 | Eclipse Distribution License - v 1.0 | Yes |
| org.hamcrest:hamcrest:3.0 | BSD-3-Clause | No ? test/compile only |
| org.hibernate.common:hibernate-commons-annotations:7.0.3.Final | Apache License Version 2.0 | Yes |
| org.hibernate.orm:hibernate-core:6.6.53.Final | GNU Library General Public License v2.1 or later | Yes |
| org.hibernate.validator:hibernate-validator:8.0.3.Final | Apache License 2.0 | Yes |
| org.jboss.logging:jboss-logging:3.6.3.Final | Apache License 2.0 | Yes |
| org.junit.jupiter:junit-jupiter-api:5.12.2 | Eclipse Public License v2.0 | No ? test/compile only |
| org.junit.jupiter:junit-jupiter-engine:5.12.2 | Eclipse Public License v2.0 | No ? test/compile only |
| org.junit.jupiter:junit-jupiter-params:5.12.2 | Eclipse Public License v2.0 | No ? test/compile only |
| org.junit.jupiter:junit-jupiter:5.12.2 | Eclipse Public License v2.0 | No ? test/compile only |
| org.junit.platform:junit-platform-commons:1.12.2 | Eclipse Public License v2.0 | No ? test/compile only |
| org.junit.platform:junit-platform-engine:1.12.2 | Eclipse Public License v2.0 | No ? test/compile only |
| org.mockito:mockito-core:5.17.0 | MIT | No ? test/compile only |
| org.mockito:mockito-junit-jupiter:5.17.0 | MIT | No ? test/compile only |
| org.objenesis:objenesis:3.3 | Apache License, Version 2.0 | No ? test/compile only |
| org.opentest4j:opentest4j:1.3.0 | The Apache License, Version 2.0 | No ? test/compile only |
| org.ow2.asm:asm:9.7.1 | BSD-3-Clause | No ? test/compile only |
| org.projectlombok:lombok:1.18.46 | The MIT License | No ? test/compile only |
| org.skyscreamer:jsonassert:1.5.3 | The Apache Software License, Version 2.0 | No ? test/compile only |
| org.slf4j:jul-to-slf4j:2.0.18 | MIT | Yes |
| org.slf4j:slf4j-api:2.0.18 | MIT | Yes |
| org.springframework:spring-aop:6.2.19 | Apache License, Version 2.0 | Yes |
| org.springframework:spring-aspects:6.2.19 | Apache License, Version 2.0 | Yes |
| org.springframework:spring-beans:6.2.19 | Apache License, Version 2.0 | Yes |
| org.springframework:spring-context:6.2.19 | Apache License, Version 2.0 | Yes |
| org.springframework:spring-core:6.2.19 | Apache License, Version 2.0 | Yes |
| org.springframework:spring-expression:6.2.19 | Apache License, Version 2.0 | Yes |
| org.springframework:spring-jcl:6.2.19 | Apache License, Version 2.0 | Yes |
| org.springframework:spring-jdbc:6.2.19 | Apache License, Version 2.0 | Yes |
| org.springframework:spring-orm:6.2.19 | Apache License, Version 2.0 | Yes |
| org.springframework:spring-test:6.2.19 | Apache License, Version 2.0 | No ? test/compile only |
| org.springframework:spring-tx:6.2.19 | Apache License, Version 2.0 | Yes |
| org.springframework:spring-web:6.2.19 | Apache License, Version 2.0 | Yes |
| org.springframework:spring-webmvc:6.2.19 | Apache License, Version 2.0 | Yes |
| org.springframework.boot:spring-boot-autoconfigure:3.5.16 | Apache License, Version 2.0 | Yes |
| org.springframework.boot:spring-boot-starter-data-jpa:3.5.16 | Apache License, Version 2.0 | No ? test/compile only |
| org.springframework.boot:spring-boot-starter-jdbc:3.5.16 | Apache License, Version 2.0 | No ? test/compile only |
| org.springframework.boot:spring-boot-starter-json:3.5.16 | Apache License, Version 2.0 | No ? test/compile only |
| org.springframework.boot:spring-boot-starter-logging:3.5.16 | Apache License, Version 2.0 | No ? test/compile only |
| org.springframework.boot:spring-boot-starter-security:3.5.16 | Apache License, Version 2.0 | No ? test/compile only |
| org.springframework.boot:spring-boot-starter-test:3.5.16 | Apache License, Version 2.0 | No ? test/compile only |
| org.springframework.boot:spring-boot-starter-tomcat:3.5.16 | Apache License, Version 2.0 | No ? test/compile only |
| org.springframework.boot:spring-boot-starter-validation:3.5.16 | Apache License, Version 2.0 | No ? test/compile only |
| org.springframework.boot:spring-boot-starter-web:3.5.16 | Apache License, Version 2.0 | No ? test/compile only |
| org.springframework.boot:spring-boot-starter:3.5.16 | Apache License, Version 2.0 | No ? test/compile only |
| org.springframework.boot:spring-boot-test-autoconfigure:3.5.16 | Apache License, Version 2.0 | No ? test/compile only |
| org.springframework.boot:spring-boot-test:3.5.16 | Apache License, Version 2.0 | No ? test/compile only |
| org.springframework.boot:spring-boot:3.5.16 | Apache License, Version 2.0 | Yes |
| org.springframework.data:spring-data-commons:3.5.13 | Apache License, Version 2.0 | Yes |
| org.springframework.data:spring-data-jpa:3.5.13 | Apache License, Version 2.0 | Yes |
| org.springframework.security:spring-security-config:6.5.11 | Apache License, Version 2.0 | Yes |
| org.springframework.security:spring-security-core:6.5.11 | Apache License, Version 2.0 | Yes |
| org.springframework.security:spring-security-crypto:6.5.11 | Apache License, Version 2.0 | Yes |
| org.springframework.security:spring-security-test:6.5.11 | Apache License, Version 2.0 | No ? test/compile only |
| org.springframework.security:spring-security-web:6.5.11 | Apache License, Version 2.0 | Yes |
| org.xmlunit:xmlunit-core:2.10.4 | The Apache Software License, Version 2.0 | No ? test/compile only |
| org.yaml:snakeyaml:2.4 | Apache License, Version 2.0 | Yes |

</details>

Spring Boot adds `org.springframework.boot:spring-boot-jarmode-tools:3.5.16` to the packaged archive outside this dependency classpath. Its [exact Maven Central POM](https://repo.maven.apache.org/maven2/org/springframework/boot/spring-boot-jarmode-tools/3.5.16/spring-boot-jarmode-tools-3.5.16.pom) declares Apache License, Version 2.0.
