# Отчёт по лабораторной работе № 7 «POST, PUT и DELETE: изменение данных»

## Титульный лист

КЫРГЫЗСКИЙ ГОСУДАРСТВЕННЫЙ ТЕХНИЧЕСКИЙ УНИВЕРСИТЕТ им. И. РАЗЗАКОВА  
Институт информационных технологий  
Кафедра «Программное обеспечение компьютерных систем»  
Дисциплина: «Проектирование ПО на основе структурного шаблона (PCMEF)»  
Направление 710400 «Программная инженерия»  
Бишкек 2026

**Лабораторная работа № 7. POST, PUT и DELETE: изменение данных**  
Студент: ____________________________________  
Группа: ____________________  
Вариант: **1 — Medicine (Лекарства)**  
Предметная область: **Аптека (pharmacy)**  
Базовый проект: **ЛР 6 (Spring Boot, GET-запросы)**  
Преподаватель: ____________________________________

---

## 1. Цель работы

Научить сервер создавать, изменять и удалять объекты по запросам **POST, PUT и DELETE**; принимать JSON из тела запроса; отвечать кодами **201, 204 и 404**; увидеть, что сервер пока делает с неверными данными.

Работа продолжает ЛР 6: в тот же контроллер дописываются новые методы. Хранилище по-прежнему живёт в поле контроллера (в ЛР 8 оно переедет в отдельный класс модели).

---

## 2. Что понадобилось

| Средство | Назначение |
|---|---|
| Проект и коллекция Postman из ЛР 6 | База: Spring Boot-сервер на `http://localhost:8080`, контроллер `MedicineController` |
| JDK 21, IntelliJ IDEA | Разработка и запуск |
| Postman Desktop | Проверка POST/PUT/DELETE-запросов к локальному серверу |
| Конспект лекции 7 | Теория по `@PostMapping`, `@PutMapping`, `@DeleteMapping`, `@RequestBody`, record |

---

## 3. Проектирование (операции CRUD в контроллере)

| Операция | Запрос | Аннотация | Хранилище | Ответ |
|---|---|---|---|---|
| создать | `POST /medicines` | `@PostMapping` | `add()` | **201** + `Location` |
| прочитать | `GET /medicines`, `GET /medicines/{id}` | `@GetMapping` | `getAll()`, `findById()` | **200** или **404** |
| изменить | `PUT /medicines/{id}` | `@PutMapping` | `findById()` + сеттеры | **200** или **404** |
| удалить | `DELETE /medicines/{id}` | `@DeleteMapping` | `removeById()` | **204** или **404** |

У разных запросов может быть один путь: `/medicines` отвечает на GET и POST, `/medicines/{id}` — на GET, PUT и DELETE. Spring выбирает метод контроллера по паре «метод HTTP + путь».

---

## 4. Структура проекта (ЛР 6 + ЛР 7)

```
lab/lr6/
├── pom.xml                              # Spring Boot 3.4.4, Java 21, Spring Web, SpringDoc Swagger
├── src/main/resources/application.properties
└── src/main/java/kg/kstu/pharmacy/
    ├── PharmacyApplication.java         # точка входа
    ├── HelloController.java             # GET /hello
    ├── Medicine.java                    # модель «Лекарство» (из ЛР 4)
    ├── MedicineStorage.java             # хранилище (из ЛР 4)
    ├── MedicineRequest.java             # НОВЫЙ: record для тела запроса POST/PUT
    ├── MedicineController.java          # ОБНОВЛЁН: + POST, PUT, DELETE (ЛР 7)
    └── swagger/OpenApiConfig.java       # конфигурация Swagger / OpenAPI 3
```

---

## 5. Код проекта

### 5.1. `MedicineRequest.java` — запись для тела запроса (НОВЫЙ)

```java
package kg.kstu.pharmacy;

public record MedicineRequest(String name, String manufacturer, double price, int quantity) {
}
```

Компоненты совпадают с параметрами конструктора `Medicine(String, String, double, int)` из ЛР 4 в том же порядке и с теми же типами.

**Зачем отдельная запись, а не класс модели?**  
Клиент мог бы прислать `"id"` или `"prescription": false` и выдать лекарство в обход логики хранилища. Запись принимает только те поля, которые клиент имеет право прислать. Если в теле есть лишние поля (например, `"id"`), Spring их пропускает. Значения читают так: `request.name()`, `request.price()` — без слова `get`. Сеттеров у записи нет.

### 5.2. `MedicineController.java` — новые методы ЛР 7

#### POST /medicines — создание (201 Created)

```java
@PostMapping("/medicines")
public ResponseEntity<Medicine> create(@RequestBody MedicineRequest request) {
    Medicine medicine = new Medicine(
            request.name(),
            request.manufacturer(),
            request.price(),
            request.quantity()
    );
    storage.add(medicine);  // хранилище выдаёт уникальный id
    URI location = URI.create("/medicines/" + medicine.getId());
    return ResponseEntity.created(location).body(medicine); // 201 + Location
}
```

- `@RequestBody MedicineRequest request` — Spring читает JSON из тела и делает из него объект записи. Требуется заголовок `Content-Type: application/json` (Postman: Body → raw → JSON).
- `storage.add(medicine)` — хранилище выдаёт объект с уникальным `id`.
- `ResponseEntity.created(location)` — код **201 Created** и заголовок `Location: /medicines/{id}`.
- `.body(medicine)` — созданный объект в теле ответа.

#### PUT /medicines/{id} — изменение (200 или 404)

```java
@PutMapping("/medicines/{id}")
public ResponseEntity<Medicine> update(@PathVariable int id,
                                       @RequestBody MedicineRequest request) {
    Medicine medicine = storage.findById(id);
    if (medicine == null) {
        return ResponseEntity.notFound().build(); // 404
    }
    medicine.setName(request.name());
    medicine.setManufacturer(request.manufacturer());
    medicine.setPrice(request.price());
    medicine.setQuantity(request.quantity());
    // prescription (boolean) не имеет сеттера — PUT его не меняет
    return ResponseEntity.ok(medicine);           // 200
}
```

- `findById(id)` вернул `null` → **404 Not Found**.
- Иначе вызываются **все сеттеры** класса Medicine: `setName`, `setManufacturer`, `setPrice`, `setQuantity`.
- Логическое поле `prescription` **не меняется** — у него нет сеттера, его меняет только метод-действие `sell()` из ЛР 2.
- Возвращается **200 OK** с обновлённым объектом.

#### DELETE /medicines/{id} — удаление (204 или 404)

```java
@DeleteMapping("/medicines/{id}")
public ResponseEntity<Void> delete(@PathVariable int id) {
    if (!storage.removeById(id)) {
        return ResponseEntity.notFound().build(); // 404
    }
    return ResponseEntity.noContent().build();    // 204
}
```

- `removeById(id)` вернул `false` → **404 Not Found**.
- Иначе → **204 No Content** без тела.
- Повторный DELETE того же id → **404** (удалять уже нечего).

### 5.3. Существующие GET-методы (ЛР 6)

Без изменений: `GET /medicines`, `GET /medicines?manufacturer=…`, `GET /medicines/{id}`, `GET /medicines/stats`, `GET /medicines/count`, `GET /hello`.

---

## 6. Таблица эндпоинтов (ЛР 6 + ЛР 7)

| Операция | Запрос | Тело | Ответ |
|---|---|---|---|
| все лекарства | `GET /medicines` | — | 200, JSON-массив |
| по производителю | `GET /medicines?manufacturer=…` | — | 200, JSON-массив (или `[]`) |
| одно лекарство | `GET /medicines/{id}` | — | 200 + JSON или 404 |
| общая стоимость | `GET /medicines/stats` | — | 200, число |
| количество | `GET /medicines/count` | — | 200, число |
| проверка | `GET /hello` | — | 200, строка |
| **создать** | **`POST /medicines`** | **JSON `MedicineRequest`** | **201 + `Location` + JSON** |
| **изменить** | **`PUT /medicines/{id}`** | **JSON `MedicineRequest`** | **200 + JSON или 404** |
| **удалить** | **`DELETE /medicines/{id}`** | — | **204 или 404** |

---

## 7. Ожидаемые ответы (примеры)

### POST /medicines — создание
Тело запроса:
```json
{
  "name": "Первый учитель",
  "manufacturer": "Фармак",
  "price": 150.0,
  "quantity": 40
}
```
Ответ (код **201 Created**, заголовок `Location: /medicines/6`):
```json
{
  "id": 6,
  "name": "Первый учитель",
  "manufacturer": "Фармак",
  "price": 150.0,
  "quantity": 40,
  "prescription": false
}
```

### GET /medicines/6 — проверка созданного
Ответ (код **200 OK**): тот же объект с `id: 6`.

### PUT /medicines/6 — изменение
Тело запроса:
```json
{
  "name": "Парацетамол Форте",
  "manufacturer": "Фармак",
  "price": 180.0,
  "quantity": 30
}
```
Ответ (код **200 OK**): объект с обновлёнными полями, `id` остаётся 6, `prescription` не меняется.

### PUT /medicines/99 — несуществующий
Ответ: **404 Not Found**, тела нет.

### DELETE /medicines/6 — удаление
Ответ: **204 No Content**, тела нет.

### DELETE /medicines/6 — повторный
Ответ: **404 Not Found**.

---

## 8. Проверка неверных данных (раздел 3, пункт 6 методички)

Вариант 1 Medicine: неверное значение **`"price": -5`**, по умолчанию конструктор ставит `0`.

### POST с некорректной ценой
Тело:
```json
{
  "name": "Тест",
  "manufacturer": "ТестПроизводитель",
  "price": -5,
  "quantity": 10
}
```
**Что ответил сервер:** **201 Created** (объект создан).  
**Что оказалось в объекте:** `price = 0` (сеттер не принял отрицательную цену, конструктор записал значение по умолчанию `0`).

### PUT с некорректной ценой
Тот же объект, PUT с `"price": -5`:
**Ответ:** **200 OK**, но цена в объекте осталась прежней (сеттер не принял, поле не изменилось).

**Почему это плохо для клиента:**  
Сервер отвечает «успех» (201/200), но молча игнорирует недопустимые данные. Клиент не узнаёт, что его значения отвергнуты. В ЛР 8 сервер научится отвечать на такие запросы кодом **400 Bad Request**.

### Ошибки, которые Spring обрабатывает сам

| Запрос | Код | Причина (в консоли IntelliJ IDEA) |
|---|---|---|
| POST с ошибкой в JSON (лишняя запятая, одинарные кавычки) | 400 | `JSON parse error: Unexpected character …` |
| POST с Body → Text вместо JSON | 415 | `Content-Type 'text/plain;charset=UTF-8' is not supported` |
| POST без тела (Body → none) | 400 | `Required request body is missing` |
| POST без числового поля (нет price/quantity) | 400 | `Cannot map null into type int` |
| DELETE /medicines (без id) | 405 | `Request method 'DELETE' is not supported` |

---

## 9. Коллекция Postman

Коллекция **«Аптека API»**, переменная `baseUrl = http://localhost:8080`, папка **«ЛР 7»**.

Запросы в папке «ЛР 7» (сохранять **строго по порядку**, т.к. данные в памяти):

| Запрос | Метод | Адрес | Тело | Ожидаемый код |
|---|---|---|---|---|
| Создать лекарство | POST | `{{baseUrl}}/medicines` | JSON `MedicineRequest` | 201 + `Location` |
| Получить созданное | GET | `{{baseUrl}}/medicines/{id}` | — | 200 |
| Изменить лекарство | PUT | `{{baseUrl}}/medicines/{id}` | JSON `MedicineRequest` | 200 |
| Изменить несуществующее | PUT | `{{baseUrl}}/medicines/999` | JSON `MedicineRequest` | 404 |
| Удалить лекарство | DELETE | `{{baseUrl}}/medicines/{id}` | — | 204 |
| Повторное удаление | DELETE | `{{baseUrl}}/medicines/{id}` | — | 404 |
| POST с неверной ценой (-5) | POST | `{{baseUrl}}/medicines` | JSON с `price: -5` | 201 (price=0) |
| POST с ошибкой JSON | POST | `{{baseUrl}}/medicines` | некорректный JSON | 400 |
| POST с Text вместо JSON | POST | `{{baseUrl}}/medicines` | текст, не JSON | 415 |
| DELETE без id | DELETE | `{{baseUrl}}/medicines` | — | 405 |

> **Важно:** данные живут только пока сервер работает. После перезапуска снова только 5 объектов из конструктора, и новый объект получит следующий id. Поэтому DELETE сработает только если объект уже создан POST-запросом.

**Дополнительно (по желанию):** отправить POST с полем `"id": 100` — у созданного объекта будет **другой id** (выдан хранилищем), потому что поле `id` из записи не попадает в конструктор Medicine (запись не содержит поля `id`), а хранилище назначает свой `id` через `add()`.

---

## 10. Swagger / OpenAPI 3

Документация доступна после запуска сервера:

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

Все эндпоинты ЛР 7 (`POST /medicines`, `PUT /medicines/{id}`, `DELETE /medicines/{id}`) отмечены аннотациями `@Operation`, `@ApiResponse`, `@Parameter` и отображаются в Swagger UI рядом с GET-методами ЛР 6.

---

## 11. Ответы на контрольные вопросы

**1. Какие методы HTTP соответствуют операциям CRUD? Какие аннотации нужны для каждого из них?**  
POST — Create → `@PostMapping`; GET — Read → `@GetMapping`; PUT — Update → `@PutMapping`; DELETE — Delete → `@DeleteMapping`.

**2. Как Spring понимает, какой метод контроллера вызвать, если у GET /books и POST /books один путь?**  
Spring выбирает метод по паре «метод HTTP + путь». GET /books и POST /books — разные пары, поэтому вызываются разные методы контроллера.

**3. Что делает аннотация @RequestBody? Какой заголовок должен быть у такого запроса?**  
`@RequestBody` говорит Spring прочитать JSON из тела запроса и преобразовать в объект (запись/класс). Заголовок запроса должен быть `Content-Type: application/json` (в Postman: Body → raw → JSON).

**4. Почему тело запроса принимают в отдельную запись, а не прямо в класс модели?**  
Клиент мог бы прислать `"id"` или `"prescription"` и обойти логику хранилища. Запись содержит только те поля, которые клиент имеет право прислать. Лишние поля Spring пропускает.

**5. Что такое запись (record)? Как прочитать из неё значение title?**  
Record — специальный класс-контейнер для данных. Java сама создаёт поля, конструктор и методы чтения без слова `get`. Читают так: `request.name()` (для MedicineRequest), а не `request.getName()`.

**6. Чем отличаются коды 200, 201 и 204? Что содержит заголовок Location?**  
200 OK — операция успешна, тело содержит результат. 201 Created — объект создан, в заголовке `Location` адрес нового объекта. 204 No Content — объект удалён, тела в ответе нет.

**7. Почему PUT не меняет логическое поле вашего класса?**  
У класса Medicine нет сеттера для поля `prescription`. Логическое поле меняет только метод-действие `sell()` из ЛР 2. Поэтому PUT его не меняет.

**8. Что ответит сервер на два одинаковых запроса DELETE /books/5 подряд и почему?**  
Первый — 204 No Content (книга удалена). Повторный — 404 Not Found (книги с таким id больше не существует).

**9. Что сейчас происходит, если в POST прислать недопустимое значение поля? Чем это плохо для клиента?**  
Сервер отвечает 201 Created, но конструктор записывает значение по умолчанию (например, `price = 0` вместо `-5`). Клиент не узнаёт, что его данные отвергнуты — это плохо, т.к. клиент думает, что всё сохранилось.

**10. Почему после перезапуска сервера добавленные объекты пропадают?**  
Хранилище живёт в поле контроллера в оперативной памяти. После перезапуска создаётся новый контроллер с пустым хранилищем и только 5 объектами из конструктора.

---

## 12. Частые ошибки

| Что вы видите | Причина | Что делать |
|---|---|---|
| 415, в консоли `Content-Type 'text/plain…' is not supported` | в Postman выбрано Text или form-data | Body → raw → JSON |
| 400, `JSON parse error: Unexpected character` | ошибка в JSON: лишняя запятая, одинарные кавычки | исправить JSON |
| 400, `Cannot map null into type int` | в теле нет числового поля | передать все числовые поля (price, quantity) |
| 400, `Required request body is missing` | тело не отправлено | Body → raw → JSON и сам JSON |
| 405 на PUT или DELETE | в пути нет id | PUT /medicines/3, DELETE /medicines/3 |
| `cannot find symbol … method getTitle()` | у записи нет методов get | читать так: `request.title()` / `request.name()` |
| POST возвращает 200, а не 201 | использован `ResponseEntity.ok()` вместо `created(location)` | использовать `ResponseEntity.created(location)` |
| объект «пропал», PUT отвечает 404 | сервер перезапускали — данные в памяти | сначала создать объект запросом POST |

---

## 13. Заключение

В ходе лабораторной работы контроллер `MedicineController` дополнен операциями изменения данных:

- **POST /medicines** — создание лекарства, ответ **201 Created** с заголовком `Location` и созданным объектом.
- **PUT /medicines/{id}** — изменение лекарства, ответ **200 OK** с объектом или **404 Not Found**. Логическое поле `prescription` не меняется (нет сеттера).
- **DELETE /medicines/{id}** — удаление лекарства, ответ **204 No Content** или **404 Not Found**.
- Создана запись `MedicineRequest` для приёма JSON из тела запроса.
- Все эндпоинты задокументированы в Swagger UI (`/swagger-ui.html`).
- Проверена обработка неверных данных: сервер пока отвечает 201/200, но молча игнорирует недопустимые значения (исправление в ЛР 8 — код 400).

Проект и коллекцию Postman не удалять — они развиваются до ЛР 10 и сдаются вместе с ней.

---

## Приложение. Состав файлов

| Файл | Назначение |
|---|---|
| `MedicineRequest.java` | record для тела запроса POST/PUT (НОВЫЙ) |
| `MedicineController.java` | контроллер: GET (ЛР 6) + POST, PUT, DELETE (ЛР 7) |
| `OpenApiConfig.java` | конфигурация Swagger / OpenAPI 3 |
| `report/Отчёт_ЛР7_POST_PUT_DELETE.md` | этот отчёт |
| `screenshots/` | скриншоты ответов Postman и Swagger UI при защите |
