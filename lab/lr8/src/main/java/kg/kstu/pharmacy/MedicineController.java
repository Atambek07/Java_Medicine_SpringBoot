package kg.kstu.pharmacy;

import java.net.URI;
import java.util.ArrayList;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Контроллер веб-API аптеки (вариант 1 — Medicine).
 *
 * <p>Относится к части <b>Controller</b> шаблона MVC. Его задача — только HTTP:
 * прочитать путь, параметры и тело запроса, вызвать метод
 * {@link MedicineService} и выбрать код ответа. Хранилища и правил здесь нет:
 * они перенесены в сервис (ЛР 8). Сервис приходит в конструктор — Spring сам
 * создаёт его и передаёт готовый объект (внедрение зависимости).</p>
 *
 * <p>Документация Swagger / OpenAPI 3 доступна по адресу:
 *   http://localhost:8080/swagger-ui.html
 *   http://localhost:8080/v3/api-docs</p>
 */
@RestController
@Tag(name = "Аптека API", description = "Веб-API аптеки: лекарства, поиск, статистика, "
        + "создание/изменение/удаление и действие sell (продажа упаковок)")
public class MedicineController {

    /** Модель приложения: хранилище, начальные данные и правила. */
    private final MedicineService service;

    /**
     * Конструктор получает сервис от Spring.
     *
     * <p>Сервис не создаётся через {@code new}: иначе у контроллера было бы
     * собственное хранилище, и данные, добавленные через POST, не были бы
     * видны другим запросам.</p>
     *
     * @param service единственный объект {@link MedicineService} приложения
     */
    public MedicineController(MedicineService service) {
        this.service = service;
    }

    /* ==================== GET (ЛР 6) ==================== */

    @GetMapping("/medicines")
    @Operation(summary = "Получить все лекарства или по производителю",
            description = "Без параметра возвращает все лекарства. " +
                          "С параметром manufacturer — только лекарства указанного производителя.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Список лекарств",
                content = @Content(schema = @Schema(implementation = Medicine.class)))
    })
    public ArrayList<Medicine> getAll(
            @Parameter(description = "Производитель для фильтрации (опционально)",
                    example = "Фармак")
            @RequestParam(required = false) String manufacturer) {
        if (manufacturer == null) {
            return service.getAll();
        }
        return service.findByManufacturer(manufacturer);
    }

    @GetMapping("/medicines/{id}")
    @Operation(summary = "Получить лекарство по id",
            description = "Возвращает лекарство с указанным id или 404, если не найдено.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Лекарство найдено",
                content = @Content(schema = @Schema(implementation = Medicine.class))),
        @ApiResponse(responseCode = "404", description = "Лекарство с таким id не найдено")
    })
    public ResponseEntity<Medicine> getById(
            @Parameter(description = "Идентификатор лекарства", example = "2")
            @PathVariable int id) {
        Medicine medicine = service.findById(id);
        if (medicine == null) {
            return ResponseEntity.notFound().build(); // 404
        }
        return ResponseEntity.ok(medicine);           // 200
    }

    @GetMapping("/medicines/stats")
    @Operation(summary = "Общая стоимость склада",
            description = "Возвращает сумму стоимости всех упаковок лекарств на складе (totalStockValue).")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Общая стоимость, число",
                content = @Content(schema = @Schema(type = "number", format = "double", example = "19450.0")))
    })
    public double stats() {
        return service.totalStockValue();
    }

    @GetMapping("/medicines/count")
    @Operation(summary = "Количество лекарств",
            description = "Возвращает количество лекарств в хранилище (метод count()).")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Количество лекарств, число",
                content = @Content(schema = @Schema(type = "integer", format = "int32", example = "5")))
    })
    public int count() {
        return service.count();
    }

    /* ==================== POST (ЛР 7–8) ==================== */

    @PostMapping("/medicines")
    @Operation(summary = "Создать лекарство",
            description = "Проверяет данные тела запроса правилами модели. " +
                          "При неверных данных возвращает 400 и ничего не создаёт. " +
                          "Иначе создаёт Medicine, добавляет в хранилище (хранилище выдаёт id) " +
                          "и возвращает 201 Created с заголовком Location и созданным объектом.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Лекарство создано",
                content = @Content(schema = @Schema(implementation = Medicine.class))),
        @ApiResponse(responseCode = "400", description = "Неверные данные: пустое название или производитель, "
                + "price < 0, quantity < 0, ошибка JSON или отсутствует тело")
    })
    public ResponseEntity<Medicine> create(
            @Parameter(description = "Данные нового лекарства (без id)",
                    required = true)
            @RequestBody MedicineRequest request) {
        Medicine medicine = service.create(request);
        if (medicine == null) {
            return ResponseEntity.badRequest().build(); // 400: данные не прошли правила
        }
        URI location = URI.create("/medicines/" + medicine.getId());
        return ResponseEntity.created(location).body(medicine); // 201 + Location
    }

    /* ==================== PUT (ЛР 7–8) ==================== */

    @PutMapping("/medicines/{id}")
    @Operation(summary = "Изменить лекарство целиком",
            description = "Сначала ищет лекарство по id: при отсутствии — 404. " +
                          "Затем проверяет данные: при неверных — 400, объект не меняется. " +
                          "При верных вызывает все сеттеры класса Medicine (кроме логического поля " +
                          "prescription, которое меняет только действие sell()) и возвращает 200 с объектом.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Лекарство изменено",
                content = @Content(schema = @Schema(implementation = Medicine.class))),
        @ApiResponse(responseCode = "404", description = "Лекарство с таким id не найдено"),
        @ApiResponse(responseCode = "400", description = "Неверные данные: пустое название или производитель, "
                + "price < 0, quantity < 0, ошибка JSON или отсутствует тело")
    })
    public ResponseEntity<Medicine> update(
            @Parameter(description = "Идентификатор лекарства", example = "3")
            @PathVariable int id,
            @Parameter(description = "Новые данные лекарства", required = true)
            @RequestBody MedicineRequest request) {
        Medicine medicine = service.findById(id);
        if (medicine == null) {
            return ResponseEntity.notFound().build(); // 404: сначала «есть ли объект»
        }
        if (!service.update(medicine, request)) {
            return ResponseEntity.badRequest().build(); // 400: данные неверны, объект не изменён
        }
        return ResponseEntity.ok(medicine);           // 200
    }

    /* ==================== DELETE (ЛР 7) ==================== */

    @DeleteMapping("/medicines/{id}")
    @Operation(summary = "Удалить лекарство",
            description = "Удаляет лекарство по id. При успехе — 204 No Content без тела. " +
                          "Если лекарства нет — 404. Повторный DELETE того же id вернёт 404.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Лекарство удалено (тела нет)"),
        @ApiResponse(responseCode = "404", description = "Лекарство с таким id не найдено")
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Идентификатор лекарства", example = "5")
            @PathVariable int id) {
        if (!service.removeById(id)) {
            return ResponseEntity.notFound().build(); // 404
        }
        return ResponseEntity.noContent().build();    // 204
    }

    /* ==================== Действие sell (ЛР 8) ==================== */

    @PostMapping("/medicines/{id}/sell")
    @Operation(summary = "Продать упаковки лекарства",
            description = "Метод-действие из ЛР 2: уменьшает количество упаковок на складе. " +
                          "Сначала ищет лекарство по id (404, если нет), затем вызывает sell(count). " +
                          "Если count <= 0 или упаковок не хватает — 400. При успехе — 200 с обновлённым объектом.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Продажа выполнена, возвращён обновлённый объект",
                content = @Content(schema = @Schema(implementation = Medicine.class))),
        @ApiResponse(responseCode = "400", description = "Действие не выполнено: count <= 0 "
                + "или на складе недостаточно упаковок; также 400, если параметр count не передан"),
        @ApiResponse(responseCode = "404", description = "Лекарство с таким id не найдено")
    })
    public ResponseEntity<Medicine> sell(
            @Parameter(description = "Идентификатор лекарства", example = "1")
            @PathVariable int id,
            @Parameter(description = "Количество упаковок для продажи, больше нуля", example = "3")
            @RequestParam int count) {
        Medicine medicine = service.findById(id);
        if (medicine == null) {
            return ResponseEntity.notFound().build(); // 404
        }
        if (!service.sell(medicine, count)) {
            return ResponseEntity.badRequest().build(); // 400: count недопустим или не хватает упаковок
        }
        return ResponseEntity.ok(medicine);            // 200 + обновлённый объект
    }
}
