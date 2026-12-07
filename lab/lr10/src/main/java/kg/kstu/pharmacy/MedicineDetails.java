package kg.kstu.pharmacy;

/**
 * Подробный ответ: одно лекарство со всеми полями (ЛР 9).
 *
 * <p>Используется для GET по id, ответов на POST, PUT и действие sell.
 * Компонент {@code totalValue} — результат метода-расчёта {@link Medicine#totalValue()}
 * из ЛР 2: в модели такого поля нет, его вычисляет представление.
 * Ключи JSON идут в порядке компонентов записи, поэтому {@code id} — первый.
 * ЛР 10: добавлены id и название аптеки ({@code pharmacyId}, {@code pharmacy}).</p>
 */
public record MedicineDetails(int id, String name, String manufacturer,
        double price, int quantity, boolean prescription, double totalValue,
        int pharmacyId, String pharmacy) {

    /**
     * Собирает подробный ответ из лекарства модели и его аптеки.
     *
     * @param pharmacy аптека лекарства; {@code null} даёт название «не указана»
     */
    public static MedicineDetails from(Medicine medicine, Pharmacy pharmacy) {
        String pharmacyName = "не указана";
        if (pharmacy != null) {
            pharmacyName = pharmacy.getName();
        }
        return new MedicineDetails(medicine.getId(), medicine.getName(),
                medicine.getManufacturer(), medicine.getPrice(),
                medicine.getQuantity(), medicine.isPrescription(),
                medicine.totalValue(), medicine.getPharmacyId(), pharmacyName);
    }
}
