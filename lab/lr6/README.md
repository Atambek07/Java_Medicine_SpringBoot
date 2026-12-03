# Лабораторные работы № 6 и № 7 — Spring Boot, GET/POST/PUT/DELETE

## Вариант
**№1 Medicine (Лекарства)** — предметная область «Аптека» (`pharmacy`).

## Состав папки

| Путь | Содержимое |
|---|---|
| `pom.xml` | Maven: Spring Boot 3.4.4, Java 21, `spring-boot-starter-web`, `springdoc-openapi-starter-webmvc-ui` (Swagger) |
| `src/main/resources/application.properties` | `server.port=8080`, пути Swagger UI и API docs |
| `src/main/java/kg/kstu/pharmacy/PharmacyApplication.java` | главный класс, точка входа |
| `src/main/java/kg/kstu/pharmacy/HelloController.java` | `GET /hello` |
| `src/main/java/kg/kstu/pharmacy/Medicine.java` | модель «Лекарство» (перенесена из ЛР 4 без изменений) |
| `src/main/java/kg/kstu/pharmacy/MedicineStorage.java` | хранилище (перенесено из ЛР 4 без изменений) |
| `src/main/java/kg/kstu/pharmacy/MedicineRequest.java` | НОВЫЙ (ЛР 7): record для тела запроса POST/PUT |
| `src/main/java/kg/kstu/pharmacy/MedicineController.java` | REST-контроллер: GET (ЛР 6) + POST, PUT, DELETE (ЛР 7) |
| `src/main/java/kg/kstu/pharmacy/swagger/OpenApiConfig.java` | конфигурация Swagger / OpenAPI 3 |
| `report/Отчёт_ЛР6_Spring_Boot_GET.md` | отчёт ЛР 6 |
| `report/Отчёт_ЛР7_POST_PUT_DELETE.md` | отчёт ЛР 7 |
| `screenshots/` | скриншоты ответов Postman и Swagger UI при защите |

## Как запустить

1. Открыть папку `lab/lr6` в IntelliJ IDEA (файл `pom.xml` должен быть виден).
2. Дождаться, пока Maven скачает библиотеки.
3. Запустить `PharmacyApplication` зелёным треугольником.
4. В консоли: `Tomcat started on port 8080`.
5. Проверить: `http://localhost:8080/hello`.

## Эндпоинты

### ЛР 6 (GET)
| Запрос | Описание |
|---|---|
| `GET /hello` | проверка сервера |
| `GET /medicines` | все лекарства |
| `GET /medicines?manufacturer=…` | поиск по производителю |
| `GET /medicines/{id}` | одно лекарство по id (200 или 404) |
| `GET /medicines/stats` | общая стоимость склада |
| `GET /medicines/count` | количество лекарств |

### ЛР 7 (POST, PUT, DELETE)
| Запрос | Тело | Ответ |
|---|---|---|
| `POST /medicines` | JSON `MedicineRequest` | 201 + `Location` + объект |
| `PUT /medicines/{id}` | JSON `MedicineRequest` | 200 + объект или 404 |
| `DELETE /medicines/{id}` | — | 204 или 404 |

## Swagger / OpenAPI 3

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

## Коллекция Postman

Коллекция **«Аптека API»**, переменная `baseUrl = http://localhost:8080`.

- Папка «ЛР 6» — GET-запросы.
- Папка «ЛР 7» — POST/PUT/DELETE-запросы (сохранять по порядку: данные в памяти).

> **Важно:** проект и коллекцию не удалять — они развиваются до ЛР 10 и сдаются вместе с ней.
