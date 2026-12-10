#!/bin/sh
set -eu

docker compose exec -T nexus sh -c 'if [ -f /nexus-data/admin.password ]; then cat /nexus-data/admin.password; fi' |
    docker compose exec -T jenkins sh -eu -c '
        read -r initial || true
        api="$NEXUS_URL/service/rest/v1"
        if ! curl -fs --user "admin:$NEXUS_PASSWORD" "$api/security/users?userId=admin" >/dev/null; then
            printf "%s" "$NEXUS_PASSWORD" | curl -fsS --user "admin:$initial" --request PUT \
                --header "Content-Type: text/plain" --data-binary @- "$api/security/users/admin/change-password"
        fi
        if ! curl -fs --user "admin:$NEXUS_PASSWORD" "$api/repositories/raw/hosted/lab5" >/dev/null; then
            curl -fsS --user "admin:$NEXUS_PASSWORD" --header "Content-Type: application/json" \
                --data "{\"name\":\"lab5\",\"online\":true,\"storage\":{\"blobStoreName\":\"default\",\"strictContentTypeValidation\":false,\"writePolicy\":\"ALLOW_ONCE\"}}" \
                "$api/repositories/raw/hosted"
        fi
    '
