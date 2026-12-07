package kg.kstu.pharmacy;

/**
 * Данные лекарства из тела запроса: только то, что клиент имеет право прислать.
 * По одной строке Java сама создаёт поля, конструктор и методы чтения
 * name(), manufacturer(), price(), quantity() — без слова get.
 * Сеттеров у записи нет: прочитанные из запроса данные не меняются.
 * Если в теле есть лишние поля (например, "id"), Spring их пропускает.
 *
 * Компоненты совпадают с параметрами конструктора Medicine(String, String, double, int)
 * из ЛР 3/4 в том же порядке и с теми же типами.
 *
 * ЛР 10: добавлен компонент pharmacyId — id аптеки. Если его нет в теле,
 * Java подставит 0, аптеки с id 0 нет, и сервис ответит 400.
 */
public record MedicineRequest(String name, String manufacturer, double price, int quantity,
        int pharmacyId) {
}
