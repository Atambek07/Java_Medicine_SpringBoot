import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Юнит-тесты лабораторной работы № 4 (вариант 1) для класса MedicineStorage.
 *
 * Проверяются: сквозная нумерация id, изоляция внутреннего списка
 * через getAll(), поиск и удаление несуществующего id, поведение
 * методов варианта № 1 (findByManufacturer, totalStockValue)
 * на пустом и заполненном хранилище.
 */
class MedicineStorageTest {

    private MedicineStorage storage;    // «свежее» хранилище для каждого теста

    @BeforeEach
    void setUp() {
        // Перед каждым тестом создаём чистое хранилище — тесты не зависят друг от друга
        storage = new MedicineStorage();
    }

    @Test
    @DisplayName("При добавлении лекарствам выдаются уникальные возрастающие id: 1, 2, 3")
    void addAssignsUniqueIncrementingIds() {
        Medicine first = storage.add(new Medicine("Парацетамол", "Фармстандарт", 45.5, 100));
        Medicine second = storage.add(new Medicine("Ибупрофен", "Борисовский завод", 95.0, 5));
        Medicine third = storage.add(new Medicine("Анальгин", "Фармстандарт", 30.0, 50));

        // Счётчик nextId начинается с 1 и инкрементируется при каждом add()
        assertEquals(1, first.getId());
        assertEquals(2, second.getId());
        assertEquals(3, third.getId());
        assertEquals(3, storage.count());
    }

    @Test
    @DisplayName("getAll() возвращает копию: изменение копии не портит хранилище")
    void getAllReturnsIsolatedCopy() {
        storage.add(new Medicine("Парацетамол", "Фармстандарт", 45.5, 100));

        ArrayList<Medicine> copy = storage.getAll();

        // Проверяем, что это действительно другой список
        assertNotSame(storage.getAll(), copy);
        copy.clear();                       // «портим» внешний список

        // Внутреннее хранилище не должно пострадать
        assertEquals(1, storage.count());
    }

    @Test
    @DisplayName("findById() находит существующее и возвращает null для несуществующего id")
    void findByIdReturnsNullForMissingId() {
        Medicine added = storage.add(new Medicine("Парацетамол", "Фармстандарт", 45.5, 100));

        assertNotNull(storage.findById(1));             // тот, что добавили
        assertEquals("Парацетамол", storage.findById(1).getName());

        assertNull(storage.findById(999));              // id никогда не выдавался
        assertNull(storage.findById(-1));               // отрицательный id тоже нет
    }

    @Test
    @DisplayName("removeById() удаляет существующий и возвращает false для несуществующего")
    void removeByIdBehavior() {
        storage.add(new Medicine("Парацетамол", "Фармстандарт", 45.5, 100));
        storage.add(new Medicine("Ибупрофен", "Борисовский завод", 95.0, 5));

        assertTrue(storage.removeById(1));   // удаление успешного
        assertEquals(1, storage.count());    // остался один элемент
        assertNull(storage.findById(1));     // удалённого больше нет
        // Повторное удаление и удаление «мимо» — false
        assertFalse(storage.removeById(1));
        assertFalse(storage.removeById(999));
    }

    @Test
    @DisplayName("findByManufacturer() на пустом хранилище возвращает пустой список, а не null")
    void findByManufacturerOnEmptyStorageIsEmptyList() {
        ArrayList<Medicine> result = storage.findByManufacturer("Фармстандарт");

        // Контракт: пустой список вместо null — вызывающему можно сразу циклить
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("findByManufacturer() фильтрует по производителю без учёта регистра")
    void findByManufacturerFilters() {
        storage.add(new Medicine("Парацетамол", "Фармстандарт", 45.5, 100));
        storage.add(new Medicine("Анальгин", "Фармстандарт", 30.0, 50));
        storage.add(new Medicine("Ибупрофен", "Борисовский завод", 95.0, 5));

        // Разный регистр и лишние пробелы — всё одно и то же наименование
        assertEquals(2, storage.findByManufacturer("фармстандарт").size());
        assertEquals(1, storage.findByManufacturer("Борисовский завод").size());

        // Неизвестный производитель → пустой список
        assertTrue(storage.findByManufacturer("Pfizer").isEmpty());
    }

    @Test
    @DisplayName("totalStockValue() на пустом хранилище возвращает 0.0")
    void totalStockValueOnEmptyStorageIsZero() {
        assertEquals(0.0, storage.totalStockValue());
    }

    @Test
    @DisplayName("totalStockValue() равен сумме totalValue() всех лекарств")
    void totalStockValueSumsAllItems() {
        // 45.5 * 100 = 4550; 95.0 * 5 = 475; ожидаемая сумма = 5025.0
        storage.add(new Medicine("Парацетамол", "Фармстандарт", 45.5, 100));
        storage.add(new Medicine("Ибупрофен", "Борисовский завод", 95.0, 5));

        assertEquals(4550.0 + 475.0, storage.totalStockValue(), 1e-9);
    }

    @Test
    @DisplayName("Дубликат id не возникает: setId() каждого add() берёт актуальный nextId")
    void idsKeepGrowingAfterRemoval() {
        // После удаления id никогда не переиспользуются — счётчик только растёт
        storage.add(new Medicine("Парацетамол", "Фармстандарт", 10, 1));
        storage.removeById(1);
        Medicine added = storage.add(new Medicine("Ибупрофен", "Борисовский завод", 20, 2));

        assertEquals(2, added.getId());     // не 1: id «удалённого» не выдаётся заново
        assertEquals(1, storage.count());
    }
}
