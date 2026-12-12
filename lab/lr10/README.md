# Лабораторная работа № 10 — «Вторая сущность и связь. Сдача проекта»

**Вариант 1 — Medicine + Pharmacy.** Итоговый проект курса: весь веб-API ЛР 6–10
плюс вторая сущность «Аптека» и связь «один ко многим» через поле `pharmacyId`.

## Что нового по сравнению с ЛР 9

| Файл | Что это |
|---|---|
| `Pharmacy.java` | **новый:** аптека — `id`, `name`, `address`; сеттеры с проверкой (не пустые) |
| `PharmacyRequest.java`, `PharmacyResponse.java` | **новые:** тело запроса и ответ (`from()`, `fromList()`) |
| `PharmacyService.java` | **новый:** список аптек, `nextId`, три начальные аптеки, `check()`, `create()`, `removeById()` |
| `PharmacyController.java` | **новый:** `GET /pharmacies`, `GET /pharmacies/{id}`, `POST /pharmacies`, запрос связи `GET /pharmacies/{id}/medicines`, `DELETE /pharmacies/{id}` (доп.) |
| `Medicine.java` | поле `pharmacyId` с геттером и сеттером без проверки |
| `MedicineRequest.java` | компонент `pharmacyId` |
| `MedicineStorage.java` | поиск `findByPharmacy(id)` |
| `MedicineService.java` | получает `PharmacyService` в конструкторе; `check()` проверяет, что аптека есть; `create()`/`update()` записывают связь |
| `MedicineDetails.java` | компоненты `pharmacyId` и `pharmacy` (название аптеки) |
| `src/test/.../PharmacyApiTest.java` | **новый:** 8 тестов MockMvc по всем ЛР 6–10 |
| `collection/Postman_Collection_LR10_Apteka.json` | папки «ЛР 6»–«ЛР 10», 50 запросов с тестами |
| `scripts/run_collection.py` | прогон всей коллекции без Postman |

## Запуск

```bash
cd lab/lr10
mvn spring-boot:run        # или PharmacyApplication в IntelliJ
```

Swagger UI: `http://localhost:8080/swagger-ui.html`.

### Релиз: сервер + сайт одним jar

```bash
cd lab/frontend && npm ci && npm run build:release   # сайт → src/main/resources/static
cd ../lr10 && mvn package && java -jar target/pharmacy-1.0.0.jar
```

Сайт «Аптечный склад»: `http://localhost:8080/` — весь функционал API (аптеки, лекарства,
продажа, изменение, удаление, фильтр). Подробнее — раздел «Релиз» в отчёте.

## Все эндпоинты проекта

| Метод | Путь | Успех | Ошибки | ЛР |
|---|---|---|---|---|
| GET | `/hello` | 200 | — | 6 |
| GET | `/medicines[?manufacturer=…]` | 200, краткие ответы | — | 6, 9 |
| GET | `/medicines/{id}` | 200, подробный ответ | 404 | 6, 9, 10 |
| GET | `/medicines/stats` | 200, `{"totalStockValue": …}` | — | 6, 9 |
| GET | `/medicines/count` | 200, число | — | 6 |
| POST | `/medicines` | 201 + `Location` | 400 | 7–10 |
| PUT | `/medicines/{id}` | 200 | 404, 400 | 7–10 |
| DELETE | `/medicines/{id}` | 204 | 404 | 7 |
| POST | `/medicines/{id}/sell?count=N` | 200 | 404, 400 | 8, 9 |
| GET | `/pharmacies` | 200, массив | — | 10 |
| GET | `/pharmacies/{id}` | 200 | 404 | 10 |
| POST | `/pharmacies` | 201 + `Location` | 400 | 10 |
| GET | `/pharmacies/{id}/medicines` | 200, краткие ответы (`[]`, если пусто) | 404 | 10 |
| DELETE | `/pharmacies/{id}` | 204 | 404; 400, если в аптеке есть лекарства | 10 (доп.) |

Тело `POST`/`PUT /medicines`:

```json
{"name": "Цитрамон", "manufacturer": "Фармстандарт", "price": 25.0, "quantity": 40, "pharmacyId": 1}
```

## Проверка

```bash
mvn test                                    # 9/9 тестов
python3 scripts/run_collection.py           # 50/50 PASS на свежем сервере
```

## Документы

- [Отчёт: чек-лист сдачи, MVC, путь запроса, ответы на вопросы](report/Отчёт_ЛР10_Вторая_сущность_и_сдача_проекта.md)
- [Список скриншотов для защиты](screenshots/README.md)
