package kg.kstu.pharmacy;

import java.util.ArrayList;
import org.springframework.stereotype.Service;

/**
 * Сервис второй сущности (ЛР 10): список аптек и счётчик id прямо в сервисе —
 * отдельный класс-хранилище для маленькой сущности не нужен.
 *
 * <p>Сервис аптек ничего не знает о лекарствах: зависимость идёт в одну
 * сторону ({@link MedicineService} → {@code PharmacyService}), иначе Spring
 * не смог бы решить, какой сервис создать первым.</p>
 */
@Service
public class PharmacyService {

    private final ArrayList<Pharmacy> pharmacies = new ArrayList<>();
    private int nextId = 1;

    /** Три начальные аптеки; в третьей пока нет лекарств. */
    public PharmacyService() {
        add(new Pharmacy("Неман", "Бишкек, пр. Чуй, 120"));
        add(new Pharmacy("Бишкек Фарм", "Бишкек, ул. Киевская, 77"));
        add(new Pharmacy("Ночная аптека", "Бишкек, ул. Токтогула, 95"));
    }

    private Pharmacy add(Pharmacy pharmacy) {
        pharmacy.setId(nextId);
        nextId++;
        pharmacies.add(pharmacy);
        return pharmacy;
    }

    /** Копия списка всех аптек. */
    public ArrayList<Pharmacy> getAll() {
        return new ArrayList<>(pharmacies);
    }

    /** Аптека по id или {@code null}. */
    public Pharmacy findById(int id) {
        for (Pharmacy p : pharmacies) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    /** Текст ошибки первого нарушенного правила или {@code null}. */
    public String check(PharmacyRequest request) {
        if (request == null) {
            return "Тело запроса пустое";
        }
        Pharmacy probe = new Pharmacy(request.name(), request.address());
        if (!probe.setName(request.name())) {
            return "Название аптеки не может быть пустым";
        }
        if (!probe.setAddress(request.address())) {
            return "Адрес аптеки не может быть пустым";
        }
        return null;
    }

    /** Создаёт аптеку; данные уже проверены {@link #check(PharmacyRequest)}. */
    public Pharmacy create(PharmacyRequest request) {
        return add(new Pharmacy(request.name(), request.address()));
    }

    /** Удаляет аптеку; {@code false}, если такого id нет. */
    public boolean removeById(int id) {
        return pharmacies.removeIf(p -> p.getId() == id);
    }
}
