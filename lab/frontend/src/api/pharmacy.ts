import { request } from './client.ts';
import type {
  MedicineDetails,
  MedicineRequest,
  MedicineShort,
  Pharmacy,
  PharmacyRequest,
} from '../types.ts';

const q = (key: string, value: string | number) => `?${key}=${encodeURIComponent(String(value))}`;

/** Все эндпоинты веб-API ЛР 6–10. Пути относительны к /api (Vite-прокси на :8080). */
export const api = {
  hello: () => request<string>('/hello'),

  medicines: {
    list: (manufacturer?: string) =>
      request<MedicineShort[]>(`/medicines${manufacturer ? q('manufacturer', manufacturer) : ''}`),
    get: (id: number) => request<MedicineDetails>(`/medicines/${id}`),
    stats: () => request<{ totalStockValue: number }>('/medicines/stats'),
    count: () => request<number>('/medicines/count'),
    create: (body: MedicineRequest) =>
      request<MedicineDetails>('/medicines', { method: 'POST', body }),
    update: (id: number, body: MedicineRequest) =>
      request<MedicineDetails>(`/medicines/${id}`, { method: 'PUT', body }),
    remove: (id: number) => request<void>(`/medicines/${id}`, { method: 'DELETE' }),
    sell: (id: number, count: number) =>
      request<MedicineDetails>(`/medicines/${id}/sell${q('count', count)}`, { method: 'POST' }),
  },

  pharmacies: {
    list: () => request<Pharmacy[]>('/pharmacies'),
    create: (body: PharmacyRequest) => request<Pharmacy>('/pharmacies', { method: 'POST', body }),
    remove: (id: number) => request<void>(`/pharmacies/${id}`, { method: 'DELETE' }),
    medicines: (id: number) => request<MedicineShort[]>(`/pharmacies/${id}/medicines`),
  },
};
