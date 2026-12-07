import { useState, type FormEvent } from 'react';
import { Dialog, FormError } from './Dialog';
import { errorText } from '../api/client.ts';
import { formatMoney, formatInt } from '../utils/format.ts';
import type { MedicineDetails } from '../types.ts';

interface Props {
  medicine: MedicineDetails | null;
  onSell: (count: number) => Promise<unknown>;
  onClose: () => void;
}

/** Действие ЛР 8: POST /medicines/{id}/sell?count=N. */
export function SellDialog({ medicine, onSell, onClose }: Props) {
  return (
    <Dialog open={medicine !== null} title="Продажа" onClose={onClose}>
      {medicine && <Fields key={medicine.id} medicine={medicine} onSell={onSell} onClose={onClose} />}
    </Dialog>
  );
}

function Fields({ medicine, onSell, onClose }: Props & { medicine: MedicineDetails }) {
  const [count, setCount] = useState('1');
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const n = Number(count);
  const valid = Number.isInteger(n) && n > 0;

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    setBusy(true);
    setError(null);
    try {
      await onSell(n);
      onClose();
    } catch (caught) {
      setError(errorText(caught));
    } finally {
      setBusy(false);
    }
  };

  return (
    <form className="form" onSubmit={submit}>
      <p className="sell__what">
        <strong>{medicine.name}</strong>, на складе {formatInt(medicine.quantity)} уп.
      </p>
      <label className="field field--wide">
        <span>Сколько упаковок продать</span>
        <input value={count} onChange={(e) => setCount(e.target.value)} inputMode="numeric" data-autofocus />
      </label>
      <div className="chips" role="group" aria-label="Быстрый выбор">
        {[1, 5, 10].map((v) => (
          <button key={v} type="button" className="chip" onClick={() => setCount(String(v))}>
            {v}
          </button>
        ))}
        <button type="button" className="chip" onClick={() => setCount(String(medicine.quantity))}>
          Все
        </button>
      </div>
      {valid && (
        <p className="sell__sum">
          К оплате <strong>{formatMoney(n * medicine.price)}</strong>
          {n <= medicine.quantity && <>, останется {formatInt(medicine.quantity - n)} уп.</>}
        </p>
      )}
      <FormError message={error} />
      <footer className="form__actions">
        <button type="button" className="btn btn--ghost" onClick={onClose}>
          Отмена
        </button>
        <button type="submit" className="btn btn--primary" disabled={busy || count === ''}>
          Продать
        </button>
      </footer>
    </form>
  );
}
