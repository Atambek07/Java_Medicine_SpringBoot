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
 * <p>Часть <b>Controller</b> шаблона MVC: читает запрос, вызывает
 * {@link MedicineService} и выбирает код ответа. С ЛР 9 контроллер не отдаёт
 * объект модели напрямую: списки — краткие ответы {@link MedicineShort},
 * один объект — подробный {@link MedicineDetails}, ошибки 400/404 —
 * {@link ErrorResponse} с текстом на русском языке.</p>
 *
 * <p>Методы, которые могут вернуть и объект, и ошибку, имеют тип
 * {@code ResponseEntity<Object>}.</p>
 */
@RestController
@Tag(name = "Лекарства", description = "Лекарства: списки, поиск, статистика, CRUD и продажа")
public class MedicineController {

    private final MedicineService service;

    /** Spring передаёт единственный объект сервиса (внедрение зависимости). */
    public MedicineController(MedicineService service) {
        this.service = service;
    }

    /* ==================== GET (ЛР 6, ответы ЛР 9) ==================== */

    @GetMapping("/medicines")
    @Operation(summary = "Список лекарств (краткие ответы)",
            description = "Без параметра — все лекарства, с manufacturer — только этого производителя. "
                    + "Каждый элемент — краткий ответ {id, name, price}.")
    public ArrayList<MedicineShort> getAll(
            @Parameter(description = "Производитель (необязательно)", example = "Фармак")
            @RequestParam(required = false) String manufacturer) {
        if (manufacturer == null) {
            return MedicineShort.fromList(service.getAll());
        }
        return MedicineShort.fromList(service.findByManufacturer(manufacturer));
    }

    @GetMapping("/medicines/{id}")
    @Operation(summary = "Одно лекарство (подробный ответ)",
            description = "Все поля лекарства и totalValue — результат метода-расчёта totalValue().")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Лекарство найдено",
                content = @Content(schema = @Schema(implementation = MedicineDetails.class))),
        @ApiResponse(responseCode = "404", description = "Лекарство не найдено",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Object> getById(
            @Parameter(description = "id лекарства", example = "2") @PathVariable int id) {
        Medicine medicine = service.findById(id);
        if (medicine == null) {
            return notFound(id);                                       // 404
        }
        return ResponseEntity.ok(details(medicine));      // 200
    }

    @GetMapping("/medicines/stats")
    @Operation(summary = "Стоимость склада объектом",
            description = "{\"totalStockValue\": 19450.0} — сумма price * quantity всех лекарств.")
    public MedicineStats stats() {
        return new MedicineStats(service.totalStockValue());
    }

    @GetMapping("/medicines/count")
    @Operation(summary = "Количество лекарств", description = "Число лекарств в хранилище.")
    public int count() {
        return service.count();
    }

    /* ==================== POST / PUT / DELETE (ЛР 7–9) ==================== */

    @PostMapping("/medicines")
    @Operation(summary = "Создать лекарство",
            description = "Сначала check(): при нарушении правила — 400 с текстом. "
                    + "Иначе 201, заголовок Location и подробный ответ.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Создано",
                content = @Content(schema = @Schema(implementation = MedicineDetails.class))),
        @ApiResponse(responseCode = "400", description = "Неверные данные",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Object> create(@RequestBody MedicineRequest request) {
        String error = service.check(request);
        if (error != null) {
            return badRequest(error);                                  // 400
        }
        Medicine medicine = service.create(request);
        URI location = URI.create("/medicines/" + medicine.getId());
        return ResponseEntity.created(location)
                .body(details(medicine));                 // 201
    }

    @PutMapping("/medicines/{id}")
    @Operation(summary = "Изменить лекарство целиком",
            description = "Порядок проверок: сначала 404 (нет объекта), потом 400 (неверные данные).")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Изменено",
                content = @Content(schema = @Schema(implementation = MedicineDetails.class))),
        @ApiResponse(responseCode = "400", description = "Неверные данные",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Лекарство не найдено",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Object> update(
            @Parameter(description = "id лекарства", example = "3") @PathVariable int id,
            @RequestBody MedicineRequest request) {
        Medicine medicine = service.findById(id);
        if (medicine == null) {
            return notFound(id);                                       // 404
        }
        String error = service.check(request);
        if (error != null) {
            return badRequest(error);                                  // 400
        }
        service.update(medicine, request);
        return ResponseEntity.ok(details(medicine));      // 200
    }

    @DeleteMapping("/medicines/{id}")
    @Operation(summary = "Удалить лекарство", description = "204 без тела или 404 с сообщением.")
    public ResponseEntity<Object> delete(
            @Parameter(description = "id лекарства", example = "5") @PathVariable int id) {
        if (!service.removeById(id)) {
            return notFound(id);                                       // 404
        }
        return ResponseEntity.noContent().build();                     // 204
    }

    /* ==================== Действие sell (ЛР 8–9) ==================== */

    @PostMapping("/medicines/{id}/sell")
    @Operation(summary = "Продать упаковки",
            description = "404, если лекарства нет; 400 с текстом, если count <= 0 или упаковок не хватает; "
                    + "иначе 200 и подробный ответ.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Продано",
                content = @Content(schema = @Schema(implementation = MedicineDetails.class))),
        @ApiResponse(responseCode = "400", description = "Продажа невозможна",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Лекарство не найдено",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Object> sell(
            @Parameter(description = "id лекарства", example = "1") @PathVariable int id,
            @Parameter(description = "Сколько упаковок продать", example = "3") @RequestParam int count) {
        Medicine medicine = service.findById(id);
        if (medicine == null) {
            return notFound(id);                                       // 404
        }
        String error = service.sell(medicine, count);
        if (error != null) {
            return badRequest(error);                                  // 400
        }
        return ResponseEntity.ok(details(medicine));      // 200
    }

    /* ==================== Вспомогательные методы (ЛР 9) ==================== */

    /** Подробный ответ вместе с аптекой лекарства (ЛР 10). */
    private MedicineDetails details(Medicine medicine) {
        return MedicineDetails.from(medicine, service.pharmacyOf(medicine));
    }

    /** 404 с сообщением; private — Spring не делает из него запрос. */
    private ResponseEntity<Object> notFound(int id) {
        String message = "Лекарство с id " + id + " не найдено";
        return ResponseEntity.status(404).body(new ErrorResponse(message));
    }

    /** 400 с сообщением о нарушенном правиле. */
    private ResponseEntity<Object> badRequest(String message) {
        return ResponseEntity.badRequest().body(new ErrorResponse(message));
    }
}
