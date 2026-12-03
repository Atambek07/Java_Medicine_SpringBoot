# Лабораторная работа № 8 — «Модель: сервис и правила»

## Вариант

**№ 1 Medicine (Лекарства)** — предметная область «Аптека» (`pharmacy`).

Работа продолжает ЛР 6–7: тот же Spring Boot-сервер, но хранилище, начальные данные
и правила перенесены из контроллера в сервис `MedicineService`, неверные данные
возвращают **400 Bad Request**, а метод-действие `sell()` из ЛР 2 стал запросом
`POST /medicines/{id}/sell?count=…`.

## Состав папки

| Путь | Содержимое |
|---|---|
| `pom.xml` | Maven: Spring Boot 3.4.4, Java 17, `spring-boot-starter-web`, `springdoc-openapi-starter-webmvc-ui` 2.7.0 |
| `src/main/resources/application.properties` | `server.port=8080`, пути Swagger UI и OpenAPI JSON |
| `src/main/java/kg/kstu/pharmacy/PharmacyApplication.java` | главный класс, точка входа |
| `src/main/java/kg/kstu/pharmacy/HelloController.java` | `GET /hello` |
| `src/main/java/kg/kstu/pharmacy/Medicine.java` | модель «Лекарство» (из ЛР 4, без изменений) |
| `src/main/java/kg/kstu/pharmacy/MedicineStorage.java` | хранилище списка и выдача id (из ЛР 4, без изменений) |
| `src/main/java/kg/kstu/pharmacy/MedicineRequest.java` | record для тела запроса POST/PUT (из ЛР 7) |
| `src/main/java/kg/kstu/pharmacy/MedicineService.java` | **НОВЫЙ (ЛР 8):** `@Service`, хранилище, начальные данные, правила `isValid`, `create`, `update`, `sell` |
| `src/main/java/kg/kstu/pharmacy/MedicineController.java` | **ОБНОВЛЁН:** хранилища нет, сервис приходит в конструктор, добавлен `POST /medicines/{id}/sell` |
| `src/main/java/kg/kstu/pharmacy/swagger/OpenApiConfig.java` | **ОБНОВЛЁН:** заголовок и описание ЛР 8, эндпоинт sell |
| `report/Отчёт_ЛР8_Сервис_и_правила_модели.md` | отчёт по ЛР 8 |
| `docs/ПОЛНАЯ_ДОКУМЕНТАЦИЯ_ЛР8.md` | полная техническая документация |
| `collection/Postman_Collection_LR8_Apteka.json` | коллекция Postman v2.1, папки «ЛР 6», «ЛР 7», «ЛР 8» |
| `scripts/smoke_test.sh` | проверка живого сервера через curl (коды 200/201/204/400/404) |
| `screenshots/` | скриншоты ответов Postman и Swagger UI для защиты |

## Как запустить

1. Открыть папку `lab/lr8` в IntelliJ IDEA (виден `pom.xml`).
2. Дождаться загрузки Maven-зависимостей.
3. Запустить `PharmacyApplication` зелёным треугольником.
4. В консоли: `Tomcat started on port 8080`.
5. Проверить: `http://localhost:8080/hello` → `Привет! Сервер аптеки работает.`

Сборка из терминала:

```bash
cd lab/lr8
mvn -o -q clean package -DskipTests
```

Сборка проверена командой `mvn -o -q clean package -DskipTests`. Если локальный
кэш Maven неполный, используйте `mvn -q -DskipTests package`.

## Начальные данные

Конструктор `MedicineService` создаёт 5 лекарств и сразу продаёт 10 упаковок лекарства с id 1:

| id | Название | Производитель | Цена | Остаток |
|---|---|---|---|---|
| 1 | Парацетамол | Фармак | 45.0 | **90** (было 100, продано 10) |
| 2 | Ибупрофен | Хемофарм | 60.0 | 50 |
| 3 | Амоксициллин | Фармак | 120.0 | 30 |
| 4 | Нурофен | Рекитт Бенкейзер | 90.0 | 20 |
| 5 | Аспирин | Байер | 35.0 | 200 |

Отсюда: `GET /medicines/count` → `5`, `GET /medicines/stats` → `19450.0`.

## Эндпоинты

| Метод | Путь | Параметры / тело | Успех | Ошибки |
|---|---|---|---|---|
| GET | `/hello` | — | 200, строка | — |
| GET | `/medicines` | `?manufacturer=…` (необязательно) | 200, массив | — |
| GET | `/medicines/{id}` | — | 200, объект | 404 |
| GET | `/medicines/stats` | — | 200, число | — |
| GET | `/medicines/count` | — | 200, число | — |
| POST | `/medicines` | JSON `MedicineRequest` | 201 + `Location` + объект | 400 |
| PUT | `/medicines/{id}` | JSON `MedicineRequest` | 200 + объект | 404, 400 |
| DELETE | `/medicines/{id}` | — | 204, без тела | 404 |
| **POST** | **`/medicines/{id}/sell`** | **`?count=3`** | **200 + обновлённый объект** | **404, 400** |

Порядок проверок: сначала существование объекта (**404**), затем допустимость данных
или выполнения действия (**400**).

## Правила валидации

Проверяются сеттерами класса `Medicine` в методе `MedicineService.isValid`:

| Поле | Правило | Неверное значение → 400 |
|---|---|---|
| `name` | не `null` и не пустая строка | `""`, `"   "`, `null` |
| `manufacturer` | не `null` и не пустая строка | `""`, `"   "`, `null` |
| `price` | `>= 0` | `-5` |
| `quantity` | `>= 0` | `-1` |

Для действия `sell`: `count > 0` и `count <= quantity` (проверяет `Medicine.sell`).

## Postman

Коллекция: `collection/Postman_Collection_LR8_Apteka.json`, переменная
`baseUrl = http://localhost:8080`.

- «ЛР 6 — GET» — чтение, поиск, статистика.
- «ЛР 7 — POST/PUT/DELETE» — создание, изменение, удаление.
- «ЛР 8 — сервис и правила» — 400 на неверные POST/PUT, действие `sell`
  (успех, нехватка упаковок, `count=0`, несуществующий id, без параметра),
  `stats` и `count` до/после продажи.

Запросы «ЛР 8» рассчитаны на **свежезапущенный** сервер: `stats` до продажи = `19450.0`,
после продажи 10 упаковок = `19000.0`, `count` в обоих случаях = `5`.

## Swagger / OpenAPI 3

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Проверка живого сервера

```bash
cd lab/lr8/scripts
./smoke_test.sh                      # по умолчанию http://localhost:8080
./smoke_test.sh http://localhost:8081
```

Скрипт печатает `PASS`/`FAIL` по каждому шагу и завершается с кодом 0, только если
все проверки прошли. `jq` не требуется.

## Документация

- [Отчёт по ЛР 8](report/Отчёт_ЛР8_Сервис_и_правила_модели.md)
- [Полная техническая документация](docs/ПОЛНАЯ_ДОКУМЕНТАЦИЯ_ЛР8.md)

> Проект и коллекцию не удалять: они развиваются до ЛР 10 и сдаются вместе с ней.
