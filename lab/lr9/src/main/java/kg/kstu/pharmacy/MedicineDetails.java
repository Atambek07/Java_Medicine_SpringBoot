package kg.kstu.pharmacy;

/**
 * Подробный ответ: одно лекарство со всеми полями (ЛР 9).
 *
 * <p>Используется для GET по id, ответов на POST, PUT и действие sell.
 * Компонент {@code totalValue} — результат метода-расчёта {@link Medicine#totalValue()}
 * из ЛР 2: в модели такого поля нет, его вычисляет представление.
 * Ключи JSON идут в порядке компонентов записи, поэтому {@code id} — первый.</p>
 */
public record MedicineDetails(int id, String name, String manufacturer,
        double price, int quantity, boolean prescription, double totalValue) {

    /** Собирает подробный ответ из лекарства модели. */
    public static MedicineDetails from(Medicine medicine) {
        return new MedicineDetails(medicine.getId(), medicine.getName(),
                medicine.getManufacturer(), medicine.getPrice(),
                medicine.getQuantity(), medicine.isPrescription(),
                medicine.totalValue());
    }
}
