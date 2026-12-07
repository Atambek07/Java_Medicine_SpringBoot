# Аптека: веб-API на Spring Boot и веб-интерфейс (Java, ЛР 5–10)

[![CI](https://github.com/Atambek07/Java_Medicine_SpringBoot/actions/workflows/ci.yml/badge.svg)](https://github.com/Atambek07/Java_Medicine_SpringBoot/actions/workflows/ci.yml)

Лабораторные работы по дисциплине **«Проектирование ПО на основе структурного шаблона (PCMEF)»**,
КГТУ им. И. Раззакова, направление 710400 «Программная инженерия».
**Вариант 1 — Medicine (лекарства).** Вторая сущность (ЛР 10) — **Pharmacy (аптека)**.

Проект вырос по цепочке: HTTP и Postman (ЛР 5) → свой Spring Boot-сервер (ЛР 6–7) →
сервис и правила модели (ЛР 8) → представление на DTO (ЛР 9) → вторая сущность
и связь «один ко многим» (ЛР 10). Поверх итогового API сделан веб-интерфейс.

![Веб-интерфейс: склад сети аптек](docs/img/desktop.png)

---

## Содержание

- [Быстрый старт](#быстрый-старт)
- [Что где лежит](#что-где-лежит)
- [Лабораторные работы](#лабораторные-работы)
- [Архитектура](#архитектура)
- [Справочник API](#справочник-api)
- [Веб-интерфейс](#веб-интерфейс)
- [Проверка и автоматизация](#проверка-и-автоматизация)
- [Сдача ЛР 10](#сдача-лр-10)
- [Частые проблемы](#частые-проблемы)

---

## Быстрый старт

Нужны **JDK 17+**, **Maven 3.8+**, **Node.js 20+** и Python 3 (только для скрипта проверки).

Всё одной командой — сервер ЛР 10 и интерфейс:

```bash
./run.sh
```

| Что | Адрес |
|---|---|
| Веб-интерфейс | http://localhost:5173 |
| API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |

Если порт 8080 занят: `PORT=8081 ./run.sh`.

То же вручную, в двух терминалах:

```bash
cd lab/lr10 && mvn spring-boot:run
```

```bash
cd lab/frontend && npm ci && npm run dev
```

В IntelliJ IDEA: открыть папку `lab/lr10` (виден `pom.xml`) и запустить `PharmacyApplication`.

---

## Что где лежит

```
.
├── README.md                     этот файл
├── run.sh                        запуск сервера ЛР 10 и интерфейса одной командой
├── .github/workflows/ci.yml      автопроверка на GitHub: тесты, коллекции Postman, сборка фронта
├── docs/img/                     скриншоты интерфейса
├── Методичка_ЛР_6…10*.docx       методички
└── lab/
    ├── README.md                 обзор всех лабораторных
    ├── src/, docs/               ЛР 2–4: консольная версия, UML, javadoc
    ├── lr5/                      ЛР 5: HTTP, JSON, Postman (учебный сервер)
    ├── lr6/                      ЛР 6–7: Spring Boot, GET, POST/PUT/DELETE
    ├── lr8/                      ЛР 8: сервис MedicineService, правила, действие sell
    ├── lr9/                      ЛР 9: DTO и сообщения об ошибках
    ├── lr10/                     ЛР 10: аптеки и связь — ИТОГОВЫЙ ПРОЕКТ
    └── frontend/                 веб-интерфейс (React 19 + Vite + TypeScript)
```

Каждая лабораторная лежит в своей папке и не меняет предыдущие: ЛР 9 начата
с копии ЛР 8, ЛР 10 — с копии ЛР 9. Так на защите можно показать любой этап.

---

## Лабораторные работы

| ЛР | Тема | Папка | Главное | Документы |
|---|---|---|---|---|
| 5 | HTTP, JSON, Postman | `lab/lr5` | запросы к учебному серверу | [README](lab/lr5/README.md) |
| 6 | Spring Boot и первые GET | `lab/lr6` | `GET /medicines`, поиск, `stats`, `count` | [README](lab/lr6/README.md) |
| 7 | POST, PUT, DELETE | `lab/lr6` | `MedicineRequest`, 201 + `Location`, 204, 404 | [README](lab/lr6/README.md) |
| 8 | Сервис и правила модели | `lab/lr8` | `@Service`, внедрение в конструктор, 400, `sell` | [README](lab/lr8/README.md) |
| 9 | Представление: DTO и ошибки | `lab/lr9` | `MedicineShort`, `MedicineDetails`, `{"error": "…"}` | [README](lab/lr9/README.md), [отчёт](lab/lr9/report/Отчёт_ЛР9_DTO_и_сообщения_об_ошибках.md) |
| 10 | Вторая сущность и связь, сдача | `lab/lr10` | `Pharmacy`, `pharmacyId`, `/pharmacies/{id}/medicines` | [README](lab/lr10/README.md), [отчёт](lab/lr10/report/Отчёт_ЛР10_Вторая_сущность_и_сдача_проекта.md) |
| — | Веб-интерфейс | `lab/frontend` | склад, аптеки, продажа, `Ctrl+K` | [README](lab/frontend/README.md) |

### ЛР 9 — что изменилось

- Списки отдают **краткий ответ** `{id, name, price}` (`MedicineShort.fromList`).
- Один объект, ответы на POST, PUT и `sell` — **подробный ответ** со всеми полями
  и `totalValue` — результатом метода-расчёта `Medicine.totalValue()` из ЛР 2.
- `isValid()` заменён на `check()`: он возвращает текст первого нарушенного правила.
- Все ошибки 400 и 404 приходят как `{"error": "…"}` на русском. Для ошибок, которые
  Spring находит сам (нет параметра `count`, неверный JSON, буквы вместо id), добавлен
  `ApiErrorHandler`.
- Статистика — объект `{"totalStockValue": 19450.0}` (дополнительное задание).

### ЛР 10 — что изменилось

- Новый класс модели `Pharmacy` (`name`, `address`, оба не пустые), записи
  `PharmacyRequest`, `PharmacyResponse`, сервис `PharmacyService`, контроллер `PharmacyController`.
- У лекарства поле связи `pharmacyId`; в подробном ответе — `pharmacyId` и `pharmacy` (название).
- `MedicineService` получает `PharmacyService` в конструкторе и в `check()` проверяет,
  что аптека существует. Зависимость идёт в одну сторону, цикла нет.
- Запрос связи `GET /pharmacies/{id}/medicines`: 404, если аптеки нет, иначе краткие ответы
  (пустой массив для аптеки без лекарств).
- Дополнительно: `DELETE /pharmacies/{id}` — 400, если в аптеке есть лекарства, иначе 204.

---

## Архитектура

### Части MVC

```mermaid
flowchart LR
    Client["Postman / браузер / веб-интерфейс"] -->|HTTP + JSON| C
    subgraph C [Controller]
        MC[MedicineController]
        PC[PharmacyController]
        EH[ApiErrorHandler]
    end
    subgraph M [Model]
        MS[MedicineService] --> ST[MedicineStorage]
        MS --> PS[PharmacyService]
        ST --> Med[Medicine]
        PS --> Ph[Pharmacy]
    end
    subgraph V [View: DTO]
        MSh[MedicineShort]
        MD[MedicineDetails]
        PR[PharmacyResponse]
        ER[ErrorResponse]
    end
    MC --> MS
    PC --> PS
    PC --> MS
    MC --> V
    PC --> V
```

| Часть | Классы | Отвечает за |
|---|---|---|
| **Model** | `Medicine`, `Pharmacy`, `MedicineStorage`, `MedicineService`, `PharmacyService` | данные, начальные значения, правила |
| **View** | `MedicineShort`, `MedicineDetails`, `MedicineStats`, `PharmacyResponse`, `ErrorResponse`; входящие `MedicineRequest`, `PharmacyRequest` | что именно видит клиент |
| **Controller** | `MedicineController`, `PharmacyController`, `HelloController`, `ApiErrorHandler` | HTTP: путь, параметры, код ответа |

Сервисы не знают про HTTP: в них нет `ResponseEntity` и кодов ответа.
Контроллеры не знают, где лежат данные: они только вызывают сервисы.

### Модель данных

```mermaid
classDiagram
    class Pharmacy {
        int id
        String name
        String address
    }
    class Medicine {
        int id
        String name
        String manufacturer
        double price
        int quantity
        boolean prescription
        int pharmacyId
        sell(int count) boolean
        totalValue() double
    }
    Pharmacy "1" <-- "0..*" Medicine : pharmacyId
```

Связь хранится только в лекарстве. Лекарства аптеки находятся поиском
`MedicineStorage.findByPharmacy(id)`.

### Путь запроса `POST /medicines`

```mermaid
sequenceDiagram
    participant P as Postman
    participant C as MedicineController
    participant S as MedicineService
    participant F as PharmacyService
    participant St as MedicineStorage
    P->>C: POST /medicines {name, …, pharmacyId}
    C->>S: check(request)
    S->>F: findById(pharmacyId)
    alt правило нарушено
        S-->>C: "Аптека с id 9 не найдена"
        C-->>P: 400 {"error": "…"}
    else всё верно
        C->>S: create(request)
        S->>St: add(medicine) — выдаёт id
        C-->>P: 201, Location: /medicines/6, MedicineDetails
    end
```

### Начальные данные

| id | Лекарство | Производитель | Цена | Остаток | Аптека |
|---|---|---|---|---|---|
| 1 | Парацетамол | Фармак | 45 | 90 (100, продано 10) | 1 Неман |
| 2 | Ибупрофен | Хемофарм | 60 | 50 | 1 Неман |
| 3 | Амоксициллин | Фармак | 120 | 30 | 1 Неман |
| 4 | Нурофен | Рекитт Бенкейзер | 90 | 20 | 2 Бишкек Фарм |
| 5 | Аспирин | Байер | 35 | 200 | 2 Бишкек Фарм |

Аптека 3 «Ночная аптека» без лекарств. Стоимость склада на свежем сервере — **19 450 сом**.
Данные хранятся в памяти: после перезапуска сервера всё возвращается к этой таблице.

---

## Справочник API

Базовый адрес `http://localhost:8080`. Подробно с примерами — в Swagger UI.

### Лекарства

| Метод | Путь | Тело / параметры | Успех | Ошибки |
|---|---|---|---|---|
| GET | `/hello` | — | 200, строка | — |
| GET | `/medicines` | `?manufacturer=Фармак` (необязательно) | 200, `MedicineShort[]` | — |
| GET | `/medicines/{id}` | — | 200, `MedicineDetails` | 404 |
| GET | `/medicines/stats` | — | 200, `{"totalStockValue": 19450.0}` | — |
| GET | `/medicines/count` | — | 200, `5` | — |
| POST | `/medicines` | `MedicineRequest` | 201 + `Location`, `MedicineDetails` | 400 |
| PUT | `/medicines/{id}` | `MedicineRequest` | 200, `MedicineDetails` | 404, затем 400 |
| DELETE | `/medicines/{id}` | — | 204 | 404 |
| POST | `/medicines/{id}/sell` | `?count=3` | 200, `MedicineDetails` | 404, затем 400 |

### Аптеки (ЛР 10)

| Метод | Путь | Тело | Успех | Ошибки |
|---|---|---|---|---|
| GET | `/pharmacies` | — | 200, `PharmacyResponse[]` | — |
| GET | `/pharmacies/{id}` | — | 200, `PharmacyResponse` | 404 |
| POST | `/pharmacies` | `{"name": "…", "address": "…"}` | 201 + `Location` | 400 |
| GET | `/pharmacies/{id}/medicines` | — | 200, `MedicineShort[]` | 404 |
| DELETE | `/pharmacies/{id}` | — | 204 | 404; 400, если в аптеке есть лекарства |

### Форматы

```jsonc
// MedicineRequest — тело POST и PUT /medicines
{"name": "Цитрамон", "manufacturer": "Фармстандарт", "price": 25.0, "quantity": 40, "pharmacyId": 1}

// MedicineShort — элемент списка
{"id": 1, "name": "Парацетамол", "price": 45.0}

// MedicineDetails — один объект
{
  "id": 2, "name": "Ибупрофен", "manufacturer": "Хемофарм",
  "price": 60.0, "quantity": 50, "prescription": false,
  "totalValue": 3000.0, "pharmacyId": 1, "pharmacy": "Неман"
}

// PharmacyResponse
{"id": 1, "name": "Неман", "address": "Бишкек, пр. Чуй, 120"}

// ErrorResponse — любая ошибка 400 и 404
{"error": "Аптека с id 9 не найдена"}
```

### Тексты ошибок

| Ситуация | Код | `error` |
|---|---|---|
| нет лекарства | 404 | `Лекарство с id 10 не найдено` |
| нет аптеки | 404 | `Аптека с id 9 не найдена` |
| пустое название / производитель | 400 | `Название не может быть пустым` / `Производитель не может быть пустым` |
| отрицательные цена / количество | 400 | `Цена не может быть отрицательной` / `Количество не может быть отрицательным` |
| несуществующая аптека в теле лекарства | 400 | `Аптека с id 9 не найдена` |
| нет `pharmacyId` в теле | 400 | `Аптека с id 0 не найдена` |
| пустое название / адрес аптеки | 400 | `Название аптеки не может быть пустым` / `Адрес аптеки не может быть пустым` |
| продажа `count <= 0` | 400 | `Количество упаковок для продажи должно быть больше нуля` |
| не хватает упаковок | 400 | `Лекарства не хватает: на складе 20 уп., запрошено 500` |
| удаление аптеки с лекарствами | 400 | `Нельзя удалить аптеку с id 1: в ней лекарств — 3` |
| нет параметра / буквы вместо числа / неверный JSON | 400 | `Не передан параметр count` / `Параметр id должен быть числом` / `Тело запроса отсутствует или содержит неверный JSON` |
| неизвестный адрес | 404 | `Адрес /nope не найден` |

Порядок проверок везде одинаковый: сначала «есть ли объект» (404), потом «верны ли данные» (400).

---

## Веб-интерфейс

`lab/frontend` — интерфейс склада для провизора, который работает только через API ЛР 10.

| Десктоп | Телефон |
|---|---|
| ![](docs/img/desktop.png) | ![](docs/img/mobile.png) |

- Слева аптеки с числом лекарств: выбор аптеки вызывает запрос связи ЛР 10.
- Сверху стоимость склада, число наименований и упаковок, позиции на исходе.
- Таблица с сортировкой по любой колонке и полосой остатка: янтарная, когда меньше 25 упаковок.
- Справа подробная карточка в виде аптечной этикетки (`totalValue`, аптека).
  Её адрес (`#m4`) можно отправить ссылкой.
- Продажа с суммой к оплате, добавление, изменение и удаление лекарств и аптек.
  Ошибки показываются текстом сервера.
- Автообновление раз в 15 с, пока вкладка открыта. Индикатор связи с API в шапке.
- Палитра команд `Ctrl+K` и клавиши `/` `J` `K` `S` `E` `N` `P` `R`, в том числе в русской раскладке.
- Выгрузка таблицы в CSV для Excel.

Подробности — в [README интерфейса](lab/frontend/README.md).

---

## Проверка и автоматизация

| Проверка | Команда | Результат |
|---|---|---|
| Тесты JUnit 5 + MockMvc по всем ЛР 6–10 | `cd lab/lr10 && mvn test` | 8 тестов |
| Вся коллекция Postman на живом сервере ЛР 10 | `cd lab/lr10 && python3 scripts/run_collection.py` | 50/50 PASS |
| То же для ЛР 9 | `cd lab/lr9 && python3 scripts/run_collection.py` | 34/34 PASS |
| Типы и сборка интерфейса | `cd lab/frontend && npm run build` | без ошибок |
| Всё вместе на GitHub | `.github/workflows/ci.yml` | значок CI вверху |

Скрипт `run_collection.py` выполняет запросы коллекции по порядку, как Collection
Runner в Postman. Он сверяет коды и тексты ошибок и подставляет `newId` и `pharmacyId`
из ответов. Сервер для него должен быть только что запущен.

### Postman

1. Import → `lab/lr10/collection/Postman_Collection_LR10_Apteka.json`.
2. Переменная коллекции `baseUrl` = `http://localhost:8080`.
3. Run collection: папки «ЛР 6»–«ЛР 10», в каждом запросе есть тесты (вкладка *Tests*).

---

## Сдача ЛР 10

Чек-лист раздела 4 методички. Каждый пункт покрыт папкой коллекции и автотестом.

| ЛР | Что показать | Папка Postman |
|---|---|---|
| 6 | список, один объект, поиск, подсчёт; 404 для несуществующего id | «ЛР 6 — GET» |
| 7 | 201 + `Location`, 200, 204, 404 | «ЛР 7 — POST/PUT/DELETE» |
| 8 | 400 на неверные данные; `sell`: 200, 400, 404 | «ЛР 8 — сервис и правила» |
| 9 | краткие и подробные ответы, `totalValue`, `{"error": "…"}` | «ЛР 9 — DTO и сообщения об ошибках» |
| 10 | аптеки, запрос связи, 400 для несуществующей аптеки | «ЛР 10 — аптеки и связь» |

Ответы на контрольные вопросы, таблица «запрос → метод контроллера → метод сервиса»
и путь запроса POST — в [отчёте ЛР 10](lab/lr10/report/Отчёт_ЛР10_Вторая_сущность_и_сдача_проекта.md).

---

## Частые проблемы

| Что видно | Причина | Что делать |
|---|---|---|
| `Port 8080 was already in use` | запущен другой сервер | остановить его или `PORT=8081 ./run.sh` |
| В интерфейсе «API не отвечает» | сервер не запущен или на другом порту | `cd lab/lr10 && mvn spring-boot:run`; для другого порта — `API_TARGET=… npm run dev` |
| Старые POST/PUT отвечают 400 «Аптека с id 0 не найдена» | в теле нет `pharmacyId` (с ЛР 10 поле обязательно) | добавить `"pharmacyId": 1` |
| Коллекция Postman падает на середине | сервер не свежий: данные уже изменены | перезапустить сервер и запустить коллекцию сначала |
| После перезапуска пропали добавленные данные | хранение в памяти | так задумано в ЛР 6–10; для сохранения нужна база данных |

---

## Технологии

Java 17 · Spring Boot 3.4.4 · springdoc-openapi 2.7 · JUnit 5 + MockMvc ·
React 19 · TypeScript 5.8 · Vite 6 · GitHub Actions.

## Автор

Абдисаламов Атамбек
