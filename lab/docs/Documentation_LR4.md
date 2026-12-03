# Лабораторная работа № 4 — «Списки объектов» (вариант № 1)

**Тема:** работа со списками объектов, инкапсуляция коллекций, слоистая архитектура (Entity / Repository / UI).
**Стек:** Java (JDK 21+, проверена совместимость с JDK 17), JUnit 5.
**Проект:** консольное приложение «Аптечный склад — Лекарства».
**Задел на будущее:** код написан так, чтобы на 6–7 неделях стать основой веб-API на Spring Boot.

---

## Оглавление

1. [Архитектура проекта](#1-архитектура-проекта)
2. [Структура файлов](#2-структура-файлов)
3. [Сущность Medicine (Entity)](#3-сущность-medicine-entity)
4. [Хранилище MedicineStorage (Repository)](#4-хранилище-medicinestorage-repository)
5. [Консольное меню Main (UI)](#5-консольное-меню-main-ui)
6. [Прикладные методы варианта № 1](#6-прикладные-методы-варианта-1)
7. [Валидация данных](#7-валиадция-данных)
8. [Инструкция по сборке и запуску](#8-инструкция-по-сборке-и-запуску)
9. [Тестирование (JUnit 5)](#9-тестирование-junit-5)
10. [UML-диаграмма классов](#10-uml-диаграмма-классов)
11. [Генерация Javadoc](#11-генерация-javadoc)
12. [Миграция в Spring Boot (план)](#12-миграция-в-spring-boot-план)

---

## 1. Архитектура проекта

Проект построен по классической трёхслойной схеме с **полным разделением
бизнес-логики и ввода-вывода**:

```
┌───────────────────────────────────────────────┐
│  UI-слой:      Main (Scanner, System.out)     │  ← только ввод-вывод
├───────────────────────────────────────────────┤
│  Repository:   MedicineStorage                │  ← бизнес-логика списков
├───────────────────────────────────────────────┤
│  Entity-слой:  Medicine                       │  ← модель данных
└───────────────────────────────────────────────┘
```

Ключевые принципы:

| Принцип | Как реализован |
|---|---|
| **Отвязка логики от I/O** | `Medicine` и `MedicineStorage` не используют ни `Scanner`, ни `System.out` — только `Main` печатает и читает |
| **Инкапсуляция коллекции** | `ArrayList<Medicine>` объявлен `private`; наружу отдаётся копия списка |
| **Уникальные идентификаторы** | id назначает только хранилище (счётчик `nextId`), сеттер `setId()` оставлен без проверок намеренно |
| **Валидация в Entity** | Сеттеры возвращают `boolean` и отклоняют недопустимые значения, не выбрасывая исключений |
| **Готовность к API** | Методы хранилища станут телами методов Spring-сервиса/репозитория; `Main` заменится контроллером REST |

---

## 2. Структура файлов

```
LAB2/
├── src/
│   ├── Medicine.java              # Entity — сущность «Лекарство»
│   ├── MedicineStorage.java       # Repository — хранилище со списком объектов
│   ├── Main.java                  # UI — интерактивное консольное меню
│   ├── MedicineStorageTest.java   # Юнит-тесты (JUnit 5) для хранилища
│   ├── MedicineTest.java          # Тесты ЛР № 3 для сущности (сохранены)
│   └── Test_Class.java            # Вспомогательный класс из ЛР № 3
├── docs/
│   ├── Documentation_LR4.md       # Этот документ
│   └── javadoc/                   # Сгенерированная HTML-документация
└── out/                           # Скомпилированные .class-файлы
```

---

## 3. Сущность Medicine (Entity)

Класс описывает лекарство на аптечном складе.

### Поля

| Поле | Тип | Описание |
|---|---|---|
| `id` | `int` | Уникальный идентификатор. Выдаётся хранилищем при добавлении. Сеттер без проверок — уникальность гарантирует `MedicineStorage` |
| `name` | `String` | Название. Пустое значение заменяется на `"не указано"` |
| `manufacturer` | `String` | Производитель. Пустое значение заменяется на `"не указано"` |
| `price` | `double` | Цена упаковки, сом. Значения `< 0` отклоняются (остаётся `0`) |
| `quantity` | `int` | Количество упаковок на складе. Значения `< 0` отклоняются (остаётся `0`) |
| `prescription` | `boolean` | Отпускается ли по рецепту (по умолчанию `false`) |

### Конструкторы

```java
Medicine(String name, String manufacturer, double price, int quantity)          // без id (id = 0)
Medicine(int id, String name, String manufacturer, double price, int quantity)  // с явным id (используется хранилищем)
```

Оба конструктора пропускают значения через валидирующие сеттеры: при
недопустимых данных поля принимают значения по умолчанию (`"не указано"`, `0`).

### Публичный API

| Сигнатура | Возврат | Действие |
|---|---|---|
| `getId()` / `setId(int)` | `int` / `void` | Чтение/запись идентификатора (без проверок) |
| `getName()` / `setName(String)` | `String` / `boolean` | Название; `false` при `null`/пустой/пробельной строке |
| `getManufacturer()` / `setManufacturer(String)` | `String` / `boolean` | Производитель; та же проверка |
| `getPrice()` / `setPrice(double)` | `double` / `boolean` | Цена; `false` при `price < 0` |
| `getQuantity()` / `setQuantity(int)` | `int` / `boolean` | Количество; `false` при `quantity < 0` |
| `isPrescription()` | `boolean` | Признак рецептурного отпуска |
| `sell(int count)` | `boolean` | Продажа `count` упаковок; `false`, если `count <= 0` или больше остатка |
| `totalValue()` | `double` | **Ключевой метод:** `price * quantity` — стоимость запасов одной позиции |
| `toString()` | `String` | Формат: `#id Название — Производитель, цена: X сом, на складе: Y уп., по рецепту: да/нет` |

### Формат вывода toString()

```
#1 Парацетамол — Фармстандарт, цена: 45.5 сом, на складе: 100 уп., по рецепту: нет
```

---

## 4. Хранилище MedicineStorage (Repository)

Инкапсулирует **список всех лекарств** и генерацию идентификаторов.
Единственные private-поля:

```java
private ArrayList<Medicine> medicines = new ArrayList<>();  // данные
private int nextId = 1;                                     // счётчик id
```

### Публичный API (CRUD)

| Сигнатура | Возврат | Действие |
|---|---|---|
| `add(Medicine medicine)` | `Medicine` | Присваивает `medicine.setId(nextId)` с инкрементом счётчика, добавляет в список, возвращает объект (уже с id) |
| `getAll()` | `ArrayList<Medicine>` | **Возвращает копию**: `new ArrayList<>(medicines)`. Внешние изменения копии (даже `clear()`) не затрагивают хранилище |
| `findById(int id)` | `Medicine` | Линейный поиск по id. Если не найдено — `null` |
| `removeById(int id)` | `boolean` | Удаляет по позиции (цикл по индексам). `true` — удалено, `false` — id не существует |
| `count()` | `int` | Текущий размер списка (`medicines.size()`) |

### Поведение идентификаторов

- Нумерация начинается с `1`;
- Каждый успешный `add()` расходует одно значение счётчика;
- id после удаления **не переиспользуются** (счётчик только растёт) —
  это избавляет от коллизий при обновлении данных по ссылке.

### Почему getAll() возвращает копию

Если бы наружу отдавалась внутренняя ссылка, любой клиентский код мог бы
выполнить `storage.getAll().clear()` и уничтожить данные хранилища,
обойди инкапсуляцию. Копия гарантирует изменение состояния хранилища
только через его же публичные методы (`add`, `removeById`).

---

## 5. Консольное меню Main (UI)

Единственный класс, работающий с `Scanner` и `System.out`.

### Структура меню

```
---------- МЕНЮ ----------
1 — Показать все лекарства
2 — Найти лекарство по id
3 — Добавить лекарство
4 — Изменить лекарство
5 — Удалить лекарство по id
6 — Поиск по производителю
7 — Стоимость склада
0 — Выход
```

Основной цикл: `while (true)` + `switch-case` (modern switch со стрелками).
Пункт `0` завершает программу через `return`.

### Реализация пунктов

| Пункт | Метод `Main` | Логика |
|---|---|---|
| 1 | `showAll()` | `storage.getAll()` → печать через `toString()`; для пустого списка — сообщение |
| 2 | `findById()` | Запрос id → `storage.findById()`; `null` → «не найдено» |
| 3 | `add()` | 4 запроса полей с валидацией → `storage.add(new Medicine(...))` — id выдаётся автоматически |
| 4 | `update()` | Поиск по id → интерактивная замена полей у найденного объекта (сеттеры с проверками); пустой ввод = «оставить старое значение»; отклонённые значения не портят данные |
| 5 | `removeById()` | `storage.removeById()`; `false` → «удалять нечего» |
| 6 | `findByManufacturer()` | Запрос строки → `storage.findByManufacturer()` → печать найденного |
| 7 | `totalStockValue()` | `System.out.printf("Стоимость склада: %.2f сом%n", ...)` |

### Известная ловушка Scanner и её решение

`scanner.nextInt()` **не считывает** завершающий перевод строки `\n`.
Если его «не съесть», следующий `nextLine()` вернёт пустую строку, и меню
«прыгнет». Решение в `readInt()`:

```java
int value = scanner.nextInt();
scanner.nextLine();   // дочищаем строку после nextInt()
return value;
```

Дополнительно:

- `readInt()` перехватывает `InputMismatchException` и запрашивает ввод повторно;
- `readPositiveInt()` / `readPositiveDouble()` блокируют отрицательные значения;
- `readNonEmptyString()` отвергает пустые и пробельные строки;
- дробные числа принимаются и с запятой, и с точкой (`replace(',', '.')`).

---

## 6. Прикладные методы варианта № 1

### findByManufacturer(String manufacturer)

```java
public ArrayList<Medicine> findByManufacturer(String manufacturer)
```

- Возвращает **новый** список лекарств указанного производителя;
- Сравнение без учёта регистра (`equalsIgnoreCase`), обрезка пробелов (`trim()`);
- `null`-аргумент и «ничего не найдено» ⇒ **пустой список, но не `null`** —
  вызывающий код может безопасно итерировать результат без проверки на `null`.

### totalStockValue()

```java
public double totalStockValue()
```

- Полная стоимость склада = сумма `totalValue()` всех позиций;
- На **пустом хранилище** логичное и обязательное значение — `0.0`
  (нулевые позиции также дают `0.0`).

---

## 7. Валидация данных

Сводная таблица правил на уровне Entity (ошибочное значение **не портит**
объект — сеттер возвращает `false`, поле сохраняет прежнее или дефолтное значение):

| Операция | Недопустимый ввод | Результат |
|---|---|---|
| `setName` / конструктор | `null`, `""`, `"   "` | `false` / дефолт `"не указано"` |
| `setManufacturer` / конструктор | `null`, `""`, `"   "` | `false` / дефолт `"не указано"` |
| `setPrice` / конструктор | `< 0` | `false` / дефолт `0` |
| `setQuantity` / конструктор | `< 0` | `false` / дефолт `0` |
| `sell(count)` | `count <= 0` или `count > quantity` | `false`, состояние не меняется |

Идентификатор `id` намеренно не проверяется: уникальность гарантируется
тем, что значение выдаётся только хранилищем, а не пользователями класса.

---

## 8. Инструкция по сборке и запуску

### Компиляция (чистый javac)

```bash
javac -d out src/Medicine.java src/MedicineStorage.java src/Main.java
```

### Запуск приложения

```bash
java -cp out Main
```

### Компиляция тестов (нужен JUnit 5 в classpath)

```bash
CP="путь/junit-jupiter-api.jar:путь/opentest4j.jar:путь/junit-platform-commons.jar:путь/apiguardian-api.jar"
javac -cp "$CP" -d out src/Medicine.java src/MedicineStorage.java src/MedicineStorageTest.java
```

> В IntelliJ IDEA достаточно открыть проект — классы в `src` компилируются
> автоматически, `Main` запускается зелёной кнопкой рядом с методом `main`.
> Для JUnit-тестов IDEA предложит добавить библиотеку JUnit 5 одним кликом.

---

## 9. Тестирование (JUnit 5)

Файл `src/MedicineStorageTest.java` содержит 9 тестов. Перед каждым тестом
`@BeforeEach setUp()` создаёт чистое хранилище — тесты изолированы друг от друга.

| № | Тест | Что проверяет |
|---|---|---|
| 1 | `addAssignsUniqueIncrementingIds` | Инкремент `nextId`: первые три объекта получают id `1, 2, 3` |
| 2 | `getAllReturnsIsolatedCopy` | Изоляция: `copy.clear()` не портит внутренний список (`count() == 1`) |
| 3 | `findByIdReturnsNullForMissingId` | Существующий id найден; несуществующий (`999`, `-1`) ⇒ `null` |
| 4 | `removeByIdBehavior` | Успешное удаление; `false` при повторном и «мимо» |
| 5 | `findByManufacturerOnEmptyStorageIsEmptyList` | Пустое хранилище ⇒ пустой список, а не `null` |
| 6 | `findByManufacturerFilters` | Фильтр без учёта регистра; неизвестный производитель ⇒ пустой список |
| 7 | `totalStockValueOnEmptyStorageIsZero` | Пустое хранилище ⇒ ровно `0.0` |
| 8 | `totalStockValueSumsAllItems` | Сумма: `45.5*100 + 95*5 = 5025.0` (точность `1e-9`) |
| 9 | `idsKeepGrowingAfterRemoval` | id не переиспользуются после удаления |

Результат прогона (проверено):

```
[ 9 tests successful ]
[ 0 tests failed     ]
```

---

## 10. UML-диаграмма классов

```
┌─────────────────────────────┐        ┌──────────────────────────────────┐
│          Medicine           │        │         MedicineStorage          │
├─────────────────────────────┤        ├──────────────────────────────────┤
│ - id: int                   │◄───────│ - medicines: ArrayList<Medicine> │
│ - name: String              │  0..*  │ - nextId: int = 1                │
│ - manufacturer: String      │        ├──────────────────────────────────┤
│ - price: double             │        │ + add(Medicine): Medicine        │
│ - quantity: int             │        │ + getAll(): ArrayList<Medicine>  │
│ - prescription: boolean     │        │ + findById(int): Medicine        │
├─────────────────────────────┤        │ + removeById(int): boolean       │
│ + Medicine(4 аргумента)     │        │ + count(): int                   │
│ + Medicine(id, 4 аргумента) │        │ + findByManufacturer(String)     │
│ + getName/setName: boolean  │        │     : ArrayList<Medicine>        │
│ + get/setManufacturer       │        │ + totalStockValue(): double      │
│ + get/setPrice              │        └──────────────────────────────────┘
│ + get/setQuantity           │                        ▲
│ + isPrescription()          │                        │ использует
│ + sell(int): boolean        │        ┌───────────────┴──────────────────┐
│ + totalValue(): double      │        │              Main                │
│ + setId(int) / getId()      │        ├──────────────────────────────────┤
│ + toString(): String        │        │ - scanner: Scanner      (static) │
└─────────────────────────────┘        │ - storage: MedicineStorage(static)│
                                       ├──────────────────────────────────┤
       ┌──────────────────────┐        │ + main(String[])                 │
       │ MedicineStorageTest  │        │ - showAll / findById / add       │
       │  (JUnit 5, 9 тестов) │───────►│ - update / removeById            │
       └──────────────────────┘ тести- │ - findByManufacturer             │
                                   рует│ - totalStockValue                │
                                       │ - readInt / readPositiveInt      │
                                       │ - readPositiveDouble             │
                                       │ - readNonEmptyString             │
                                       └──────────────────────────────────┘
```

**Связи:**
- `MedicineStorage *── Medicine` — агрегация (хранилище владеет списком лекарств, `0..*`);
- `Main ──► MedicineStorage` — зависимость-использование;
- `MedicineStorageTest ──► MedicineStorage` — тестовая зависимость.

---

## 11. Генерация Javadoc

Исходный код прокомментирован в формате Javadoc (`/** ... */` плюс
строчные комментарии на русском, объясняющие логику).

HTML-документация генерируется командой:

```bash
javadoc -d docs/javadoc -encoding UTF-8 -charset UTF-8 \
        src/Medicine.java src/MedicineStorage.java src/Main.java
```

Просмотр: открыть `docs/javadoc/index.html` в браузере (список классов,
методов, параметров и типов возврата).

---

## 12. Миграция в Spring Boot (план, недели 6–7)

Текущий код спроектирован под минимальный перенос:

| Сейчас (ЛР № 4) | В Spring Boot |
|---|---|
| `Medicine` | Аннотации `@Entity`/`@Table` (или DTO для REST-слоя) — поля и методы не меняются |
| `MedicineStorage.add()` | Метод `Service.save()` или `CrudRepository.save()` |
| `MedicineStorage.getAll()` | `CrudRepository.findAll()` + возврат DTO в ответе контроллера |
| `findById(int)` | `CrudRepository.findById()` → `Optional<Medicine>` |
| `removeById(int)` | `CrudRepository.deleteById()` → HTTP `204 No Content` |
| `findByManufacturer(...)` | Метод репозитория `findByManufacturerIgnoreCase(String)` — генерируется Spring Data по имени |
| `totalStockValue()` | `@Query` (SUM(price*quantity)) или агрегат в сервисе |
| Валидация сеттеров | Аннотации Bean Validation (`@NotBlank`, `@PositiveOrZero`) |
| `Main` и `Scanner` | `@RestController` + `GET/POST/PUT/DELETE /api/medicines` |

Главное преимущество текущей архитектуры: контракт публичных методов
хранилища уже совпадает со стандартным `CrudRepository`, поэтому
замена реализации не потребует правок в бизнес-логике.

---

*Документ подготовлен по актуальному коду ЛР № 4 (вариант № 1), все тесты выполняются успешно.*
