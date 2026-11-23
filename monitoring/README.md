# Monitoring

Приложение запускается первым, метрики — `http://localhost:8081/metrics`.

```bash
docker compose up -d
```

| Сервис | Адрес | Проверка |
|---|---|---|
| Prometheus | http://localhost:9090 | Status → Targets: job `library` = `UP` |
| Grafana | http://localhost:3000 | `admin` / `admin`, Data Source уже подключён |

Дашборд создаётся в интерфейсе Grafana и хранится в томе `grafana-data`.

```bash
docker compose down      # остановить
docker compose down -v   # остановить и удалить данные
```
