import {
  useCallback,
  useEffect,
  useRef,
  useState,
  type Dispatch,
  type SetStateAction,
} from 'react';
import { medicinesApi } from '../api/medicines.ts';
import type { Medicine, MedicineRequest } from '../types.ts';
import { ApiError } from '../api/client.ts';

interface PharmacyState {
  medicines: Medicine[];
  totalStockValue: number | null;
  totalCount: number | null;
  totalQuantity: number;
  loading: boolean;
  error: string | null;
}

interface PharmacyActions {
  manufacturer: string;
  setManufacturer: Dispatch<SetStateAction<string>>;
  refetch: () => Promise<void>;
  create: (request: MedicineRequest) => Promise<Medicine>;
  update: (id: number, request: MedicineRequest) => Promise<Medicine>;
  remove: (id: number) => Promise<void>;
  sell: (id: number, count: number) => Promise<Medicine>;
}

type Pharmacy = PharmacyState & PharmacyActions;

const DEBOUNCE_MS = 300;

function errorMessage(error: unknown): string {
  if (error instanceof ApiError) {
    if (error.status === 0) {
      return 'Сервер недоступен. Запустите Spring Boot на http://localhost:8080';
    }
    return `Ошибка сервера (${error.status})`;
  }
  if (error instanceof Error) {
    return error.message;
  }
  return 'Неизвестная ошибка';
}

export function usePharmacy(): Pharmacy {
  const [medicines, setMedicines] = useState<Medicine[]>([]);
  const [allMedicines, setAllMedicines] = useState<Medicine[]>([]);
  const [totalStockValue, setTotalStockValue] = useState<number | null>(null);
  const [totalCount, setTotalCount] = useState<number | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [manufacturer, setManufacturer] = useState('');

  const debounceTimer = useRef<ReturnType<typeof setTimeout> | null>(null);

  const load = useCallback(
    async (manuf: string) => {
      setLoading(true);
      setError(null);
      try {
        // Список для таблицы — с учетом текущего фильтра производителя.
        const [list, stockValue, count] = await Promise.all([
          medicinesApi.list(manuf),
          medicinesApi.stats(),
          medicinesApi.count(),
        ]);
        // Общее количество упаковок на складе считается по полному списку
        // (без фильтра), чтобы карточки отражали весь склад.
        const all = manuf ? await medicinesApi.list(null) : list;
        setAllMedicines(all);
        setMedicines(list);
        setTotalStockValue(stockValue);
        setTotalCount(count);
      } catch (caught) {
        setError(errorMessage(caught));
      } finally {
        setLoading(false);
      }
    },
    []
  );

  // Первичная загрузка.
  useEffect(() => {
    load('');
  }, [load]);

  // Поиск по производителю с дебаунсом 300 мс.
  useEffect(() => {
    if (debounceTimer.current !== null) {
      clearTimeout(debounceTimer.current);
    }
    debounceTimer.current = setTimeout(() => {
      load(manufacturer);
    }, DEBOUNCE_MS);
    return () => {
      if (debounceTimer.current !== null) {
        clearTimeout(debounceTimer.current);
      }
    };
  }, [load, manufacturer]);

  const refetch = useCallback(() => load(manufacturer), [load, manufacturer]);

  const create = useCallback(
    async (request: MedicineRequest) => {
      const created = await medicinesApi.create(request);
      await load(manufacturer);
      return created;
    },
    [load, manufacturer]
  );

  const update = useCallback(
    async (id: number, request: MedicineRequest) => {
      const updated = await medicinesApi.update(id, request);
      await load(manufacturer);
      return updated;
    },
    [load, manufacturer]
  );

  const remove = useCallback(
    async (id: number) => {
      await medicinesApi.remove(id);
      await load(manufacturer);
    },
    [load, manufacturer]
  );

  const sell = useCallback(
    async (id: number, count: number) => {
      const updated = await medicinesApi.sell(id, count);
      await load(manufacturer);
      return updated;
    },
    [load, manufacturer]
  );

  const totalQuantity = allMedicines.reduce((sum, item) => sum + item.quantity, 0);

  return {
    medicines,
    totalStockValue,
    totalCount,
    totalQuantity,
    loading,
    error,
    manufacturer,
    setManufacturer,
    refetch,
    create,
    update,
    remove,
    sell,
  };
}
