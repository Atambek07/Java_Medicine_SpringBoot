package kg.kstu.pharmacy;

/** Тело запроса POST /pharmacies (ЛР 10): только то, что присылает клиент. */
public record PharmacyRequest(String name, String address) {
}
