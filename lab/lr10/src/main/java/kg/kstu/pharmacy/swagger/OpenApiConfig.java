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
                        .title("Аптека API — ЛР 10 (вторая сущность и связь, сдача проекта)")
                        .description("""
                            Итоговый веб-API аптеки на Spring Boot (вариант 1 — Medicine, ЛР 6–10).
                            Лекарства: краткие ответы в списках, подробные — для одного объекта
                            (totalValue, pharmacyId, pharmacy). Аптеки Pharmacy связаны с лекарствами
                            «один ко многим» через поле pharmacyId; запрос связи —
                            GET /pharmacies/{id}/medicines. Ошибки 400/404 — {"error": "…"}.
                            """)
                        .version("1.0.0"));
    }
}
