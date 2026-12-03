export interface Medicine {
  id: number;
  name: string;
  manufacturer: string;
  price: number;
  quantity: number;
  prescription: boolean;
}

export interface MedicineRequest {
  name: string;
  manufacturer: string;
  price: number;
  quantity: number;
}
