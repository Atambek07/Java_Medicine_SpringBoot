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
 * Эндпоинты ЛР 6 (GET) и новые эндпоинты ЛР 7 (POST, PUT, DELETE).
 *
 * Документация Swagger / OpenAPI 3 доступна по адресу:
 *   http://localhost:8080/swagger-ui.html
 *   http://localhost:8080/v3/api-docs
 */
@RestController
@Tag(name = "Аптека API", description = "Веб-API аптеки: лекарства, поиск, статистика, создание/изменение/удаление")
public class MedicineController {

    private final MedicineStorage storage = new MedicineStorage();

    /**
     * Конструктор заполняет хранилище 5 лекарствами.
     * Подобрано так, чтобы поиск по производителю «Фармак» находил 2 из 5 (часть, а не все).
     */
    public MedicineController() {
        storage.add(new Medicine("Парацетамол", "Фармак", 45.0, 100));
        storage.add(new Medicine("Ибупрофен", "Хемофарм", 60.0, 50));
        storage.add(new Medicine("Амоксициллин", "Фармак", 120.0, 30));
        storage.add(new Medicine("Нурофен", "Рекитт Бенкейзер", 90.0, 20));
        storage.add(new Medicine("Аспирин", "Байер", 35.0, 200));
        storage.findById(1).sell(10);  // одно лекарство частично продано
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
            return storage.getAll();
        }
        return storage.findByManufacturer(manufacturer);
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
        Medicine medicine = storage.findById(id);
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
        return storage.totalStockValue();
    }

    @GetMapping("/medicines/count")
    @Operation(summary = "Количество лекарств",
            description = "Возвращает количество лекарств в хранилище (метод count()).")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Количество лекарств, число",
                content = @Content(schema = @Schema(type = "integer", format = "int32", example = "5")))
    })
    public int count() {
        return storage.count();
    }

    /* ==================== POST (ЛР 7) ==================== */

    @PostMapping("/medicines")
    @Operation(summary = "Создать лекарство",
            description = "Создаёт новый объект Medicine из данных тела запроса, " +
                          "добавляет в хранилище (хранилище выдаёт id) и возвращает 201 Created " +
                          "с заголовком Location и созданным объектом в теле.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Лекарство создано",
                content = @Content(schema = @Schema(implementation = Medicine.class))),
        @ApiResponse(responseCode = "400", description = "Неверное тело запроса (ошибка JSON или отсутствует тело)")
    })
    public ResponseEntity<Medicine> create(
            @Parameter(description = "Данные нового лекарства (без id)",
                    required = true)
            @RequestBody MedicineRequest request) {
        Medicine medicine = new Medicine(
                request.name(),
                request.manufacturer(),
                request.price(),
                request.quantity()
        );
        storage.add(medicine);  // хранилище выдаёт уникальный id
        URI location = URI.create("/medicines/" + medicine.getId());
        return ResponseEntity.created(location).body(medicine); // 201 + Location
    }

    /* ==================== PUT (ЛР 7) ==================== */

    @PutMapping("/medicines/{id}")
    @Operation(summary = "Изменить лекарство целиком",
            description = "Находит лекарство по id. При отсутствии — 404. " +
                          "Иначе вызывает все сеттеры класса Medicine (кроме логического поля prescription, " +
                          "которое меняет только метод-действие sell() из ЛР 2) и возвращает 200 с объектом.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Лекарство изменено",
                content = @Content(schema = @Schema(implementation = Medicine.class))),
        @ApiResponse(responseCode = "404", description = "Лекарство с таким id не найдено"),
        @ApiResponse(responseCode = "400", description = "Неверное тело запроса")
    })
    public ResponseEntity<Medicine> update(
            @Parameter(description = "Идентификатор лекарства", example = "3")
            @PathVariable int id,
            @Parameter(description = "Новые данные лекарства", required = true)
            @RequestBody MedicineRequest request) {
        Medicine medicine = storage.findById(id);
        if (medicine == null) {
            return ResponseEntity.notFound().build(); // 404
        }
        medicine.setName(request.name());
        medicine.setManufacturer(request.manufacturer());
        medicine.setPrice(request.price());
        medicine.setQuantity(request.quantity());
        // prescription (boolean) не имеет сеттера — PUT его не меняет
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
        if (!storage.removeById(id)) {
            return ResponseEntity.notFound().build(); // 404
        }
        return ResponseEntity.noContent().build();    // 204
    }
}
