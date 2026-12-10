#!/bin/sh
set -eu

printf 'app:%s\n' "$DEPLOY_PASSWORD" | chpasswd
export APP_AUTOSTART=false
if [ -x /home/app/current/.venv/bin/gunicorn ]; then
    export APP_AUTOSTART=true
fi

exec supervisord -c /etc/supervisor/lab5.conf
