import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { api } from '../api/pharmacy.ts';
import { ApiError, errorText } from '../api/client.ts';
import type { MedicineDetails, MedicineRequest, Pharmacy, PharmacyRequest } from '../types.ts';

/** Автообновление: раз в 15 с, только пока вкладка видна. */
const REFRESH_MS = 15_000;
const SEARCH_DEBOUNCE_MS = 250;

export interface Filters {
  manufacturer: string;
  pharmacyId: number | null;
}

/**
 * Всё состояние приложения и все обращения к API.
 *
 * Список /medicines по ЛР 9 отдаёт только {id, name, price}, а таблице нужны
 * остаток и аптека. Поэтому после списка запрашиваются подробные ответы
 * /medicines/{id} параллельно.
 * shortcut: N+1 запросов; для учебного склада из десятков позиций это мгновенно,
 * для тысяч позиций нужен серверный эндпоинт со страницами подробных ответов.
 */
export function usePharmacy() {
  const [pharmacies, setPharmacies] = useState<Pharmacy[]>([]);
  const [medicines, setMedicines] = useState<MedicineDetails[]>([]);
  const [stockValue, setStockValue] = useState<number | null>(null);
  const [count, setCount] = useState<number | null>(null);
  const [visibleIds, setVisibleIds] = useState<Set<number> | null>(null);
  const [filters, setFilters] = useState<Filters>({ manufacturer: '', pharmacyId: null });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [updatedAt, setUpdatedAt] = useState<Date | null>(null);

  // Номер последней загрузки: ответы устаревших запросов отбрасываются.
  const generation = useRef(0);
  const filtersRef = useRef(filters);
  filtersRef.current = filters;

  const load = useCallback(async () => {
    const my = ++generation.current;
    const { manufacturer, pharmacyId } = filtersRef.current;
    try {
      const [all, pharmacyList, stats, total, byManufacturer, byPharmacy] = await Promise.all([
        api.medicines.list(),
        api.pharmacies.list(),
        api.medicines.stats(),
        api.medicines.count(),
        manufacturer.trim() ? api.medicines.list(manufacturer.trim()) : null,
        // 404 — аптеку удалили: фильтр сбрасывается ниже; остальные ошибки идут в баннер
        pharmacyId !== null ? api.pharmacies.medicines(pharmacyId).catch((e) => {
          if (e instanceof ApiError && e.status === 404) return null;
          throw e;
        }) : null,
      ]);
      // Лекарство могли удалить между списком и подробным запросом — такие пропускаем.
      const settled = await Promise.allSettled(all.map((m) => api.medicines.get(m.id)));
      const details: MedicineDetails[] = [];
      for (const r of settled) {
        if (r.status === 'fulfilled') details.push(r.value);
        else if (!(r.reason instanceof ApiError && r.reason.status === 404)) throw r.reason;
      }
      if (my !== generation.current) return;

      let ids = null as Set<number> | null;
      for (const part of [byManufacturer, byPharmacy]) {
        if (!part) continue;
        const next = new Set(part.map((m) => m.id));
        ids = ids ? new Set([...ids].filter((id: number) => next.has(id))) : next;
      }
      setMedicines(details);
      setPharmacies(pharmacyList);
      setStockValue(stats.totalStockValue);
      setCount(total);
      setVisibleIds(ids);
      setError(null);
      setUpdatedAt(new Date());
      // Аптеку удалили с другого устройства — сбросить фильтр.
      if (pharmacyId !== null && !pharmacyList.some((p) => p.id === pharmacyId)) {
        setFilters((f) => ({ ...f, pharmacyId: null }));
      }
    } catch (e) {
      if (my === generation.current) setError(errorText(e));
    } finally {
      if (my === generation.current) setLoading(false);
    }
  }, []);

  // Смена аптеки — сразу, ввод производителя — с задержкой.
  useEffect(() => {
    const t = setTimeout(load, filters.manufacturer ? SEARCH_DEBOUNCE_MS : 0);
    return () => clearTimeout(t);
  }, [filters, load]);

  // Автообновление и обновление при возвращении на вкладку.
  useEffect(() => {
    const tick = () => {
      if (document.visibilityState === 'visible') load();
    };
    const timer = setInterval(tick, REFRESH_MS);
    document.addEventListener('visibilitychange', tick);
    return () => {
      clearInterval(timer);
      document.removeEventListener('visibilitychange', tick);
    };
  }, [load]);

  const visible = useMemo(
    () => (visibleIds ? medicines.filter((m) => visibleIds.has(m.id)) : medicines),
    [medicines, visibleIds],
  );

  const medicinesPerPharmacy = useMemo(() => {
    const map = new Map<number, number>();
    for (const m of medicines) map.set(m.pharmacyId, (map.get(m.pharmacyId) ?? 0) + 1);
    return map;
  }, [medicines]);

  const totalPacks = useMemo(() => medicines.reduce((s, m) => s + m.quantity, 0), [medicines]);

  /** Выполнить действие и перечитать данные; ошибка пробрасывается вызывающему. */
  const run = useCallback(
    async <T,>(action: () => Promise<T>): Promise<T> => {
      const result = await action();
      await load();
      return result;
    },
    [load],
  );

  return {
    pharmacies,
    medicines,
    visible,
    stockValue,
    count,
    totalPacks,
    medicinesPerPharmacy,
    filters,
    setFilters,
    loading,
    error,
    updatedAt,
    reload: load,
    createMedicine: (body: MedicineRequest) => run(() => api.medicines.create(body)),
    updateMedicine: (id: number, body: MedicineRequest) => run(() => api.medicines.update(id, body)),
    removeMedicine: (id: number) => run(() => api.medicines.remove(id)),
    sell: (id: number, n: number) => run(() => api.medicines.sell(id, n)),
    createPharmacy: (body: PharmacyRequest) => run(() => api.pharmacies.create(body)),
    removePharmacy: (id: number) => run(() => api.pharmacies.remove(id)),
  };
}

export type PharmacyStore = ReturnType<typeof usePharmacy>;
