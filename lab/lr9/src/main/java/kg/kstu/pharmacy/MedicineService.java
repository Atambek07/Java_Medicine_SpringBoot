package kg.kstu.pharmacy;

import java.util.ArrayList;
import org.springframework.stereotype.Service;

/**
 * Модель веб-API аптеки (вариант 1 — Medicine).
 *
 * <p>Часть <b>Model</b> шаблона MVC: хранит лекарства, начальные данные
 * и правила предметной области. Сервис не знает про HTTP: здесь нет
 * {@code ResponseEntity} и кодов ответа.</p>
 *
 * <p>ЛР 9: метод {@code isValid()} заменён на {@link #check(MedicineRequest)},
 * который сообщает, какое именно правило нарушено. Методы {@code create()}
 * и {@code update()} больше не проверяют данные сами — контроллер вызывает
 * {@code check()} первым. Действие {@code sell()} тоже возвращает текст
 * ошибки или {@code null}.</p>
 */
@Service
public class MedicineService {

    /** Хранилище лекарств: живёт в памяти всё время работы приложения. */
    private final MedicineStorage storage = new MedicineStorage();

    /**
     * Пять начальных лекарств (как в ЛР 6–8); у лекарства с id 1 сразу
     * продано 10 упаковок, поэтому стоимость склада = 19450.0.
     */
    public MedicineService() {
        storage.add(new Medicine("Парацетамол", "Фармак", 45.0, 100));
        storage.add(new Medicine("Ибупрофен", "Хемофарм", 60.0, 50));
        storage.add(new Medicine("Амоксициллин", "Фармак", 120.0, 30));
        storage.add(new Medicine("Нурофен", "Рекитт Бенкейзер", 90.0, 20));
        storage.add(new Medicine("Аспирин", "Байер", 35.0, 200));
        storage.findById(1).sell(10);
    }

    /* ==================== Чтение (ЛР 6) ==================== */

    /** Все лекарства (копия списка хранилища). */
    public ArrayList<Medicine> getAll() {
        return storage.getAll();
    }

    /** Лекарства производителя без учёта регистра; пустой список, если нет. */
    public ArrayList<Medicine> findByManufacturer(String manufacturer) {
        return storage.findByManufacturer(manufacturer);
    }

    /** Лекарство по id или {@code null}, если такого нет. */
    public Medicine findById(int id) {
        return storage.findById(id);
    }

    /** Количество лекарств (не упаковок). */
    public int count() {
        return storage.count();
    }

    /** Полная стоимость склада: сумма {@code price * quantity}. */
    public double totalStockValue() {
        return storage.totalStockValue();
    }

    /* ==================== Правила (ЛР 9) ==================== */

    /**
     * Проверяет данные из тела запроса правилами модели (сеттерами ЛР 3)
     * на пробном объекте, который нигде не сохраняется.
     *
     * @param request данные из тела запроса
     * @return текст ошибки первого нарушенного правила или {@code null},
     *         если все данные верны
     */
    public String check(MedicineRequest request) {
        if (request == null) {
            return "Тело запроса пустое";
        }
        Medicine probe = new Medicine(request.name(), request.manufacturer(),
                request.price(), request.quantity());
        if (!probe.setName(request.name())) {
            return "Название не может быть пустым";
        }
        if (!probe.setManufacturer(request.manufacturer())) {
            return "Производитель не может быть пустым";
        }
        if (!probe.setPrice(request.price())) {
            return "Цена не может быть отрицательной";
        }
        if (!probe.setQuantity(request.quantity())) {
            return "Количество не может быть отрицательным";
        }
        return null;
    }

    /* ==================== Изменение данных (ЛР 7–9) ==================== */

    /**
     * Создаёт лекарство и добавляет его в хранилище (хранилище выдаёт id).
     * Данные уже проверены методом {@link #check(MedicineRequest)}.
     */
    public Medicine create(MedicineRequest request) {
        Medicine medicine = new Medicine(request.name(), request.manufacturer(),
                request.price(), request.quantity());
        return storage.add(medicine);
    }

    /**
     * Изменяет лекарство целиком. Данные уже проверены методом
     * {@link #check(MedicineRequest)}, поэтому все сеттеры вернут {@code true}.
     * Поле {@code prescription} не меняется.
     */
    public void update(Medicine medicine, MedicineRequest request) {
        medicine.setName(request.name());
        medicine.setManufacturer(request.manufacturer());
        medicine.setPrice(request.price());
        medicine.setQuantity(request.quantity());
    }

    /** Удаляет лекарство; {@code false}, если такого id нет. */
    public boolean removeById(int id) {
        return storage.removeById(id);
    }

    /* ==================== Действие (ЛР 2 + ЛР 8–9) ==================== */

    /**
     * Продаёт {@code count} упаковок методом {@link Medicine#sell(int)} из ЛР 2.
     *
     * @return текст ошибки или {@code null}, если продажа выполнена
     */
    public String sell(Medicine medicine, int count) {
        if (count <= 0) {
            return "Количество упаковок для продажи должно быть больше нуля";
        }
        int left = medicine.getQuantity();
        if (!medicine.sell(count)) {
            return "Лекарства не хватает: на складе " + left + " уп., запрошено " + count;
        }
        return null;
    }
}
