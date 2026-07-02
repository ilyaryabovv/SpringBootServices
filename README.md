# Equipment & Maintenance System

Система из двух микросервисов:
- `equipment-service` — учёт оборудования
- `maintenance-service` — заявки на обслуживание

Оба сервиса используют PostgreSQL, Liquibase и взаимодействуют по HTTP через `/internal/...`.

## Быстрый старт

```bash
docker-compose up --build
```

Swagger:
- Equipment Service: http://localhost:8081/swagger-ui.html
- Maintenance Service: http://localhost:8082/swagger-ui.html

Базы данных:
- `equipment_db`: `localhost:5433` (`equipment/equipment`)
- `maintenance_db`: `localhost:5434` (`maintenance/maintenance`)

Остановка:

```bash
docker-compose down
```

С удалением данных:

```bash
docker-compose down -v
```

## Основные эндпоинты

### Equipment Service (`:8081`)
- `POST /api/equipment-types`
- `GET /api/equipment-types`
- `GET /api/equipment-types/{id}`
- `PUT /api/equipment-types/{id}`
- `DELETE /api/equipment-types/{id}`
- `POST /api/equipment`
- `GET /api/equipment?typeId=...`
- `GET /api/equipment/{id}`
- `PUT /api/equipment/{id}`
- `DELETE /api/equipment/{id}`
- `GET /internal/equipment/{id}` (internal)
- `PATCH /internal/equipment/{id}/status` (internal)

### Maintenance Service (`:8082`)
- `POST /api/service-requests`
- `GET /api/service-requests?status=...&priority=...&equipmentId=...`
- `GET /api/service-requests/{id}`
- `PUT /api/service-requests/{id}`
- `PATCH /api/service-requests/{id}/status`
- `DELETE /api/service-requests/{id}`
- `GET /internal/service-requests/active?equipmentId=...` (internal)

## Soft delete

Физического удаления из БД нет. Все `DELETE`-запросы помечают запись как удалённую.

### Как устроено

1. **Поле `deleted`** — во всех таблицах (`equipment_type`, `equipment`, `service_request`), по умолчанию `false`.

2. **Hibernate-аннотации** на entity:
   - `@SQLDelete` — вместо `DELETE FROM ...` выполняется `UPDATE ... SET deleted = true`
   - `@SQLRestriction("deleted = false")` — все SELECT через JPA автоматически исключают удалённые записи

3. **Уникальность с учётом soft delete** — для `equipment_type.name` и `equipment.inventory_number` используются partial unique index в PostgreSQL:
   ```sql
   CREATE UNIQUE INDEX ... ON table (column) WHERE deleted = false;
   ```
   Это позволяет повторно создать запись с тем же именем или инвентарным номером после soft delete.

### Поведение API

| Действие | Результат |
|----------|-----------|
| `DELETE /api/...` | `204`, запись скрыта из API |
| `GET /api/.../{id}` | `404` для удалённой записи |
| `GET /api/...` (список) | удалённые записи не возвращаются |
| Повторное создание с тем же unique-полем | `201`, если предыдущая запись была soft-deleted |

### Проверка в БД

```bash
docker exec equipment-db psql -U equipment -d equipment_db -c "SELECT id, name, deleted FROM equipment_type;"
```

Удалённые записи видны только при прямом запросе к PostgreSQL (`deleted = true`).