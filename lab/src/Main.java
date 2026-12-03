import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Консольный интерфейс + точка входа лабораторной работы № 4 (вариант 1).
 *
 * Здесь сосредоточен весь ввод-вывод: классы Medicine и MedicineStorage
 * никак не зависят от Scanner и System.out. Благодаря этому на 6–7 неделях
 * классы модели и хранилища можно перенести в Spring Boot практически
 * без изменений, а Main заменит контроллер REST API.
 */
public class Main {

    // Один Scanner на всё приложение (System.in нельзя открывать дважды)
    private static final Scanner scanner = new Scanner(System.in);

    // Хранилище — единственный источник данных для меню
    private static final MedicineStorage storage = new MedicineStorage();

    public static void main(String[] args) {
        System.out.println("=== Лабораторная работа № 4. Списки объектов (вариант 1) ===");

        // Бесконечный цикл меню: выход — только по пункту «Выход»
        while (true) {
            printMenu();                        // показываем пункты меню
            int choice = readInt("Выберите пункт: ");

            // switch-case по выбору пользователя
            switch (choice) {
                case 1 -> showAll();
                case 2 -> findById();
                case 3 -> add();
                case 4 -> update();
                case 5 -> removeById();
                case 6 -> findByManufacturer();
                case 7 -> totalStockValue();
                case 0 -> {
                    // Корректное завершение работы программы
                    System.out.println("Выход. До свидания!");
                    return;
                }
                default -> System.out.println("Нет такого пункта меню, повторите ввод.\n");
            }
        }
    }

    /** Печатает список действий. */
    private static void printMenu() {
        System.out.println("""
                
                ---------- МЕНЮ ----------
                1 — Показать все лекарства
                2 — Найти лекарство по id
                3 — Добавить лекарство
                4 — Изменить лекарство
                5 — Удалить лекарство по id
                6 — Поиск по производителю
                7 — Стоимость склада
                0 — Выход""");
    }

    /** Пункт 1: вывод всех лекарств в формате «#id Название — Производитель». */
    private static void showAll() {
        List<Medicine> all = storage.getAll();      // работаем с копией списка
        if (all.isEmpty()) {
            System.out.println("Хранилище пусто.\n");
            return;
        }
        for (Medicine medicine : all) {
            System.out.println(medicine);           // вызывает переопределённый toString()
        }
        System.out.println("Всего: " + storage.count() + "\n");
    }

    /**Пункт 2: поиск лекарства по его id. */
    private static void findById() {
        int id = readInt("Введите id: ");
        Medicine found = storage.findById(id);
        if (found == null) {
            System.out.println("Лекарство с id=" + id + " не найдено.\n");
        } else {
            System.out.println("Найдено: " + found + "\n");
        }
    }

    /** Пункт 3: добавление нового лекарства с валидацией ввода. */
    private static void add() {
        String name = readNonEmptyString("Название: ");
        String manufacturer = readNonEmptyString("Производитель: ");
        double price = readPositiveDouble("Цена: ");
        int quantity = readPositiveInt("Количество на складе: ");

        // Объект создаётся без id — его выдаст хранилище внутри add()
        Medicine added = storage.add(new Medicine(name, manufacturer, price, quantity));
        System.out.println("Добавлено: " + added + "\n");
    }

    /** Пункт 4: изменение полей существующего лекарства. */
    private static void update() {
        int id = readInt("Введите id лекарства для изменения: ");
        Medicine target = storage.findById(id);
        if (target == null) {
            System.out.println("Лекарство с id=" + id + " не найдено.\n");
            return;
        }

        System.out.println("Изменяется: " + target);
        System.out.println("(Для пустого ввода останется старое значение)");

        // Читаем новое значение; пустая строка или строка из пробелов → поле не меняем
        System.out.print("Новое название [" + target.getName() + "]: ");
        String nameInput = scanner.nextLine().trim();
        if (!nameInput.isBlank()) {
            // Сеттер сам отклонит недопустимое значение и вернёт false
            if (!target.setName(nameInput)) {
                System.out.println("Недопустимое название, значение не изменено.");
            }
        }

        System.out.print("Новый производитель [" + target.getManufacturer() + "]: ");
        String manufacturerInput = scanner.nextLine().trim();
        if (!manufacturerInput.isBlank() && !target.setManufacturer(manufacturerInput)) {
            System.out.println("Недопустимый производитель, значение не изменено.");
        }

        System.out.print("Новая цена [" + target.getPrice() + "]: ");
        String priceInput = scanner.nextLine().trim();
        if (!priceInput.isBlank()) {
            try {
                double newPrice = Double.parseDouble(priceInput.replace(',', '.'));
                if (!target.setPrice(newPrice)) {
                    System.out.println("Отрицательная цена отклонена, значение не изменено.");
                }
            } catch (NumberFormatException e) {
                // Нечисловая строка — просто предупреждение, данные не портятся
                System.out.println("Введено не число, цена не изменена.");
            }
        }

        System.out.print("Новое количество [" + target.getQuantity() + "]: ");
        String quantityInput = scanner.nextLine().trim();
        if (!quantityInput.isBlank()) {
            try {
                int newQuantity = Integer.parseInt(quantityInput);
                if (!target.setQuantity(newQuantity)) {
                    System.out.println("Отрицательное количество отклонено, значение не изменено.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Введено не целое число, количество не изменено.");
            }
        }

        // Показываем результат после всех правок
        System.out.println("Итог: " + target + "\n");
    }

    /** Пункт 5: удаление лекарства по id. */
    private static void removeById() {
        int id = readInt("Введите id для удаления: ");
        if (storage.removeById(id)) {
            System.out.println("Удалено успешно.\n");
        } else {
            System.out.println("Лекарство с id=" + id + " не найдено, удалять нечего.\n");
        }
    }

    /** Пункт 6 (метод варианта № 1): поиск всех лекарств производителя. */
    private static void findByManufacturer() {
        String manufacturer = readNonEmptyString("Введите производителя: ");
        List<Medicine> found = storage.findByManufacturer(manufacturer);
        if (found.isEmpty()) {
            System.out.println("Лекарства производителя «" + manufacturer + "» не найдены.\n");
            return;
        }
        for (Medicine medicine : found) {
            System.out.println(medicine);
        }
        System.out.println("Найдено: " + found.size() + "\n");
    }

    /** Пункт 7 (метод варианта № 1): полная стоимость склада. */
    private static void totalStockValue() {
        System.out.printf("Стоимость склада: %.2f сом%n%n", storage.totalStockValue());
    }

    // ---------- Вспомогательные методы безопасного ввода ----------

    /**
     * Читает целое число через nextInt().
     * ВАЖНО: nextInt() НЕ считывает завершающий перевод строки («\n»),
     * поэтому сразу после него вызываем scanner.nextLine(), который
     * «съедает» хвост строки. Без этого следующий nextLine() читал бы
     * пустую строку, и меню «прыгало» бы на каждый второй ввод.
     */
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = scanner.nextInt();
                scanner.nextLine();     // дочищаем строку после nextInt()
                return value;
            } catch (java.util.InputMismatchException e) {
                // Пользователь ввёл не число: сбрасываем некорректный токен
                scanner.nextLine();
                System.out.println("Ожидается целое число, попробуйте снова.");
            }
        }
    }

    /** Читает неотрицательное целое число (для количества). */
    private static int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value >= 0) {
                return value;               // граница правила: quantity >= 0
            }
            System.out.println("Число не может быть отрицательным.");
        }
    }

    /** Читает неотрицательное дробное число (для цены). */
    private static double readPositiveDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim().replace(',', '.');
            try {
                double value = Double.parseDouble(line);
                if (value >= 0) {
                    return value;           // граница правила: price >= 0
                }
                System.out.println("Число не может быть отрицательным.");
            } catch (NumberFormatException e) {
                System.out.println("Ожидается число, попробуйте снова.");
            }
        }
    }

    /** Читает непустую строку (для названия и производителя). */
    private static String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isBlank()) {
                return line;
            }
            System.out.println("Строка не может быть пустой, попробуйте снова.");
        }
    }
}
