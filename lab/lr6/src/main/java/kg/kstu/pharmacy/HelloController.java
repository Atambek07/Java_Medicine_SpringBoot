package kg.kstu.pharmacy;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Первый контроллер по разделам 1.4 методички.
 * Проверка, что сервер запустился и принимает запросы.
 */
@RestController
public class HelloController {

    @GetMapping("/hello")
    public String hello() {
        return "Привет! Сервер аптеки работает.";
    }
}
