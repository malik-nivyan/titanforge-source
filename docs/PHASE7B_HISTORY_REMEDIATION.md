# Phase 7B history remediation — procedure only

**Not executed or authorized by Phase 7A.** No refs, visibility, commits, remotes or history were changed. Credential retirement must precede any cleanup; removing history does not make an exposed password safe.

## Prerequisites / owner approval

1. Establish whether the current server-administrator database account is shared. Coordinate every affected project/client before approved rotation; preserve a secure recovery path. Do not change grants as a side effect. Update protected stores atomically and verify connectivity. Current JWT/payment encryption keys need no gratuitous rotation.
2. Confirm repository ownership and actual visibility in the owner's GitHub settings. An unauthenticated 404 does not establish privacy. Keep publication deferred.
3. Approve a maintenance window, affected refs, collaborator coordination and rewrite/recovery scope. Record who can approve remote changes. No messages are sent automatically.
4. Preserve an encrypted access-controlled mirror/recovery copy outside public documentation. It contains historical secrets and must never be uploaded as an ordinary artifact.

## Inventory and rehearsal

- Inventory all local/remote branches, tags and other refs. Use an approved secret scanner configured for redacted output. Check logs, backups, private IDE/configuration, screenshots, exports, generated artifacts and copied examples—not only application properties.
- The existing four findings are two distinct genuine values in the two recorded commits. Reuse the redacted Phase 6F finding locations, never reproduce values in issues/reports. Check other services/environments where either value was reused.
- Use a separate disposable mirror for rehearsal. Any replacement rules containing literal secrets must be access-restricted, outside the repository and excluded from shell history/logs. Choose narrowly scoped replacement/removal rules; do not delete legitimate schema migration files or business source indiscriminately.
- Rehearse an approved sensitive-data history rewrite with an appropriate tool such as git-filter-repo. Do not run destructive rewrite commands in the active working checkout. Audit every resulting ref, compare the clean source tree, and build/test from a new clone. Preserve an old/new object map privately for recovery.

## Controlled remote cleanup — separate authorization

- Review the rehearsal before approving specific remote ref updates. No blanket mirror/force push is authorized by this document.
- Coordinate protected branches, tags, collaborator reclones, forks, PR refs, caches and hosting support where necessary. A local rewrite alone cannot revoke copies or cached objects.
- Verify all approved remote refs from a fresh clone, rerun the redacted scanner and review release artifacts. Never restore old compromised refs as routine rollback; use protected recovery only through explicit incident review.
- Retain encrypted recovery material for an agreed period, then dispose of it through the owner's approved process. Close the gate only when credential retirement, history/ref review, privacy, software/asset licensing and deferred operational acceptance are evidenced.

No credential values, replacement rules or token hashes belong in this plan.
