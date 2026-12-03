package kg.kstu.pharmacy.swagger;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Конфигурация Swagger / OpenAPI 3.
 * Документация доступна по адресу:
 *   http://localhost:8080/swagger-ui.html
 *   http://localhost:8080/v3/api-docs (JSON спецификация)
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI pharmacyOpenAPI() {
        return new OpenAPI()
                .addServersItem(new Server().url("http://localhost:8080"))
                .info(new Info()
                        .title("Аптека API — ЛР 8 (сервис и правила модели)")
                        .description("""
                            Веб-API аптеки на базе Spring Boot (вариант 1 — Medicine / Лекарства).
                            Хранилище, начальные данные и правила перенесены из контроллера
                            в сервис MedicineService (@Service), контроллер получает его
                            через конструктор. Неверные данные возвращают 400.

                            Эндпоинты:
                            - GET /medicines — все лекарства (или по производителю ?manufacturer=…)
                            - GET /medicines/{id} — одно лекарство по id
                            - GET /medicines/stats — общая стоимость склада
                            - GET /medicines/count — количество лекарств
                            - POST /medicines — создать лекарство (201, 400 при неверных данных)
                            - PUT /medicines/{id} — изменить лекарство (200, 404, 400)
                            - DELETE /medicines/{id} — удалить лекарство (204 или 404)
                            - POST /medicines/{id}/sell?count=3 — продать упаковки (200, 400, 404)
                            - GET /hello — проверка работы сервера
                            """)
                        .version("1.0.0"));
    }
}
