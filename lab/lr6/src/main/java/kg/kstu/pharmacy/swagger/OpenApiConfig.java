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
                        .title("Аптека API — ЛР 6 (Spring Boot, GET-запросы)")
                        .description("""
                            Веб-API аптеки на базе Spring Boot (вариант 1 — Medicine / Лекарства).
                            Эндпоинты:
                            - GET /medicines — все лекарства (или по производителю ?manufacturer=…)
                            - GET /medicines/{id} — одно лекарство по id
                            - GET /medicines/stats — общая стоимость склада
                            - GET /medicines/count — количество лекарств
                            - GET /hello — проверка работы сервера
                            """)
                        .version("1.0.0"));
    }
}
