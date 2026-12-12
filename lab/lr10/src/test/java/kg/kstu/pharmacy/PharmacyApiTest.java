package kg.kstu.pharmacy;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * Проверка всего веб-API по списку сдачи ЛР 10 (раздел 4 методички).
 * Каждый тест получает свежий сервер: данные в памяти, тесты не мешают друг другу.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class PharmacyApiTest {

    @Autowired
    private MockMvc mvc;

    private static String medicine(String name, String manufacturer, double price,
                                   int quantity, Integer pharmacyId) {
        String link = pharmacyId == null ? "" : ", \"pharmacyId\": " + pharmacyId;
        return "{\"name\": \"" + name + "\", \"manufacturer\": \"" + manufacturer
                + "\", \"price\": " + price + ", \"quantity\": " + quantity + link + "}";
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder b, String body) {
        return b.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    /* ---------- ЛР 6: GET ---------- */

    @Test
    void lr6_listSearchCountAndStats() throws Exception {
        mvc.perform(get("/hello")).andExpect(status().isOk());
        mvc.perform(get("/medicines")).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)));
        mvc.perform(get("/medicines").param("manufacturer", "фармак"))
                .andExpect(jsonPath("$[*].id", contains(1, 3)));
        mvc.perform(get("/medicines/count")).andExpect(content().string("5"));
        mvc.perform(get("/medicines/stats")).andExpect(jsonPath("$.totalStockValue").value(19450.0));
        mvc.perform(get("/medicines/10")).andExpect(status().isNotFound());
    }

    /* ---------- ЛР 7: POST, PUT, DELETE ---------- */

    @Test
    void lr7_createUpdateDelete() throws Exception {
        mvc.perform(json(post("/medicines"), medicine("Цитрамон", "Фармстандарт", 25, 40, 1)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/medicines/6"))
                .andExpect(jsonPath("$.id").value(6));
        mvc.perform(json(put("/medicines/6"), medicine("Цитрамон П", "Фармстандарт", 30, 10, 2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(30.0))
                .andExpect(jsonPath("$.pharmacyId").value(2));
        mvc.perform(delete("/medicines/6")).andExpect(status().isNoContent());
        mvc.perform(delete("/medicines/6")).andExpect(status().isNotFound());
        mvc.perform(json(put("/medicines/99"), medicine("X", "Y", 1, 1, 1)))
                .andExpect(status().isNotFound());
    }

    /* ---------- ЛР 8: правила и действие ---------- */

    @Test
    void lr8_sellAction() throws Exception {
        mvc.perform(post("/medicines/1/sell").param("count", "10"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.quantity").value(80));
        mvc.perform(get("/medicines/stats")).andExpect(jsonPath("$.totalStockValue").value(19000.0));
        mvc.perform(post("/medicines/1/sell").param("count", "1000")).andExpect(status().isBadRequest());
        mvc.perform(post("/medicines/1/sell").param("count", "0")).andExpect(status().isBadRequest());
        mvc.perform(post("/medicines/99/sell").param("count", "1")).andExpect(status().isNotFound());
        mvc.perform(post("/medicines/1/sell"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Не передан параметр count"));
    }

    /* ---------- ЛР 9: DTO и сообщения ---------- */

    @Test
    void lr9_shortAndDetailedResponses() throws Exception {
        mvc.perform(get("/medicines"))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Парацетамол"))
                .andExpect(jsonPath("$[0].price").value(45.0))
                .andExpect(jsonPath("$[0].manufacturer").doesNotExist())
                .andExpect(jsonPath("$[0].quantity").doesNotExist());
        mvc.perform(get("/medicines/2"))
                .andExpect(jsonPath("$.manufacturer").value("Хемофарм"))
                .andExpect(jsonPath("$.totalValue").value(3000.0))
                .andExpect(jsonPath("$.pharmacy").value("Неман"));
    }

    @Test
    void lr9_errorMessages() throws Exception {
        mvc.perform(get("/medicines/10"))
                .andExpect(jsonPath("$.error").value("Лекарство с id 10 не найдено"));
        mvc.perform(json(post("/medicines"), medicine("", "Фармак", 1, 1, 1)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Название не может быть пустым"));
        mvc.perform(json(post("/medicines"), medicine("A", " ", 1, 1, 1)))
                .andExpect(jsonPath("$.error").value("Производитель не может быть пустым"));
        mvc.perform(json(post("/medicines"), medicine("A", "B", -5, 1, 1)))
                .andExpect(jsonPath("$.error").value("Цена не может быть отрицательной"));
        mvc.perform(json(post("/medicines"), medicine("A", "B", 5, -1, 1)))
                .andExpect(jsonPath("$.error").value("Количество не может быть отрицательным"));
        mvc.perform(post("/medicines/4/sell").param("count", "500"))
                .andExpect(jsonPath("$.error", startsWith("Лекарства не хватает")));
        mvc.perform(delete("/medicines/10"))
                .andExpect(jsonPath("$.error").value("Лекарство с id 10 не найдено"));
        mvc.perform(json(post("/medicines"), "{не json"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").exists());
        mvc.perform(get("/medicines/abc"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").exists());
    }

    /* ---------- ЛР 10: вторая сущность и связь ---------- */

    @Test
    void lr10_pharmaciesAndRelation() throws Exception {
        mvc.perform(get("/pharmacies")).andExpect(jsonPath("$", hasSize(3)));
        mvc.perform(get("/pharmacies/1")).andExpect(jsonPath("$.name").value("Неман"));
        mvc.perform(get("/pharmacies/9")).andExpect(status().isNotFound());
        mvc.perform(get("/pharmacies/1/medicines")).andExpect(jsonPath("$[*].id", contains(1, 2, 3)));
        mvc.perform(get("/pharmacies/3/medicines")).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/pharmacies/9/medicines"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Аптека с id 9 не найдена"));
    }

    @Test
    void lr10_createPharmacyAndLinkMedicine() throws Exception {
        mvc.perform(json(post("/pharmacies"), "{\"name\": \"\", \"address\": \"Ош\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Название аптеки не может быть пустым"));
        mvc.perform(json(post("/pharmacies"), "{\"name\": \"Аптека Плюс\", \"address\": \"\"}"))
                .andExpect(jsonPath("$.error").value("Адрес аптеки не может быть пустым"));
        mvc.perform(json(post("/pharmacies"), "{\"name\": \"Аптека Плюс\", \"address\": \"Ош, ул. Ленина, 1\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/pharmacies/4"));

        mvc.perform(json(post("/medicines"), medicine("Цитрамон", "Фармстандарт", 25, 40, 9)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Аптека с id 9 не найдена"));
        mvc.perform(json(post("/medicines"), medicine("Цитрамон", "Фармстандарт", 25, 40, null)))
                .andExpect(status().isBadRequest());
        mvc.perform(json(post("/medicines"), medicine("Цитрамон", "Фармстандарт", 25, 40, 4)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.pharmacyId").value(4))
                .andExpect(jsonPath("$.pharmacy").value("Аптека Плюс"));
        mvc.perform(get("/pharmacies/4/medicines")).andExpect(jsonPath("$[*].id", contains(6)));
        mvc.perform(json(put("/medicines/6"), medicine("Цитрамон", "Фармстандарт", 25, 40, 9)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void lr10_deletePharmacy() throws Exception {
        mvc.perform(delete("/pharmacies/1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", containsString("в ней лекарств")));
        mvc.perform(delete("/pharmacies/3")).andExpect(status().isNoContent());
        mvc.perform(delete("/pharmacies/3")).andExpect(status().isNotFound());
    }

    /* ---------- Релиз: сайт с того же сервера ---------- */

    @Test
    void release_siteServedAndApiStillJson404() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk()).andExpect(forwardedUrl("/index.html"));
        mvc.perform(get("/index.html")).andExpect(status().isOk())
                .andExpect(content().string(containsString("<div id=\"root\">")));
        mvc.perform(get("/nope")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", containsString("не найден")));
    }
}
