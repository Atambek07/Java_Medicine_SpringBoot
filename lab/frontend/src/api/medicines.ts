import { request } from './client.ts';
import type { Medicine, MedicineRequest } from '../types.ts';

const BASE_PATH = '/medicines';

function buildQuery(params: Record<string, string | number | null | undefined>): string {
  const pairs: string[] = [];
  for (const [key, value] of Object.entries(params)) {
    if (value === null || value === undefined || value === '') continue;
    pairs.push(`${encodeURIComponent(key)}=${encodeURIComponent(String(value))}`);
  }
  return pairs.length > 0 ? `?${pairs.join('&')}` : '';
}

/**
 * Клиент API лекарств. Все пути relativны к базовому URL (по умолчанию /api),
 * который в разработке проксируется на http://localhost:8080.
 */
export const medicinesApi = {
  /** GET /medicines?manufacturer= */
  list: (manufacturer?: string | null) =>
    request<Medicine[]>(`${BASE_PATH}${buildQuery({ manufacturer })}`),

  /** GET /medicines/{id} */
  get: (id: number) => request<Medicine>(`${BASE_PATH}/${id}`),

  /** GET /medicines/stats -> число */
  stats: () =>
    request<number>(`${BASE_PATH}/stats`).then((value) =>
      typeof value === 'number' ? value : Number(value)
    ),

  /** GET /medicines/count -> число */
  count: () =>
    request<number>(`${BASE_PATH}/count`).then((value) =>
      typeof value === 'number' ? value : Number(value)
    ),

  /** GET /hello */
  hello: () => request<{ message?: string }>(`/hello`),

  /** POST /medicines (тело MedicineRequest) -> 201 Medicine */
  create: (body: MedicineRequest) => request<Medicine>(BASE_PATH, { method: 'POST', body }),

  /** PUT /medicines/{id} -> 200 Medicine */
  update: (id: number, body: MedicineRequest) =>
    request<Medicine>(`${BASE_PATH}/${id}`, { method: 'PUT', body }),

  /** DELETE /medicines/{id} -> 204 */
  remove: (id: number) => request<void>(`${BASE_PATH}/${id}`, { method: 'DELETE' }),

  /** POST /medicines/{id}/sell?count=N -> 200 Medicine */
  sell: (id: number, count: number) =>
    request<Medicine>(`${BASE_PATH}/${id}/sell${buildQuery({ count })}`, {
      method: 'POST',
    }),
};
