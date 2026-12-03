package kg.kstu.pharmacy;

import java.util.ArrayList;
import org.springframework.stereotype.Service;

/**
 * Модель веб-API аптеки (вариант 1 — Medicine).
 *
 * <p>Класс относится к части <b>Model</b> шаблона MVC: он хранит лекарства,
 * содержит начальные данные и проверяет правила предметной области.
 * Контроллер {@link MedicineController} ничего не знает о списке лекарств —
 * он только принимает HTTP-запрос, вызывает метод сервиса и переводит
 * результат ({@code null}, {@code false}, объект) в код ответа 200/201/400/404.</p>
 *
 * <p>Аннотация {@link Service} сообщает Spring, что это компонент модели:
 * контейнер создаёт <b>один</b> объект сервиса на всё приложение и передаёт
 * его в конструктор контроллера (внедрение зависимости). Поэтому данные,
 * добавленные через POST, видны во всех последующих GET-запросах.</p>
 *
 * <p>Сервис не знает про HTTP: здесь нет {@code ResponseEntity}, кодов ответа
 * и аннотаций {@code @GetMapping}/{@code @PostMapping}. Это позволяет
 * использовать модель повторно — например, из консольного приложения.</p>
 */
@Service
public class MedicineService {

    /**
     * Хранилище лекарств. Создаётся один раз вместе с сервисом и живёт
     * в оперативной памяти всё время работы приложения.
     */
    private final MedicineStorage storage = new MedicineStorage();

    /**
     * Конструктор заполняет хранилище теми же пятью лекарствами, что были
     * в контроллере ЛР 6–7, и сразу продаёт 10 упаковок лекарства с id 1.
     *
     * <p>Начальные данные подобраны так, чтобы поиск по производителю
     * «Фармак» находил 2 из 5 лекарств (часть, а не все), а общая стоимость
     * склада после продажи равнялась 19450.0.</p>
     */
    public MedicineService() {
        storage.add(new Medicine("Парацетамол", "Фармак", 45.0, 100));
        storage.add(new Medicine("Ибупрофен", "Хемофарм", 60.0, 50));
        storage.add(new Medicine("Амоксициллин", "Фармак", 120.0, 30));
        storage.add(new Medicine("Нурофен", "Рекитт Бенкейзер", 90.0, 20));
        storage.add(new Medicine("Аспирин", "Байер", 35.0, 200));

        // Одно лекарство частично продано: у id 1 остаётся 90 упаковок.
        // Метод sell() вернёт true, поэтому проверка результата не нужна.
        storage.findById(1).sell(10);
    }

    /* ==================== Чтение (ЛР 6) ==================== */

    /**
     * Возвращает все лекарства склада.
     *
     * <p>Хранилище отдаёт копию списка, поэтому вызывающий код не может
     * изменить внутреннюю коллекцию сервиса.</p>
     *
     * @return новый список всех лекарств; пустой список, если склад пуст
     */
    public ArrayList<Medicine> getAll() {
        return storage.getAll();
    }

    /**
     * Ищет лекарства указанного производителя без учёта регистра.
     *
     * @param manufacturer название производителя; {@code null} допустим
     * @return список найденных лекарств; пустой список, если ничего не найдено
     */
    public ArrayList<Medicine> findByManufacturer(String manufacturer) {
        return storage.findByManufacturer(manufacturer);
    }

    /**
     * Ищет одно лекарство по идентификатору.
     *
     * @param id идентификатор лекарства
     * @return найденный объект или {@code null}, если такого id нет
     */
    public Medicine findById(int id) {
        return storage.findById(id);
    }

    /**
     * Возвращает количество лекарств в хранилище.
     *
     * @return число лекарств (не упаковок)
     */
    public int count() {
        return storage.count();
    }

    /**
     * Считает полную стоимость склада: сумму {@code price * quantity}
     * по всем лекарствам.
     *
     * @return стоимость в сомах; 0.0 для пустого склада
     */
    public double totalStockValue() {
        return storage.totalStockValue();
    }

    /* ==================== Изменение данных (ЛР 7–8) ==================== */

    /**
     * Проверяет данные из тела запроса, не трогая настоящие лекарства.
     *
     * <p>Создаётся пробный объект {@link Medicine} тем же конструктором,
     * которым пользуется {@link #create}. Затем последовательно вызываются
     * все сеттеры: {@code setName}, {@code setManufacturer}, {@code setPrice},
     * {@code setQuantity}. Каждый сеттер возвращает {@code true}, только если
     * значение прошло правило (непустая строка, цена и количество не меньше 0).
     * Пробный объект нигде не сохраняется — он нужен только для проверки.</p>
     *
     * @param request данные из тела запроса
     * @return {@code true}, если все поля допустимы; иначе {@code false}
     */
    public boolean isValid(MedicineRequest request) {
        if (request == null) {
            return false;
        }
        // Пробный объект: конструктор не бросает исключений и подставляет
        // значения по умолчанию, поэтому проверка ниже безопасна.
        Medicine probe = new Medicine(
                request.name(),
                request.manufacturer(),
                request.price(),
                request.quantity()
        );
        // Проверяем каждое поле отдельно; && останавливается на первом false.
        return probe.setName(request.name())
                && probe.setManufacturer(request.manufacturer())
                && probe.setPrice(request.price())
                && probe.setQuantity(request.quantity());
    }

    /**
     * Создаёт лекарство из данных запроса и добавляет его в хранилище.
     *
     * <p>Сначала вызывается {@link #isValid}: при неверных данных объект
     * не создаётся и не сохраняется. Хранилище само выдаёт уникальный id.</p>
     *
     * @param request данные нового лекарства
     * @return созданное лекарство с присвоенным id или {@code null},
     *         если данные неверны
     */
    public Medicine create(MedicineRequest request) {
        if (!isValid(request)) {
            return null;
        }
        Medicine medicine = new Medicine(
                request.name(),
                request.manufacturer(),
                request.price(),
                request.quantity()
        );
        return storage.add(medicine);
    }

    /**
     * Изменяет существующее лекарство целиком.
     *
     * <p>Порядок важен: сначала проверяются данные, и только потом вызываются
     * сеттеры. Если данные неверны, метод возвращает {@code false} и объект
     * остаётся без изменений — частичного обновления не бывает.</p>
     *
     * <p>Поле {@code prescription} не меняется: у него нет сеттера, его
     * изменяет только действие {@link #sell(Medicine, int)}.</p>
     *
     * @param medicine существующее лекарство (найдено контроллером по id)
     * @param request  новые данные
     * @return {@code true}, если данные верны и объект изменён;
     *         {@code false}, если данные неверны
     */
    public boolean update(Medicine medicine, MedicineRequest request) {
        if (!isValid(request)) {
            return false;
        }
        medicine.setName(request.name());
        medicine.setManufacturer(request.manufacturer());
        medicine.setPrice(request.price());
        medicine.setQuantity(request.quantity());
        return true;
    }

    /**
     * Удаляет лекарство по идентификатору.
     *
     * @param id идентификатор лекарства
     * @return {@code true}, если лекарство найдено и удалено;
     *         {@code false}, если такого id нет
     */
    public boolean removeById(int id) {
        return storage.removeById(id);
    }

    /* ==================== Действие (ЛР 2 + ЛР 8) ==================== */

    /**
     * Продаёт указанное количество упаковок лекарства.
     *
     * <p>Это действие, а не замена данных: оно уменьшает поле
     * {@code quantity}. Правила проверяет сам метод {@link Medicine#sell(int)}
     * из ЛР 2–3: {@code count} должен быть больше нуля и не превышать остаток
     * на складе. Сервис только делегирует вызов, чтобы контроллер не работал
     * с полями модели напрямую.</p>
     *
     * @param medicine лекарство, найденное по id
     * @param count    количество упаковок для продажи
     * @return {@code true}, если продажа выполнена; {@code false}, если
     *         {@code count <= 0} или упаковок не хватает
     */
    public boolean sell(Medicine medicine, int count) {
        return medicine.sell(count);
    }
}
