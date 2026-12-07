package kg.kstu.pharmacy;

import java.util.ArrayList;

/**
 * Краткий ответ: лекарство в списке (ЛР 9, вариант 1 — id, name, price).
 *
 * <p>В списке клиенту достаточно узнать лекарство: номер, название и цену.
 * Остальные поля приходят в подробном ответе {@link MedicineDetails}.</p>
 */
public record MedicineShort(int id, String name, double price) {

    /** Превращает лекарство модели в краткий ответ. */
    public static MedicineShort from(Medicine medicine) {
        return new MedicineShort(medicine.getId(), medicine.getName(),
                medicine.getPrice());
    }

    /** Превращает целый список лекарств в список кратких ответов. */
    public static ArrayList<MedicineShort> fromList(ArrayList<Medicine> medicines) {
        ArrayList<MedicineShort> result = new ArrayList<>();
        for (Medicine m : medicines) {
            result.add(from(m));
        }
        return result;
    }
}
