package kg.kstu.pharmacy;

/**
 * Вторая сущность (ЛР 10, вариант 1): аптека.
 *
 * <p>Обычный класс модели по правилам ЛР 3: закрытые поля, геттеры,
 * сеттеры с проверкой, конструктор через сеттеры. Список лекарств аптека
 * не хранит: связь «один ко многим» хранится в лекарстве (поле
 * {@code pharmacyId}), а лекарства аптеки находятся поиском.</p>
 */
public class Pharmacy {
    private int id;             // выдаёт PharmacyService
    private String name;        // название, не пустое
    private String address;     // адрес, не пустой

    public Pharmacy(String name, String address) {
        if (!setName(name)) {
            this.name = "не указано";
        }
        if (!setAddress(address)) {
            this.address = "не указано";
        }
    }

    public int getId() {
        return id;
    }

    // Сеттер id без проверки: уникальность контролирует сервис
    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public boolean setName(String name) {
        if (name == null || name.isBlank()) {
            return false;
        }
        this.name = name;
        return true;
    }

    public boolean setAddress(String address) {
        if (address == null || address.isBlank()) {
            return false;
        }
        this.address = address;
        return true;
    }

    @Override
    public String toString() {
        return "#" + id + " " + name + " — " + address;
    }
}
