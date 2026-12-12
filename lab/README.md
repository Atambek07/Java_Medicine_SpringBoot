# Папка `lab/` — лабораторные работы

## Структура

```
lab/
├── README.md              # этот файл
├── src/                   # исходный код Java (ЛР 2–4)
│   ├── Main.java
│   ├── Medicine.java      # сущность «Лекарство» (вариант 1)
│   ├── MedicineStorage.java
│   ├── MedicineTest.java
│   ├── MedicineStorageTest.java
│   └── Test_Class.java
├── out/                   # скомпилированные .class
├── docs/                  # документация ЛР 4 (UML, javadoc)
├── lr5/                   # Лабораторная работа № 5 — HTTP, JSON, Postman
│   ├── README.md
│   ├── collection/        # Postman-коллекция (.json)
│   ├── report/            # отчёт (.md)
│   ├── screenshots/       # скриншоты ответов Postman (к сдаче)
│   └── _methodology/      # методичка (.docx)
├── lr6/                   # Лабораторные работы № 6 и № 7 — Spring Boot
│   ├── README.md
│   ├── pom.xml
│   ├── src/main/java/kg/kstu/pharmacy/   # PharmacyApplication, HelloController, Medicine, MedicineStorage,
│   │                                      # MedicineRequest, MedicineController, swagger/OpenApiConfig
│   ├── src/main/resources/application.properties
│   ├── report/
│   │   ├── Отчёт_ЛР6_Spring_Boot_GET.md
│   │   └── Отчёт_ЛР7_POST_PUT_DELETE.md
│   └── screenshots/       # скриншоты Postman / Swagger UI
└── lr8/                   # Лабораторная работа № 8 — модель: сервис и правила
    ├── README.md
    ├── pom.xml
    ├── src/main/java/kg/kstu/pharmacy/   # + MedicineService (@Service), обновлён MedicineController
    ├── src/main/resources/application.properties
    ├── report/            # Отчёт_ЛР8_Сервис_и_правила_модели.md
    ├── docs/              # ПОЛНАЯ_ДОКУМЕНТАЦИЯ_ЛР8.md
    ├── collection/        # Postman_Collection_LR8_Apteka.json
    ├── scripts/           # smoke_test.sh
    └── screenshots/       # скриншоты для защиты
├── lr9/                   # Лабораторная работа № 9 — представление: DTO и сообщения об ошибках
│   ├── README.md
│   ├── src/main/java/kg/kstu/pharmacy/   # + MedicineShort, MedicineDetails, MedicineStats,
│   │                                      #   ErrorResponse, ApiErrorHandler; check() вместо isValid()
│   ├── report/            # отчёт с ответами на контрольные вопросы
│   ├── collection/        # Postman: папки «ЛР 6»–«ЛР 9», 34 запроса с тестами
│   └── scripts/           # run_collection.py, smoke_test.sh
├── lr10/                  # Лабораторная работа № 10 — вторая сущность Pharmacy и связь. ИТОГОВЫЙ ПРОЕКТ
│   ├── README.md
│   ├── src/main/java/kg/kstu/pharmacy/   # + Pharmacy, PharmacyService, PharmacyController, pharmacyId
│   ├── src/test/java/...  # 8 тестов MockMvc по всем ЛР 6–10
│   ├── report/            # чек-лист сдачи, MVC, путь запроса, ответы на вопросы
│   ├── collection/        # Postman: папки «ЛР 6»–«ЛР 10», 50 запросов с тестами
│   └── scripts/           # run_collection.py
└── frontend/              # веб-интерфейс к ЛР 10 (React 19 + Vite + TypeScript)
    ├── README.md
    └── src/               # компоненты, API-клиент, хук состояния, стили
```

## Готово сейчас

- **ЛР 5** собрана полностью: коллекция Postman + полный отчёт (см. `lab/lr5/README.md`).
- **ЛР 6** собрана: Spring Boot-проект, GET-эндпоинты, Swagger.
- **ЛР 7** собрана: добавлены `MedicineRequest` (record), `POST /medicines` (201 + Location), `PUT /medicines/{id}` (200/404), `DELETE /medicines/{id}` (204/404), Swagger-аннотации, полный отчёт.
- **ЛР 8** собрана: `MedicineService` (`@Service`), внедрение зависимости в контроллер, коды 400 на неверные POST/PUT, действие `POST /medicines/{id}/sell?count=…`, папка Postman «ЛР 8», отчёт и полная документация.
- **ЛР 9** собрана: краткие ответы `MedicineShort` в списках, подробные `MedicineDetails` с `totalValue`, все 400/404 как `{"error": "…"}`, статистика объектом, папка Postman «ЛР 9», отчёт.
- **ЛР 10** собрана: аптеки `Pharmacy`, связь `pharmacyId`, запрос связи `GET /pharmacies/{id}/medicines`, DELETE аптеки (доп.), тесты, коллекция «ЛР 6»–«ЛР 10», отчёт для сдачи.
- **Фронтенд** переписан под ЛР 10: аптеки, этикетка лекарства, продажа, палитра команд `Ctrl+K`, автообновление.
- **Релиз**: `npm run build:release` во `frontend` + `mvn package` в `lr10` → один `pharmacy-1.0.0.jar`, сайт со всем функционалом на `http://localhost:8080/`.

## Переход между лабами

ЛР 5 → проверка учебного сервера через Postman.  
ЛР 6 → свой Spring Boot-сервер на `http://localhost:8080`, только GET.  
ЛР 7 → тот же сервер, добавляются POST/PUT/DELETE.  
ЛР 8 → сервис `@Service` и правила модели.  
ЛР 9 → DTO: краткие и подробные ответы, сообщения об ошибках.  
ЛР 10 → вторая сущность и связь; сдаётся весь проект ЛР 6–10 (`lab/lr10`).
