package kg.kstu.pharmacy;

/**
 * Ответ с ошибкой (ЛР 9): {@code {"error": "…"}}.
 *
 * <p>Часть <b>View</b> (представление): все ответы 400 и 404 приходят
 * в одном виде, а текст объясняет, что именно пошло не так.</p>
 */
public record ErrorResponse(String error) {
}
