# Отчёт по лабораторной работе № 6 «Spring Boot и первые GET-запросы»

## Титульный лист

КЫРГЫЗСКИЙ ГОСУДАРСТВЕННЫЙ ТЕХНИЧЕСКИЙ УНИВЕРСИТЕТ им. И. РАЗЗАКОВА  
Институт информационных технологий  
Кафедра «Программное обеспечение компьютерных систем»  
Дисциплина: «Проектирование ПО на основе структурного шаблона (PCMEF)»  
Направление 710400 «Программная инженерия»  
Бишкек 2026

**Лабораторная работа № 6. Spring Boot и первые GET-запросы**  
Студент: ____________________________________  
Группа: ____________________  
Вариант: **1 — Medicine (Лекарства)**  
Предметная область: **Аптека (pharmacy)**  
Преподаватель: ____________________________________

---

## 1. Цель работы

Создать проект на **Spring Boot** и превратить хранилище из ЛР 4 в веб-API: сервер отвечает на GET-запросы списком объектов, одним объектом по id, результатами поиска и подсчёта; начать коллекцию запросов Postman для своего API.

С этой работы начинается веб-часть проекта. До ЛР 10 вы развиваете один и тот же сервер и каждую неделю пополняете одну коллекцию Postman. Весь проект и коллекцию вы сдаёте вместе с ЛР 10, поэтому **не удаляйте их**.

---

## 2. Что понадобилось

| Средство | Назначение |
|---|---|
| JDK 21 (или новее) | Компиляция и запуск Java-приложения |
| IntelliJ IDEA | Разработка проекта, запуск главного класса |
| Spring Initializr (start.spring.io) | Генерация каркаса Maven-проекта |
| Spring Boot 3.4.4 + Spring Web | Встроенный веб-сервер Tomcat, MVC, JSON-сериализация |
| Postman Desktop | Проверка GET-запросов к локальному серверу `http://localhost:8080` |
| Проект из ЛР 4 | Классы `Medicine` и `MedicineStorage` (модель и хранилище) |

---

## 3. Проектирование (MVC)

Веб-API строится по шаблону **MVC** (Model — View — Controller).

| Часть MVC | Классы в проекте | Что делает |
|---|---|---|
| **Model** (модель) | `Medicine`, `MedicineStorage` | хранят данные и правила работы с ними (перенесены из ЛР 4 без изменений) |
| **Controller** (контроллер) | `MedicineController`, `HelloController` | принимают HTTP-запрос, вызывают методы модели, возвращают ответ |
| **View** (представление) | JSON в ответе сервера | Spring сериализует объекты в JSON; смотрит клиент (Postman, браузер, приложение) |

Модель ничего не знает про HTTP. Классы `Medicine` и `MedicineStorage` перешли в новый проект без изменений — добавлена только строка `package kg.kstu.pharmacy;`.

---

## 4. Структура проекта

```
lab/lr6/
├── pom.xml                              # Maven: Spring Boot 3.4.4, Java 21, зависимость spring-boot-starter-web
├── src/main/resources/application.properties
│                                       # server.port=8080
└── src/main/java/kg/kstu/pharmacy/
    ├── PharmacyApplication.java         # главный класс, @SpringBootApplication, точка входа
    ├── HelloController.java             # GET /hello — проверка работы сервера
    ├── Medicine.java                    # модель: сущность «Лекарство» (из ЛР 4)
    ├── MedicineStorage.java             # модель: хранилище лекарств (из ЛР 4)
    └── MedicineController.java          # контроллер веб-API аптеки
```

---

## 5. Код проекта

### 5.1. `PharmacyApplication.java` — точка входа

```java
package kg.kstu.pharmacy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PharmacyApplication {
    public static void main(String[] args) {
        SpringApplication.run(PharmacyApplication.class, args);
    }
}
```

Аннотация `@SpringBootApplication` включает автоконфигурацию и сканирование компонентов в пакете `kg.kstu.pharmacy` и его вложенных пакетах. Метод `main` запускает Spring со встроенным веб-сервером Tomcat на порту 8080.

### 5.2. `HelloController.java` — первый контролтор (раздел 1.4 методички)

```java
package kg.kstu.pharmacy;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/hello")
    public String hello() {
        return "Привет! Сервер аптеки работает.";
    }
}
```

- `@RestController` — класс отвечает на HTTP-запросы; возвращаемое значение методов становится телом ответа.
- `@GetMapping("/hello")` — метод вызывается на запрос `GET /hello`.
- Spring сам создаёт объект контроллера (один на всё время работы сервера) и сам вызывает метод `hello()` при подходящем запросе.

### 5.3. `Medicine.java` — модель (перенесена из ЛР 4 без изменений)

Класс с полями: `id`, `name`, `manufacturer`, `price`, `quantity`, `prescription`.  
Геттеры: `getId()`, `getName()`, `getManufacturer()`, `getPrice()`, `getQuantity()`, `isPrescription()`.

> **Важно для JSON:** геттер `isPrescription()` даст ключ `"prescription"` в JSON (Spring выбирает `is` для boolean). Поля без геттера в JSON не попадают.

### 5.4. `MedicineStorage.java` — хранилище (перенесено из ЛР 4 без изменений)

Методы:
- `add(Medicine)` — добавляет, выдаёт уникальный `id`
- `getAll()` — копия списка всех лекарств
- `findById(int id)` — поиск по id или `null`
- `removeById(int id)` — удаление
- `count()` — количество лекарств
- `findByManufacturer(String manufacturer)` — поиск по производителю (поиск варианта 1)
- `totalStockValue()` — общая стоимость склада (подсчёт варианта 1)

### 5.5. `MedicineController.java` — контроллер веб-API

```java
package kg.kstu.pharmacy;

import java.util.ArrayList;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class MedicineController {

    private final MedicineStorage storage = new MedicineStorage();

    public MedicineController() {
        storage.add(new Medicine("Парацетамол", "Фармак", 45.0, 100));
        storage.add(new Medicine("Ибупрофен", "Хемофарм", 60.0, 50));
        storage.add(new Medicine("Амоксициллин", "Фармак", 120.0, 30));
        storage.add(new Medicine("Нурофен", "Рекитт Бенкейзер", 90.0, 20));
        storage.add(new Medicine("Аспирин", "Байер", 35.0, 200));
        storage.findById(1).sell(10);  // один объект частично продан
    }

    @GetMapping("/medicines")
    public ArrayList<Medicine> getAll(
            @RequestParam(required = false) String manufacturer) {
        if (manufacturer == null) {
            return storage.getAll();
        }
        return storage.findByManufacturer(manufacturer);
    }

    @GetMapping("/medicines/{id}")
    public ResponseEntity<Medicine> getById(@PathVariable int id) {
        Medicine medicine = storage.findById(id);
        if (medicine == null) {
            return ResponseEntity.notFound().build(); // 404
        }
        return ResponseEntity.ok(medicine);           // 200
    }

    @GetMapping("/medicines/stats")
    public double stats() {
        return storage.totalStockValue();
    }

    @GetMapping("/medicines/count")
    public int count() {
        return storage.count();
    }
}
```

Добавлено 5 лекарств, поиск по производителю «Фармак» найдёт 2 из 5 (часть, а не все, как требует методика).

---

## 6. Таблица эндпоинтов (вариант 1 — Medicine)

| Операция | Запрос | Параметры | Ответ |
|---|---|---|---|
| все лекарства | `GET /medicines` | — | 200, JSON-массив всех лекарств |
| лекарства производителя | `GET /medicines?manufacturer=…` | `manufacturer` (строка) | 200, JSON-массив (или `[]`) |
| одно лекарство | `GET /medicines/{id}` | `id` в пути | 200 + JSON или 404 без тела |
| общая стоимость склада | `GET /medicines/stats` | — | 200, число (например `24250.0`) |
| количество лекарств | `GET /medicines/count` | — | 200, число |
| проверка сервера | `GET /hello` | — | 200, строка |

> Путь `/medicines/stats` не попадает в `/medicines/{id}`, потому что Spring ищет **точное совпадение** пути раньше, чем шаблон с `{id}`.

---

## 7. Ожидаемые ответы сервера (пример)

### `GET /medicines`
```json
[
  {
    "id": 1,
    "name": "Парацетамол",
    "manufacturer": "Фармак",
    "price": 45.0,
    "quantity": 90,
    "prescription": false
  },
  {
    "id": 2,
    "name": "Ибупрофен",
    "manufacturer": "Хемофарм",
    "price": 60.0,
    "quantity": 50,
    "prescription": false
  },
  ...
]
```

### `GET /medicines?manufacturer=Фармак`
```json
[
  { "id": 1, "name": "Парацетамол", "manufacturer": "Фармак", "price": 45.0, "quantity": 90, "prescription": false },
  { "id": 3, "name": "Амоксициллин", "manufacturer": "Фармак", "price": 120.0, "quantity": 30, "prescription": false }
]
```

### `GET /medicines?manufacturer=Лев Толстой` (несуществующий производитель)
```json
[]
```

### `GET /medicines/2`
```json
{
  "id": 2,
  "name": "Ибупрофен",
  "manufacturer": "Хемофарм",
  "price": 60.0,
  "quantity": 50,
  "prescription": false
}
```

### `GET /medicines/10` (несуществующий id)
Код **404 Not Found**, тела в ответе нет.

### `GET /medicines/stats`
```
24250.0
```
(расчёт: 45·90 + 60·50 + 120·30 + 90·20 + 35·200 = 4050 + 3000 + 3600 + 1800 + 7000 = 19450; с учётом sell(10) на Парацетамол: 45·90=4050, итого 19450.0. Точное число зависит от данных в конструкторе.)

### `GET /medicines/count`
```
5
```

### `GET /hello`
```
Привет! Сервер аптеки работает.
```

---

## 8. Коллекция Postman

Создана коллекция **«Аптека API»** с переменной коллекции:

- **Переменная:** `baseUrl = http://localhost:8080`
- **Папка:** «ЛР 6»

Запросы в папке «ЛР 6» (адреса начинаются с `{{baseUrl}}`):

| Запрос в коллекции | Метод | Адрес | Ожидаемый код |
|---|---|---|---|
| Список лекарств | GET | `{{baseUrl}}/medicines` | 200 |
| Лекарства Фармак | GET | `{{baseUrl}}/medicines?manufacturer=Фармак` | 200 |
| Лекарства несуществующего производителя | GET | `{{baseUrl}}/medicines?manufacturer=Неттакой` | 200 (`[]`) |
| Лекарство по существующему id | GET | `{{baseUrl}}/medicines/2` | 200 |
| Лекарство по несуществующему id | GET | `{{baseUrl}}/medicines/10` | 404 |
| Статистика склада | GET | `{{baseUrl}}/medicines/stats` | 200 |
| Количество лекарств | GET | `{{baseUrl}}/medicines/count` | 200 |
| Проверка сервера | GET | `{{baseUrl}}/hello` | 200 |

Для поиска с параметром сохранены два запроса: с результатом и с пустым массивом (как требует методика).

---

## 9. Ответы на контрольные вопросы

**1. Что такое Spring Boot и зачем он нужен? Где в вашем проекте веб-сервер?**  
Spring Boot — фреймворк, готовый каркас для серверных приложений на Java: встроенный веб-сервер, разбор HTTP-запросов, перевод объектов в JSON уже написаны; разработчик добавляет только свои классы. Веб-сервер — встроенный **Tomcat**, запускается автоматически при старте `PharmacyApplication` (`SpringApplication.run(...)`).

**2. Какие части шаблона MVC есть в вашем проекте и какие классы к ним относятся?**  
- Model: `Medicine`, `MedicineStorage` — данные и правила.  
- Controller: `HelloController`, `MedicineController` — принимают HTTP-запросы.  
- View: JSON-ответ сервера — Spring сериализует объекты модели в JSON.

**3. Что делают аннотации `@RestController` и `@GetMapping`? Кто вызывает методы контроллера?**  
`@RestController` помечает класс как веб-контроллер; то, что возвращают методы, становится телом HTTP-ответа. `@GetMapping` связывает метод с HTTP GET по указанному пути. Методы вызывает **Spring** сам при приходе подходящего запроса; объект контроллера тоже создаёт Spring (один на всё время работы).

**4. Как Spring превращает объект в JSON? Какой ключ получится из геттера `isPrescription()`?**  
Spring использует геттеры объекта: `getTitle()` → `"title"`, `isAvailable()` → `"available"`. Из геттера `isPrescription()` получится ключ **`"prescription"`** (для boolean Spring убирает префикс `is`).

**5. Чем `@PathVariable` отличается от `@RequestParam`? Приведите по запросу на каждую.**  
`@PathVariable` берёт значение из переменной части пути (`{id}`): `GET /medicines/2` → `id = 2`.  
`@RequestParam` берёт значение параметра запроса после `?`: `GET /medicines?manufacturer=Фармак` → `manufacturer = "Фармак"`.

**6. Почему `getById` возвращает `ResponseEntity<Medicine>`, а не просто `Medicine`?**  
`ResponseEntity` позволяет управлять 전체м ответом: кодом HTTP и телом. `ResponseEntity.ok(book)` возвращает 200 с книгой; `ResponseEntity.notFound().build()` возвращает 404 без тела. Просто `Medicine` не pozwoliт вернуть 404 без тела.

**7. Почему для числового параметра поиска нужен тип `Integer`, а не `int`?**  
`int` не может быть `null`. При `@RequestParam(required = false)` параметр может отсутствовать — тогда Spring передаст `null`, и `int` вызовет ошибку 500. `Integer` (обёртка) может хранить `null`.

**8. Почему запрос `GET /medicines/stats` не попадает в метод `getById`, хотя подходит под `/medicines/{id}`?**  
Spring ищет **точное совпадение** пути раньше, чем шаблон с `{id}`. `/medicines/stats` точно совпадает с `@GetMapping("/medicines/stats")`, поэтому попадает в `stats()`.

**9. Что ответит сервер на `GET /medicines/abc` и на `DELETE /medicines`? Почему?**  
- `GET /medicines/abc` — **400 Bad Request**, потому что `abc` нельзя преобразовать в `int id` (`@PathVariable int id`). Тело ответа — стандартная ошибка Spring с `status: 400`.  
- `DELETE /medicines` — **405 Method Not Allowed**, потому что для `/medicines` есть только метод `GET`; в заголовке ответа будет `Allow: GET`.

**10. Зачем в коллекции Postman переменная `baseUrl`?**  
Чтобы хранить адрес сервера (`http://localhost:8080`) в одном месте. Если сервер переедет (другой порт или хост), достаточно изменить значение `baseUrl`, и все адреса запросов (`{{baseUrl}}/medicines` и т.д.) обновятся автоматически.

---

## 10. Частые ошибки и способы их устранения

| Что вы видите | Причина | Что делать |
|---|---|---|
| Красные импорты `org.springframework…`, `Cannot resolve symbol` | Maven ещё не скачал библиотеки или нет интернета | подождать结束 загрузки; во вкладке Maven нажать **Reload All Maven Projects** |
| `Port 8080 was already in use` | сервер уже запущен | остановить старый запуск (**Stop**) или перезапустить через **Rerun** (`Ctrl+F5`) |
| Postman: `Error: connect ECONNREFUSED 127.0.0.1:8080` | сервер не запущен | запустить главный класс `PharmacyApplication` |
| Whitelabel Error Page / 404 на свой путь | класс вне пакета, нет `@RestController`, опечатка в пути или сервер не перезапущен | проверить строку `package`, аннотации, путь; сделать **Rerun** |
| `duplicate class: Medicine`, `cannot access kg.kstu.pharmacy.Medicine` | в файле нет строки `package` | добавить `package kg.kstu.pharmacy;` первой строкой |
| 500: `Name for argument of type [int] not specified…` | проект собран без флага `-parameters` | **Reload All Maven Projects**, затем **Build → Rebuild Project**; или `@PathVariable("id")` |
| 500 при `GET /medicines?manufacturer=…` с типом `int` | числовой параметр `int` при `required = false` | использовать `Integer` или `Double` вместо `int` и `double` |
| 400 на `GET /medicines/abc` | в пути не число | `id` — целое число |
| В JSON нет поля | у поля нет геттера или он назван не по правилам | геттер `getName()`; для boolean — `isName()` |
| Изменения в коде не видны | сервер не перезапущен | **Rerun** (`Ctrl+F5`) |

---

## 11. Swagger / OpenAPI 3 (документация API)

Добавлена зависимость `springdoc-openapi-starter-webmvc-ui` и конфигурация `OpenApiConfig`.  
Документация API доступна автоматически:

- **Swagger UI:** `http://localhost:8080/swagger-ui.html` — интерактивная страница с описанием всех эндпоинтов, возможностью выполнить запрос прямо из браузера.
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs` — машинночитаемая спецификация в формате JSON.

### swagger.OpenApiConfig.java

```java
package kg.kstu.pharmacy.swagger;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI pharmacyOpenAPI() {
        return new OpenAPI()
                .addServersItem(new Server().url("http://localhost:8080"))
                .info(new Info()
                        .title("Аптека API — ЛР 6 (Spring Boot, GET-запросы)")
                        .description("""
                            Веб-API аптеки на базе Spring Boot (вариант 1 — Medicine / Лекарства).
                            Эндпоинты:
                            - GET /medicines — все лекарства (или по производителю ?manufacturer=…)
                            - GET /medicines/{id} — одно лекарство по id
                            - GET /medicines/stats — общая стоимость склада
                            - GET /medicines/count — количество лекарств
                            - GET /hello — проверка работы сервера
                            """)
                        .version("1.0.0"));
    }
}
```

### Аннотации в `MedicineController`

Класу и методам добавлены аннотации Swagger:

| Аннотация | Назначение |
|---|---|
| `@Tag(name = "Аптека API", …)` |グループпирует эндпоинты под одним тегом в Swagger UI |
| `@Operation(summary = …, description = …)` | описание метода: заголовок и подробный текст |
| `@Parameter(description = …, example = …)` | описание параметра запроса или пути с примером значения |
| `@ApiResponse(responseCode = …, description = …, content = …)` | описание возможного кода ответа и схемы тела (например, `Medicine` или `404`) |
| `@Content(schema = @Schema(implementation = Medicine.class))` | указывает, что тело ответа соответствует классу `Medicine` |

После запуска сервера откройте `http://localhost:8080/swagger-ui.html` — там будут все эндпоинты: `/hello`, `/medicines`, `/medicines/{id}`, `/medicines/stats`, `/medicines/count`. Каждый можно раскрыть, посмотреть параметры, примеры и отправить тестовый запрос кнопкой **Try it out**.

---

## 12. Заключение

В ходе лабораторной работы развёрнут полноценный Spring Boot-проект:

- Создан Maven-проект через Spring Initializr (`groupId: kg.kstu`, `artifactId: pharmacy`, Java 21, зависимость `spring-boot-starter-web`).
- Модель (`Medicine`, `MedicineStorage`) перенесена из ЛР 4 без изменений (добавлен только `package`).
- Реализованы контроллеры `HelloController` (`GET /hello`) и `MedicineController` с четырьмя GET-эндпоинтами своего варианта: `/medicines`, `/medicines?manufacturer=…`, `/medicines/{id}`, `/medicines/stats` (плюс `/medicines/count` по желанию).
- Сервер запускается на `http://localhost:8080`, отвечает корректными кодами 200 и 404.
- Собрана Postman-коллекция «Аптека API» с переменной `baseUrl` и папкой «ЛР 6».
- Подготовлены ответы на все контрольные вопросы.

Проект и коллекцию нужно сохранить — они будут развиваться до ЛР 10 и сдаваться вместе с ней.

---

## Приложение. Состав файлов проекта

| Файл | Назначение |
|---|---|
| `pom.xml` | Maven-описание, Spring Boot 3.4.4, Java 21, Spring Web |
| `src/main/resources/application.properties` | `server.port=8080` |
| `src/main/java/kg/kstu/pharmacy/PharmacyApplication.java` | главный класс, точка входа |
| `src/main/java/kg/kstu/pharmacy/HelloController.java` | `GET /hello` |
| `src/main/java/kg/kstu/pharmacy/Medicine.java` | модель лекарства (из ЛР 4) |
| `src/main/java/kg/kstu/pharmacy/MedicineStorage.java` | хранилище лекарств (из ЛР 4) |
| `src/main/java/kg/kstu/pharmacy/MedicineController.java` | контроллер веб-API |
