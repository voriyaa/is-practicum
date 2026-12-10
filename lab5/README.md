# Лаба 5 — Jenkins

Приложение из второй лабы, исходники в `../lab2/app`.

- `lab5-build` собирает архив, запускает Ruff и pytest, публикует Allure-отчёт и загружает `app-<номер сборки>.tar.gz` в Nexus.
- `lab5-deploy` принимает номер сборки, скачивает архив и запускает плейбук Ansible на `app-node`. Сборочный джоб вызывает его после загрузки архива.

## Запуск

```
cd lab5
cp .env.example .env
mkdir -p keys
ssh-keygen -q -t ed25519 -N "" -f keys/ssh_host_ed25519_key
awk '{print "app-node", $1, $2}' keys/ssh_host_ed25519_key.pub > keys/known_hosts
docker compose up -d --build --wait
sh init-nexus.sh
```

Jenkins на `http://localhost:8082`, Nexus Repository Core на `http://localhost:8081`. Логин в обоих `admin`, пароли в `.env`.

Два джоба создаются при запуске Jenkins из файлов в этой папке. Открываем `lab5-build` и жмём **Build Now**. В результате сборки появится **Allure Report**.

Для повторного деплоя открываем `lab5-deploy` → **Build with Parameters** и указываем `VERSION`.

## Проверка

```
curl -i http://localhost:8085/health
curl http://localhost:8085/
curl http://localhost:8085/
```

На `/health` приходит `200 OK`, на `/` увеличивается счётчик. Архив виден в raw-репозитории `lab5` в Nexus.

## Скрины

![pipeline](screenshots/pipeline.jpg)

![app](screenshots/app.jpg)
