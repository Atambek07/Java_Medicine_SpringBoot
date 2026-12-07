/** Краткий ответ ЛР 9: лекарство в списке. */
export interface MedicineShort {
  id: number;
  name: string;
  price: number;
}

/** Подробный ответ ЛР 9–10: одно лекарство. */
export interface MedicineDetails {
  id: number;
  name: string;
  manufacturer: string;
  price: number;
  quantity: number;
  prescription: boolean;
  totalValue: number;
  pharmacyId: number;
  pharmacy: string;
}

/** Тело POST/PUT /medicines (ЛР 7, связь — ЛР 10). */
export interface MedicineRequest {
  name: string;
  manufacturer: string;
  price: number;
  quantity: number;
  pharmacyId: number;
}

/** Аптека (ЛР 10). */
export interface Pharmacy {
  id: number;
  name: string;
  address: string;
}

export interface PharmacyRequest {
  name: string;
  address: string;
}
