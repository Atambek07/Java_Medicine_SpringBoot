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
                        .title("Аптека API — ЛР 9 (представление: DTO и сообщения об ошибках)")
                        .description("""
                            Веб-API аптеки на Spring Boot (вариант 1 — Medicine).
                            Списки возвращают краткие ответы MedicineShort {id, name, price},
                            один объект — подробный MedicineDetails со всеми полями и totalValue.
                            Ошибки 400 и 404 приходят как {"error": "…"} с текстом на русском.
                            """)
                        .version("1.0.0"));
    }
}
