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
├── frontend/              # Лабораторная работа № 8 — независимый фронтенд (React 19 + Vite + TypeScript)
    ├── README.md
    ├── docs/FRONTEND_GUIDE.md
    ├── screenshots/README.md
    └── src/               # компоненты, API-клиент, хуки, стили
```

## Готово сейчас

- **ЛР 5** собрана полностью: коллекция Postman + полный отчёт (см. `lab/lr5/README.md`).
- **ЛР 6** собрана: Spring Boot-проект, GET-эндпоинты, Swagger.
- **ЛР 7** собрана: добавлены `MedicineRequest` (record), `POST /medicines` (201 + Location), `PUT /medicines/{id}` (200/404), `DELETE /medicines/{id}` (204/404), Swagger-аннотации, полный отчёт.
- **ЛР 8** собрана: `MedicineService` (`@Service`), внедрение зависимости в контроллер, коды 400 на неверные POST/PUT, действие `POST /medicines/{id}/sell?count=…`, папка Postman «ЛР 8», отчёт и полная документация.

## Переход между лабами

ЛР 5 → проверка учебного сервера через Postman.  
ЛР 6 → свой Spring Boot-сервер на `http://localhost:8080`, только GET.  
ЛР 7 → тот же сервер, добавляются POST/PUT/DELETE.  
ЛР 8+ → продолжение развития одного сервера и одной коллекции Postman до ЛР 10.
