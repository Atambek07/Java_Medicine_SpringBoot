package kg.kstu.pharmacy;

import java.util.ArrayList;

/**
 * Ответ с аптекой (ЛР 10). У аптеки всего три поля, поэтому одной записи
 * хватает и для списка, и для одного объекта.
 */
public record PharmacyResponse(int id, String name, String address) {

    public static PharmacyResponse from(Pharmacy pharmacy) {
        return new PharmacyResponse(pharmacy.getId(), pharmacy.getName(),
                pharmacy.getAddress());
    }

    public static ArrayList<PharmacyResponse> fromList(ArrayList<Pharmacy> pharmacies) {
        ArrayList<PharmacyResponse> result = new ArrayList<>();
        for (Pharmacy p : pharmacies) {
            result.add(from(p));
        }
        return result;
    }
}
