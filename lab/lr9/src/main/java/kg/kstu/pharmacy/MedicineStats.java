package kg.kstu.pharmacy;

/**
 * Статистика склада как объект с понятным ключом (ЛР 9, дополнительное задание):
 * {@code {"totalStockValue": 19450.0}} вместо одного числа без имени.
 */
public record MedicineStats(double totalStockValue) {
}
