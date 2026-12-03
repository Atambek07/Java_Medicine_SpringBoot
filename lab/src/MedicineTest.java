/**
 * Тесты лабораторной работы № 3 для класса Medicine (вариант 1).
 * Класс проверяет правила валидации, граничные значения, неизменность
 * состояния при отклонённой операции и корректность toString().
 */
public class MedicineTest {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Тест класса Medicine (лабораторная работа № 3) ===\n");

        // --- Конструктор ---
        Medicine ok = new Medicine("Парацетамол", "Фармстандарт", 45.5, 100);
        check("конструктор принял корректные данные",
                ok.getName().equals("Парацетамол")
                && ok.getManufacturer().equals("Фармстандарт")
                && ok.getPrice() == 45.5 && ok.getQuantity() == 100);

        // Недопустимые данные: пустое имя, null-производитель,
        // отрицательные цена и количество -> значения по умолчанию
        Medicine bad = new Medicine("   ", null, -10, -3);
        check("пустое имя -> 'не указано'", bad.getName().equals("не указано"));
        check("null-производитель -> 'не указано'",
                bad.getManufacturer().equals("не указано"));
        check("отрицательная цена -> 0", bad.getPrice() == 0.0);
        check("отрицательное количество -> 0", bad.getQuantity() == 0);
        check("по умолчанию лекарство без рецепта", !bad.isPrescription());

        // --- Сеттеры строк: null / пустая строка / пробелы ---
        Medicine m = new Medicine("A", "B", 1, 1);
        check("setName(null) отклонён", !m.setName(null));
        check("setName(\"\") отклонён", !m.setName(""));
        check("setName(\"   \") отклонён", !m.setName("   "));
        check("setName(\"Аспирин\") принят", m.setName("Аспирин"));
        check("название действительно изменилось",
                m.getName().equals("Аспирин"));

        check("setManufacturer(\"  \") отклонён",
                !m.setManufacturer("  "));
        check("setManufacturer(\"БХФЗ\") принят",
                m.setManufacturer("БХФЗ"));

        // --- Сеттеры чисел: границы ---
        check("setPrice(-0.01) отклонён", !m.setPrice(-0.01));
        check("setPrice(0) принят (граница)", m.setPrice(0));
        check("setPrice(12.5) принят", m.setPrice(12.5));

        check("setQuantity(-1) отклонён", !m.setQuantity(-1));
        check("setQuantity(0) принят (граница)", m.setQuantity(0));
        check("setQuantity(7) принят", m.setQuantity(7));

        // Отклонённое значение не изменило поле
        Medicine constM = new Medicine("A", "B", 10, 10);
        double priceBefore = constM.getPrice();
        constM.setPrice(-5);
        check("сеттер с отрицательной ценой не изменил поле",
                constM.getPrice() == priceBefore);

        // --- Метод sell(): допустимые и недопустимые параметры ---
        Medicine s = new Medicine("А", "Б", 10, 5);
        check("sell(0) отклонён", !s.sell(0));
        check("sell(-1) отклонён", !s.sell(-1));
        check("sell(6) отклонён (больше остатка)", !s.sell(6));
        check("sell(5) принят (весь остаток)", s.sell(5));
        check("после продажи остаток стал 0", s.getQuantity() == 0);
        check("sell(1) отклонён (0 осталось)", !s.sell(1));
        check("состояние после отклонённой продажи не изменилось",
                s.getQuantity() == 0);

        // --- totalValue() ---
        Medicine t = new Medicine("А", "Б", 20, 3);
        check("totalValue() = 60", t.totalValue() == 60.0);

        // --- toString(): не выводит адрес объекта ---
        String str = t.toString();
        check("toString() не выводит адрес объекта",
                !str.contains("Medicine@"));
        check("toString() содержит название", str.contains("А"));
        check("toString() содержит цену", str.contains("20"));

        System.out.println("\nИтого: успешно = " + passed
                + ", провалено = " + failed);
        if (failed > 0) {
            System.out.println("РЕЗУЛЬТАТ: есть ошибки!");
            System.exit(1);
        }
        System.out.println("РЕЗУЛЬТАТ: все проверки пройдены.");
    }
}
