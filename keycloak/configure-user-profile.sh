#!/bin/sh
set -eu

server=http://keycloak:8080
realm=buy-right-here
kcadm=/opt/keycloak/bin/kcadm.sh
attempt=1

while [ "$attempt" -le 60 ]; do
  if "$kcadm" config credentials \
    --server "$server" \
    --realm master \
    --user "$KEYCLOAK_ADMIN" \
    --password "$KEYCLOAK_ADMIN_PASSWORD"; then
    "$kcadm" update "realms/$realm/users/profile" \
      -f /opt/keycloak/data/import/user-profile.json
    echo "Configured Keycloak user profile for realm $realm."
    exit 0
  fi

  if [ "$attempt" -eq 60 ]; then
    echo "Keycloak did not become ready; user profile configuration failed." >&2
    exit 1
  fi

  sleep 2
  attempt=$((attempt + 1))
done
