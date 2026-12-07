package kg.kstu.pharmacy;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

/**
 * Ошибки, которые Spring находит сам ещё до вызова метода контроллера:
 * нет параметра запроса, неверный JSON, буквы вместо числа, неизвестный путь.
 *
 * <p>Без этого класса Spring ответил бы своим JSON без понятного текста.
 * Здесь они приводятся к тому же виду {@code {"error": "…"}}, что и ошибки
 * контроллера (требование ЛР 9: все ответы 400 и 404 — с сообщением).</p>
 */
@RestControllerAdvice
public class ApiErrorHandler {

    /** Нет обязательного параметра, например {@code /sell} без {@code count}. */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> missingParameter(MissingServletRequestParameterException e) {
        return bad("Не передан параметр " + e.getParameterName());
    }

    /** Значение не того типа: {@code /medicines/abc} или {@code count=много}. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> wrongType(MethodArgumentTypeMismatchException e) {
        return bad("Параметр " + e.getName() + " должен быть числом");
    }

    /** Тело отсутствует или это не JSON нужного вида. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> unreadableBody(HttpMessageNotReadableException e) {
        return bad("Тело запроса отсутствует или содержит неверный JSON");
    }

    /** Неизвестный адрес. */
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ErrorResponse> noHandler(NoHandlerFoundException e) {
        return ResponseEntity.status(404)
                .body(new ErrorResponse("Адрес " + e.getRequestURL() + " не найден"));
    }

    /** Метод не поддерживается, например PATCH /medicines/1. */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> wrongMethod(HttpRequestMethodNotSupportedException e) {
        return ResponseEntity.status(405)
                .body(new ErrorResponse("Метод " + e.getMethod() + " для этого адреса не поддерживается"));
    }

    /** Тело не JSON, например Content-Type: text/plain. */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> wrongMediaType(HttpMediaTypeNotSupportedException e) {
        return ResponseEntity.status(415)
                .body(new ErrorResponse("Тело запроса должно быть JSON (Content-Type: application/json)"));
    }

    private ResponseEntity<ErrorResponse> bad(String message) {
        return ResponseEntity.badRequest().body(new ErrorResponse(message));
    }
}
