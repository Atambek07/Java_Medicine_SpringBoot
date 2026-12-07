# Лабораторная работа № 9 — «Представление: DTO и сообщения об ошибках»

**Вариант 1 — Medicine (аптека).** Проект ЛР 8, к которому добавлена третья часть
MVC — представление. Ответы описаны записями-DTO, объект модели в ответы не попадает,
все ошибки 400 и 404 приходят как `{"error": "…"}` с текстом на русском.

## Что нового по сравнению с ЛР 8

| Файл | Что это |
|---|---|
| `MedicineShort.java` | **новый:** краткий ответ `{id, name, price}` для списков, методы `from()` и `fromList()` |
| `MedicineDetails.java` | **новый:** подробный ответ — все поля и `totalValue` (метод-расчёт ЛР 2) |
| `MedicineStats.java` | **новый:** статистика объектом `{"totalStockValue": 19450.0}` (доп. задание) |
| `ErrorResponse.java` | **новый:** ответ с ошибкой `{"error": "…"}` |
| `ApiErrorHandler.java` | **новый:** ошибки, найденные самим Spring (нет параметра, неверный JSON, буквы вместо id), тоже как `{"error": "…"}` |
| `MedicineService.java` | `isValid()` заменён на `check()` → текст ошибки или `null`; `sell()` → текст или `null`; `create()`/`update()` больше не проверяют сами |
| `MedicineController.java` | методы с одним объектом возвращают `ResponseEntity<Object>`, добавлены `notFound()` и `badRequest()` |
| `collection/Postman_Collection_LR9_Apteka.json` | коллекция с папками «ЛР 6»–«ЛР 9», в каждом запросе есть тесты |
| `scripts/run_collection.py` | прогон всей коллекции на живом сервере без Postman |

## Запуск

```bash
cd lab/lr9
mvn spring-boot:run        # или PharmacyApplication в IntelliJ
```

Проверка: `http://localhost:8080/hello`, Swagger — `http://localhost:8080/swagger-ui.html`.

## Эндпоинты

| Метод | Путь | Успех | Ошибки |
|---|---|---|---|
| GET | `/medicines[?manufacturer=…]` | 200, `MedicineShort[]` | — |
| GET | `/medicines/{id}` | 200, `MedicineDetails` | 404 |
| GET | `/medicines/stats` | 200, `{"totalStockValue": …}` | — |
| GET | `/medicines/count` | 200, число | — |
| POST | `/medicines` | 201 + `Location`, `MedicineDetails` | 400 |
| PUT | `/medicines/{id}` | 200, `MedicineDetails` | 404, затем 400 |
| DELETE | `/medicines/{id}` | 204 | 404 |
| POST | `/medicines/{id}/sell?count=N` | 200, `MedicineDetails` | 404, затем 400 |

Все ошибки — `{"error": "…"}`; полная таблица текстов в [отчёте](report/Отчёт_ЛР9_DTO_и_сообщения_об_ошибках.md).

## Проверка

```bash
python3 scripts/run_collection.py           # 34/34 PASS на свежем сервере
./scripts/smoke_test.sh                     # быстрая проверка кодов из ЛР 8
```

В Postman: Import → `collection/Postman_Collection_LR9_Apteka.json` → Run collection.

## Документы

- [Отчёт с ответами на контрольные вопросы](report/Отчёт_ЛР9_DTO_и_сообщения_об_ошибках.md)
- [Список скриншотов для защиты](screenshots/README.md)
