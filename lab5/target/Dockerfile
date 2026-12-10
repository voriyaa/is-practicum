FROM debian:13.7-slim

RUN apt-get update \
    && apt-get install -y --no-install-recommends ca-certificates openssh-server python3 python3-packaging python3-venv supervisor \
    && rm -rf /var/lib/apt/lists/* \
    && useradd --create-home --shell /bin/sh app \
    && mkdir -p /run/sshd

COPY supervisord.conf /etc/supervisor/lab5.conf
COPY start.sh /usr/local/bin/start.sh

CMD ["sh", "/usr/local/bin/start.sh"]
