package kg.kstu.pharmacy;

/**
 * Сущность «Лекарство» лабораторной работы № 4 (вариант 1).
 * Перенесена из ЛР 4; в ЛР 10 добавлено поле связи pharmacyId.
 *
 * Хранит уникальный идентификатор (id), название, производителя,
 * цену и количество упаковок на складе. Умеет вычислять полную
 * стоимость своих запасов (totalValue()).
 */
public class Medicine {
    private int id;                 // уникальный идентификатор (выдаётся хранилищем)
    private String name;            // название
    private String manufacturer;    // производитель
    private double price;           // цена упаковки, сом
    private int quantity;           // упаковок на складе
    private boolean prescription;   // отпускается по рецепту
    private int pharmacyId;         // ЛР 10: id аптеки (связь «один ко многим»)

    /** Конструктор с явным id (используется хранилищем при добавлении). */
    public Medicine(int id, String name, String manufacturer, double price,
                    int quantity) {
        this.id = id;
        if (!setName(name)) {
            this.name = "не указано";
        }
        if (!setManufacturer(manufacturer)) {
            this.manufacturer = "не указано";
        }
        if (!setPrice(price)) {
            this.price = 0;         // нижняя граница правила: price >= 0
        }
        if (!setQuantity(quantity)) {
            this.quantity = 0;      // нижняя граница правила: quantity >= 0
        }
        this.prescription = false;
    }

    /** Конструктор без id: id = 0, настоящее значение выдаст MedicineStorage.add(). */
    public Medicine(String name, String manufacturer, double price,
                    int quantity) {
        if (!setName(name)) {
            this.name = "не указано";
        }
        if (!setManufacturer(manufacturer)) {
            this.manufacturer = "не указано";
        }
        if (!setPrice(price)) {
            this.price = 0;         // нижняя граница правила: price >= 0
        }
        if (!setQuantity(quantity)) {
            this.quantity = 0;      // нижняя граница правила: quantity >= 0
        }
        this.prescription = false;
    }

    public int getId() {
        return id;
    }

    // Сеттер для id без проверок: уникальность контролирует хранилище
    public void setId(int id) {
        this.id = id;
    }

    public int getPharmacyId() {
        return pharmacyId;
    }

    // ЛР 10: сеттер связи без проверки, как у id. Существует ли аптека,
    // лекарство знать не может — это правило сервиса (MedicineService.check).
    public void setPharmacyId(int pharmacyId) {
        this.pharmacyId = pharmacyId;
    }

    public String getName() {
        return name;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    // Поля типа boolean дают геттер isИмяПоля()
    public boolean isPrescription() {
        return prescription;
    }

    public boolean setName(String name) {
        if (name == null || name.isBlank()) {
            return false;           // пустое название
        }
        this.name = name;
        return true;
    }

    public boolean setManufacturer(String manufacturer) {
        if (manufacturer == null || manufacturer.isBlank()) {
            return false;           // пустой производитель
        }
        this.manufacturer = manufacturer;
        return true;
    }

    public boolean setPrice(double price) {
        if (price < 0) {
            return false;           // цена не может быть отрицательной
        }
        this.price = price;
        return true;
    }

    public boolean setQuantity(int quantity) {
        if (quantity < 0) {
            return false;           // количество не может быть отрицательным
        }
        this.quantity = quantity;
        return true;
    }

    // Продаёт count упаковок, если их хватает на складе
    public boolean sell(int count) {
        if (count <= 0 || count > quantity) {
            return false;   // count недопустим или на складе недостаточно
        }
        quantity -= count;
        return true;
    }

    // Стоимость всех упаковок на складе
    public double totalValue() {
        return price * quantity;
    }

    @Override
    public String toString() {
        // Формат ЛР № 4: «#id Название — Производитель, ...»
        return "#" + id + " " + name + " — " + manufacturer
                + ", цена: " + price
                + " сом, на складе: " + quantity + " уп., по рецепту: "
                + (prescription ? "да" : "нет") + ", аптека: " + pharmacyId;
    }
}
