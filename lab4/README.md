# Лаба 4 — Kubernetes

Приложение из второй лабы. nginx проксирует запросы во Flask, PostgreSQL хранит счётчик посещений в `pgdata`.

## Запуск

Нужны Docker, kind, kubectl и Ansible.

```
cd lab4
cp ../lab2/.env.example .env
kind create cluster --name lab4
ansible-playbook site.yml
```

Плейбук собирает образ из `lab2`, загружает его в kind и применяет манифесты.

## Проверка

```
kubectl --context kind-lab4 get pods,svc,pvc
kubectl --context kind-lab4 port-forward svc/nginx 8080:80
```

Во втором терминале проверяем ответы.

```
curl -i http://localhost:8080/health
curl http://localhost:8080/
curl http://localhost:8080/
```

На `/health` приходит `200 OK`, на `/` счётчик увеличивается. При пересоздании пода PostgreSQL данные остаются в томе.

## Скрины

![pods](screenshots/pods.jpg)

![app](screenshots/app.jpg)
