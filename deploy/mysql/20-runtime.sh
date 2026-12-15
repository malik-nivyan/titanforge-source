#!/bin/bash
# Fresh volume only. Official MySQL entrypoint executes this after schema import.
# No xtrace, password arguments, root rotation, grant option or schema privileges.
(set -eu
runtime_password=$(cat /run/secrets/runtime-password)
case "$runtime_password" in *[!a-f0-9]*|'') echo 'Runtime secret must be generated hexadecimal material.' >&2; exit 1;; esac
[ "${#runtime_password}" -ge 64 ] || { echo 'Runtime secret is too short.' >&2; exit 1; }
MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql --protocol=socket --user=root <<SQL
CREATE USER 'titanforge_runtime'@'%' IDENTIFIED BY '$runtime_password' REQUIRE SSL;
GRANT SELECT, INSERT, UPDATE, DELETE ON titanforge.* TO 'titanforge_runtime'@'%';
SQL
unset runtime_password
)
