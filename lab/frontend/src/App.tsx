import { useCallback, useEffect, useState } from 'react';
import { medicinesApi } from './api/medicines.ts';
import { ApiError } from './api/client.ts';
import { usePharmacy } from './hooks/usePharmacy.ts';
import { ToastStack, toast } from './components/ToastStack';
import { Header } from './components/Header';
import { StatsCards } from './components/StatsCards';
import { SearchBar } from './components/SearchBar';
import { MedicineTable } from './components/MedicineTable';
import { MedicineFormModal } from './components/MedicineFormModal';
import { SellModal } from './components/SellModal';
import { ConfirmDialog } from './components/ConfirmDialog';
import { EmptyState } from './components/EmptyState';
import { ErrorBanner } from './components/ErrorBanner';
import { Spinner } from './components/Spinner';
import type { Medicine, MedicineRequest } from './types.ts';
import './styles.css';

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

function App() {
  const {
    medicines,
    totalStockValue,
    totalCount,
    totalQuantity,
    loading,
    error,
    manufacturer,
    setManufacturer,
    refetch,
    create: createMedicine,
    update: updateMedicine,
    remove: removeMedicine,
    sell: sellMedicine,
  } = usePharmacy();

  const [apiOnline, setApiOnline] = useState<boolean | null>(null);
  const [apiChecking, setApiChecking] = useState(false);

  const [formOpen, setFormOpen] = useState(false);
  const [formMode, setFormMode] = useState<'create' | 'edit'>('create');
  const [formMedicine, setFormMedicine] = useState<Medicine | null>(null);
  const [formError, setFormError] = useState<string | null>(null);

  const [sellOpen, setSellOpen] = useState(false);
  const [sellMedicineState, setSellMedicine] = useState<Medicine | null>(null);
  const [sellError, setSellError] = useState<string | null>(null);

  const [confirmOpen, setConfirmOpen] = useState(false);
  const [confirmMedicine, setConfirmMedicine] = useState<Medicine | null>(null);

  // Проверка доступности API при монтировании.
  useEffect(() => {
    let cancelled = false;
    (async () => {
      setApiChecking(true);
      try {
        await medicinesApi.hello();
        if (!cancelled) setApiOnline(true);
      } catch {
        if (!cancelled) setApiOnline(false);
      } finally {
        if (!cancelled) setApiChecking(false);
      }
    })();
    return () => {
      cancelled = true;
    };
  }, []);

  const checkApi = useCallback(async () => {
    setApiChecking(true);
    try {
      await medicinesApi.hello();
      setApiOnline(true);
    } catch {
      setApiOnline(false);
    } finally {
      setApiChecking(false);
    }
  }, []);

  const handleAdd = () => {
    setFormMode('create');
    setFormMedicine(null);
    setFormError(null);
    setFormOpen(true);
  };

  const handleEdit = (medicine: Medicine) => {
    setFormMode('edit');
    setFormMedicine(medicine);
    setFormError(null);
    setFormOpen(true);
  };

  const handleSellOpen = (medicine: Medicine) => {
    setSellMedicine(medicine);
    setSellError(null);
    setSellOpen(true);
  };

  const handleDeleteOpen = (medicine: Medicine) => {
    setConfirmMedicine(medicine);
    setConfirmOpen(true);
  };

  const handleFormSave = async (request: MedicineRequest) => {
    setFormError(null);
    try {
      if (formMode === 'create') {
        await createMedicine(request);
        toast('Лекарство создано', 'success');
      } else {
        if (!formMedicine) return;
        await updateMedicine(formMedicine.id, request);
        toast('Лекарство изменено', 'success');
      }
      setFormOpen(false);
    } catch (caught) {
      const err = caught as ApiError;
      if (err.status === 400) {
        setFormError('Неверные данные: проверьте заполнение полей.');
      } else {
        const message = errorMessage(caught);
        setFormError(message);
        toast(message, 'error');
      }
    }
  };

  const handleSell = async (count: number) => {
    const medicine = sellMedicineState;
    if (!medicine) return;
    setSellError(null);
    try {
      await sellMedicine(medicine.id, count);
      toast(`Продано ${count} уп. «${medicine.name}»`, 'success');
      setSellOpen(false);
    } catch (caught) {
      const err = caught as ApiError;
      if (err.status === 400) {
        setSellError('Невозможно продать указанное количество.');
      } else if (err.status === 404) {
        setSellError('Лекарство не найдено.');
      } else {
        const message = errorMessage(caught);
        setSellError(message);
        toast(message, 'error');
      }
    }
  };

  const handleConfirmDelete = async () => {
    const medicine = confirmMedicine;
    if (!medicine) return;
    setConfirmOpen(false);
    try {
      await removeMedicine(medicine.id);
      toast('Лекарство удалено', 'success');
    } catch (caught) {
      const err = caught as ApiError;
      if (err.status === 404) {
        toast('Уже удалено', 'info');
      } else {
        toast(errorMessage(caught), 'error');
      }
      await refetch();
    }
  };

  const handleRetry = () => {
    refetch();
  };

  return (
    <ToastStack>
      <Header
        apiOnline={apiOnline}
        apiChecking={apiChecking}
        onCheckApi={checkApi}
      />
      <main className="page">
        <StatsCards
          totalStockValue={totalStockValue}
          totalCount={totalCount}
          totalQuantity={totalQuantity}
        />
        <SearchBar
          value={manufacturer}
          onChange={setManufacturer}
          onReset={() => setManufacturer('')}
          onAdd={handleAdd}
          shown={medicines.length}
          total={totalCount}
        />
        <div className="list-wrap">
          {loading ? (
            <div className="loader" role="status" aria-label="Загрузка…">
              <Spinner />
            </div>
          ) : error ? (
            <ErrorBanner message={error} onRetry={handleRetry} />
          ) : medicines.length === 0 ? (
            <EmptyState message={manufacturer ? 'Ничего не найдено' : 'Лекарств нет'} />
          ) : (
            <MedicineTable
              medicines={medicines}
              onSell={handleSellOpen}
              onEdit={handleEdit}
              onDelete={handleDeleteOpen}
            />
          )}
        </div>
      </main>

      <MedicineFormModal
        open={formOpen}
        mode={formMode}
        medicine={formMedicine}
        onSave={handleFormSave}
        onClose={() => setFormOpen(false)}
        serverError={formError}
      />
      <SellModal
        open={sellOpen}
        medicine={sellMedicineState}
        onSell={handleSell}
        onClose={() => setSellOpen(false)}
        serverError={sellError}
      />
      <ConfirmDialog
        open={confirmOpen}
        medicine={confirmMedicine}
        onConfirm={handleConfirmDelete}
        onClose={() => setConfirmOpen(false)}
      />
    </ToastStack>
  );
}

export default App;
