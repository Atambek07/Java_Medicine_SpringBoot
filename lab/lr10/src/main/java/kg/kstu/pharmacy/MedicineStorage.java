package kg.kstu.pharmacy;

import java.util.ArrayList;

/**
 * Инкапсулирует список всех лекарств и выдачу уникальных id.
 * Перенесено из ЛР 4; в ЛР 10 добавлен поиск findByPharmacy().
 * Хранилище не знает ничего о консоли (Scanner/System.out) — ввод-вывод
 * полностью изолирован. Такой класс легко превращается в Spring-репозиторий.
 */
public class MedicineStorage {

    private ArrayList<Medicine> medicines = new ArrayList<>();

    // Счётчик id: следующее значение, которое получит новое лекарство
    private int nextId = 1;

    /**
     * Добавляет лекарство в хранилище и присваивает ему очередной id.
     *
     * @param medicine объект без id (реально созданный пользователем)
     * @return тот же объект — уже с присвоенным id
     */
    public Medicine add(Medicine medicine) {
        // id назначает только хранилище — гарантирует уникальность
        medicine.setId(nextId);
        nextId++;                   // готовим id для следующего объекта
        medicines.add(medicine);
        return medicine;
    }

    /**
     * Возвращает КОПИЮ списка всех лекарств.
     * Копия нужна, чтобы внешний код не мог испортить коллекцию
     * внутри хранилища (например, методом clear()).
     */
    public ArrayList<Medicine> getAll() {
        return new ArrayList<>(medicines);
    }

    /**
     * Ищет лекарство по его id.
     *
     * @return найденный объект или null, если id не существует
     */
    public Medicine findById(int id) {
        // Обычный линейный поиск по списку
        for (Medicine medicine : medicines) {
            if (medicine.getId() == id) {
                return medicine;
            }
        }
        return null;                // признак «не найдено»
    }

    /**
     * Удаляет лекарство по id.
     *
     * @return true — нашли и удалили, false — id не существует
     */
    public boolean removeById(int id) {
        // Идём по индексам, чтобы вызвать remove(int) по позиции
        for (int i = 0; i < medicines.size(); i++) {
            if (medicines.get(i).getId() == id) {
                medicines.remove(i);
                return true;
            }
        }
        return false;
    }

    /** Текущее количество лекарств в хранилище. */
    public int count() {
        return medicines.size();
    }

    /**
     * Метод варианта № 1: возвращает НОВЫЙ список лекарств
     * указанного производителя (сравнение без учёта регистра).
     * Если ничего не найдено — возвращается пустой список, но не null.
     */
    public ArrayList<Medicine> findByManufacturer(String manufacturer) {
        ArrayList<Medicine> result = new ArrayList<>();
        if (manufacturer == null) {
            return result;          // null-запросу соответствует пустой список
        }
        // trim() отбрасывает лишние пробелы, equalsIgnoreCase — безопасный поиск
        String query = manufacturer.trim();
        for (Medicine medicine : medicines) {
            if (medicine.getManufacturer().equalsIgnoreCase(query)) {
                result.add(medicine);
            }
        }
        return result;
    }

    /**
     * Метод варианта № 1: полная стоимость склада — сумма totalValue()
     * всех лекарств. На пустом хранилище (или при нулевых ценах)
     * честно возвращает 0.0.
     */
    public double totalStockValue() {
        double total = 0.0;         // начальное значение = ответ для пустого склада
        for (Medicine medicine : medicines) {
            total += medicine.totalValue();
        }
        return total;
    }

    /**
     * ЛР 10: лекарства одной аптеки — поиск по полю связи, как в ЛР 4.
     * Пустой список, если в аптеке нет лекарств.
     */
    public ArrayList<Medicine> findByPharmacy(int pharmacyId) {
        ArrayList<Medicine> result = new ArrayList<>();
        for (Medicine medicine : medicines) {
            if (medicine.getPharmacyId() == pharmacyId) {
                result.add(medicine);
            }
        }
        return result;
    }
}
