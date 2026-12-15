# Publish the two isolated candidates with GitHub Desktop

**MIT is explicitly approved for original authorized code. Both candidates are cleared for owner-controlled manual publication within their documented source/static scope. Neither is published.** Third-party terms remain unchanged. These instructions do not authorize an automatic push, original-history publication or deployment.

## Exact folders

Publication parent (outside the private Git repository):

```text
F:\IdeaProjects\WEB\TitanForge-Publication-20261214
```

| Order | Repository name | Prepared folder |
|---|---|---|
| 1 | `titanforge-source` | `F:\IdeaProjects\WEB\TitanForge-Publication-20261214\titanforge-source` |
| 2 | `titanforge-showcase` | `F:\IdeaProjects\WEB\TitanForge-Publication-20261214\titanforge-showcase` |

Publish the source first so the showcase's source links resolve. These planned names/coordinates are not a claim that either repository already exists publicly.

**Never select** the original `F:\IdeaProjects\WEB\titan-forge-web\titan-forge-web` checkout or a private `.env.*` audit directory. Do not copy `.git`, change the original repository's visibility, clone its old history into these folders, or push the original private repository.

## 1. Create and publish the source repository

1. In **GitHub Desktop → File → New repository…**, enter:
   - **Name:** `titanforge-source`
   - **Local path:** `F:\IdeaProjects\WEB\TitanForge-Publication-20261214` — the parent, not the already-named child.
   - Leave automatic README initialization off. Choose **None** for added ignore/license templates: the reviewed README, `.gitignore`, MIT `LICENSE`, `LICENSE_SCOPE.md` and upstream notices are already present.
2. Confirm Desktop's final folder is exactly the prepared `titanforge-source` folder. Choose **Create repository**. If Desktop instead requires adding the folder, use **File → Add local repository…**, select that exact source folder, and follow its **create a repository here** link. Do not create a duplicate nested directory.
3. Review **Changes** and **History**. Expected source files include Java/React source, manifests, reviewed **schema-only/migration SQL**, synthetic captures, examples with placeholders and notices. No real database, credentials, backups, logs, private history, `node_modules`, `target`, `dist`, JARs or Docker images belong here. Desktop may create an initial commit during creation; otherwise commit the reviewed files with `Initial sanitized TitanForge source release`.
4. Confirm history contains only the new candidate's initial history, not the private project's old commits. Stop if old history appears.
5. Choose **Publish repository**, confirm **Name: titanforge-source** and the intended account. Uncheck **Keep this code private** only for this reviewed new repository when ready to make it public. Then choose **Publish repository**. No such action was performed by the closeout task.
6. Confirm the actual source address. The showcase is configured for `https://github.com/malik-nivyan/titanforge-source`. If GitHub requires a different owner/name, update the source links in both the showcase publication `index.html` and the original `showcase/index.html` before publishing the showcase.

The four source scanner matches are reviewed isolated test fixtures, not deployment secrets. Do not blanket-ignore tests or insert actual credentials. Original-code MIT does not replace Hippocratic, GPL/Universal-FOSS, LGPL, font or other upstream terms. Review `LICENSE_SCOPE.md` and `docs/THIRD_PARTY_NOTICES.md`. This release contains no application binaries and is not a production certification.

## 2. Create and publish the showcase repository

Repeat the same Desktop steps with **Name: titanforge-showcase**, the same parent Local path and the exact prepared showcase folder.

Expected content: `index.html`, `styles.css`, `.nojekyll`, `.gitignore`, synthetic `assets`, README, publication status, MIT license/scope and font notices. No backend, database, login form, tracking code, private history or application runtime is included.

Review its new history, commit if necessary with `Initial TitanForge portfolio showcase`, then publish that new repository publicly. Do not publish or change the original private repository. The source and showcase are independent releases, not a full-stack deployment.

## 3. Enable free github.io Pages

1. Open the **new showcase repository → Settings → Pages**.
2. **Build and deployment → Source: Deploy from a branch**.
3. Choose **main → /(root) → Save**. If Desktop used another default branch, choose the actual branch containing `index.html`.
4. Leave **Custom domain blank**. Do not add a CNAME, paid plan, Azure service, registrar or subscription. `.nojekyll` and relative assets are included; no build command or workflow is needed.
5. Use the actual HTTPS URL GitHub reports. With the confirmed account and suggested repository name, the expected form is `https://malik-nivyan.github.io/titanforge-showcase/`; it is **not claimed live before publication**.
6. Check that the hosted page loads and its source links reach the newly published source repository. The page explicitly says the live application is not deployed. Previous local project-prefix evidence is reused; actual hosted URL verification can happen only after the owner publishes.

## 4. Add professional repository metadata

Copy descriptions/topics from [repository metadata](REPOSITORY_METADATA.md). Set the description in Desktop's publish dialog or on GitHub, then use repository **About → gear** for topics. Set the About website field to the actual Pages URL only after it is available.

The `LIVE_APPLICATION_LINK` comment marks where a later verified HTTPS application link may be added. Railway Free remains the preferred **optional** full-stack candidate, but no deployment begins now and reliable zero-cost/TLS/resource compatibility remains unverified.

## Preserved requirements

- The potentially shared historical MySQL administrator password is unchanged; rotation needs separate authorization. The dedicated runtime account is preserved.
- The original repository/history and protected audit copies remain untouched. Cleanup restrictions were not bypassed.
- Real-account authentication, actual email delivery, production TLS/proxy/backup operations and binary/image compliance remain deferred. Do not claim them passed when publishing a static page or source snapshot.

Primary UI references: [Desktop repository creation](https://docs.github.com/en/desktop/overview/creating-your-first-repository-using-github-desktop), [publish a local project](https://docs.github.com/en/desktop/adding-and-cloning-repositories/adding-an-existing-project-to-github-using-github-desktop), [Pages branch/root source](https://docs.github.com/en/pages/getting-started-with-github-pages/configuring-a-publishing-source-for-your-github-pages-site).
