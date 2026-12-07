package kg.kstu.pharmacy;

import java.net.URI;
import java.util.ArrayList;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Контроллер второй сущности (ЛР 10): аптеки и запрос связи
 * {@code GET /pharmacies/{id}/medicines}.
 *
 * <p>Контроллер получает оба сервиса. Это не цикл: сервисы друг друга
 * не требуют, а контроллер только пользуется ими.</p>
 */
@RestController
@Tag(name = "Аптеки", description = "Вторая сущность Pharmacy и связь «один ко многим» с лекарствами")
public class PharmacyController {

    private final PharmacyService pharmacies;
    private final MedicineService medicines;

    public PharmacyController(PharmacyService pharmacies, MedicineService medicines) {
        this.pharmacies = pharmacies;
        this.medicines = medicines;
    }

    @GetMapping("/pharmacies")
    @Operation(summary = "Все аптеки")
    public ArrayList<PharmacyResponse> getAll() {
        return PharmacyResponse.fromList(pharmacies.getAll());
    }

    @GetMapping("/pharmacies/{id}")
    @Operation(summary = "Одна аптека", description = "200 или 404 с сообщением.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Аптека найдена",
                content = @Content(schema = @Schema(implementation = PharmacyResponse.class))),
        @ApiResponse(responseCode = "404", description = "Аптека не найдена",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Object> getById(
            @Parameter(description = "id аптеки", example = "1") @PathVariable int id) {
        Pharmacy pharmacy = pharmacies.findById(id);
        if (pharmacy == null) {
            return notFound(id);                                        // 404
        }
        return ResponseEntity.ok(PharmacyResponse.from(pharmacy));      // 200
    }

    @PostMapping("/pharmacies")
    @Operation(summary = "Добавить аптеку", description = "201 + Location или 400 с сообщением.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Создана",
                content = @Content(schema = @Schema(implementation = PharmacyResponse.class))),
        @ApiResponse(responseCode = "400", description = "Неверные данные",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Object> create(@RequestBody PharmacyRequest request) {
        String error = pharmacies.check(request);
        if (error != null) {
            return ResponseEntity.badRequest().body(new ErrorResponse(error));   // 400
        }
        Pharmacy pharmacy = pharmacies.create(request);
        URI location = URI.create("/pharmacies/" + pharmacy.getId());
        return ResponseEntity.created(location).body(PharmacyResponse.from(pharmacy)); // 201
    }

    @GetMapping("/pharmacies/{id}/medicines")
    @Operation(summary = "Лекарства аптеки (запрос связи)",
            description = "Сначала проверка, что аптека есть (404). Затем краткие ответы её лекарств; "
                    + "пустой массив, если лекарств нет.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Лекарства аптеки",
                content = @Content(array = @ArraySchema(schema = @Schema(implementation = MedicineShort.class)))),
        @ApiResponse(responseCode = "404", description = "Аптека не найдена",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Object> getMedicines(
            @Parameter(description = "id аптеки", example = "1") @PathVariable int id) {
        if (pharmacies.findById(id) == null) {
            return notFound(id);                                        // 404
        }
        return ResponseEntity.ok(MedicineShort.fromList(medicines.findByPharmacy(id))); // 200
    }

    @DeleteMapping("/pharmacies/{id}")
    @Operation(summary = "Удалить аптеку (дополнительно)",
            description = "404, если аптеки нет; 400, если в ней есть лекарства; иначе 204.")
    public ResponseEntity<Object> delete(
            @Parameter(description = "id аптеки", example = "3") @PathVariable int id) {
        if (pharmacies.findById(id) == null) {
            return notFound(id);                                        // 404
        }
        int linked = medicines.findByPharmacy(id).size();
        if (linked > 0) {
            return ResponseEntity.badRequest().body(new ErrorResponse(
                    "Нельзя удалить аптеку с id " + id + ": в ней лекарств — " + linked)); // 400
        }
        pharmacies.removeById(id);
        return ResponseEntity.noContent().build();                      // 204
    }

    private ResponseEntity<Object> notFound(int id) {
        return ResponseEntity.status(404)
                .body(new ErrorResponse("Аптека с id " + id + " не найдена"));
    }
}
