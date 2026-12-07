import { useState, type FormEvent } from 'react';
import { Dialog, FormError } from './Dialog';
import { errorText } from '../api/client.ts';
import type { MedicineDetails, MedicineRequest, Pharmacy } from '../types.ts';

interface Props {
  open: boolean;
  medicine: MedicineDetails | null; // null — новое лекарство
  pharmacies: Pharmacy[];
  defaultPharmacyId: number | null;
  onSave: (body: MedicineRequest) => Promise<unknown>;
  onClose: () => void;
}

/**
 * Добавление и изменение лекарства. Правила проверяет сервер (ЛР 9: check()),
 * форма только показывает его сообщение — один источник правды.
 */
export function MedicineForm(props: Props) {
  return (
    <Dialog open={props.open} title={props.medicine ? 'Изменить лекарство' : 'Новое лекарство'} onClose={props.onClose}>
      {/* key пересоздаёт форму с чистыми полями при каждом открытии */}
      <Fields key={`${props.medicine?.id ?? 'new'}-${props.open}`} {...props} />
    </Dialog>
  );
}

function toNumber(s: string): number | null {
  const t = s.replace(/\s/g, '').replace(',', '.');
  const n = Number(t);
  return t === '' || !Number.isFinite(n) ? null : n;
}

function Fields({ medicine, pharmacies, defaultPharmacyId, onSave, onClose }: Props) {
  const [name, setName] = useState(medicine?.name ?? '');
  const [manufacturer, setManufacturer] = useState(medicine?.manufacturer ?? '');
  const [price, setPrice] = useState(medicine ? String(medicine.price) : '');
  const [quantity, setQuantity] = useState(medicine ? String(medicine.quantity) : '');
  const [pharmacyId, setPharmacyId] = useState(
    String(medicine?.pharmacyId ?? defaultPharmacyId ?? pharmacies[0]?.id ?? ''),
  );
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    // Формат числа проверяем здесь (иначе '' ушло бы как 0, 'abc' — как null),
    // а правила (цена >= 0, аптека есть) — только сервер.
    const priceNum = toNumber(price);
    const quantityNum = toNumber(quantity);
    if (priceNum === null || quantityNum === null || !Number.isInteger(quantityNum)) {
      setError(priceNum === null ? 'Цена должна быть числом, например 25 или 25,5' : 'Упаковок — целое число');
      return;
    }
    setBusy(true);
    setError(null);
    try {
      await onSave({
        name,
        manufacturer,
        price: priceNum,
        quantity: quantityNum,
        pharmacyId: Number(pharmacyId),
      });
      onClose();
    } catch (caught) {
      setError(errorText(caught));
    } finally {
      setBusy(false);
    }
  };

  return (
    <form className="form" onSubmit={submit}>
      <label className="field field--wide">
        <span>Название</span>
        <input value={name} onChange={(e) => setName(e.target.value)} data-autofocus placeholder="Цитрамон" />
      </label>
      <label className="field field--wide">
        <span>Производитель</span>
        <input value={manufacturer} onChange={(e) => setManufacturer(e.target.value)} placeholder="Фармстандарт" />
      </label>
      <label className="field">
        <span>Цена, сом</span>
        <input value={price} onChange={(e) => setPrice(e.target.value)} inputMode="decimal" placeholder="25" />
      </label>
      <label className="field">
        <span>Упаковок</span>
        <input value={quantity} onChange={(e) => setQuantity(e.target.value)} inputMode="numeric" placeholder="40" />
      </label>
      <label className="field field--wide">
        <span>Аптека</span>
        <select value={pharmacyId} onChange={(e) => setPharmacyId(e.target.value)}>
          {pharmacies.map((p) => (
            <option key={p.id} value={p.id}>
              {p.name} — {p.address}
            </option>
          ))}
        </select>
      </label>
      <FormError message={error} />
      <footer className="form__actions">
        <button type="button" className="btn btn--ghost" onClick={onClose}>
          Отмена
        </button>
        <button type="submit" className="btn btn--primary" disabled={busy}>
          {medicine ? 'Сохранить' : 'Добавить лекарство'}
        </button>
      </footer>
    </form>
  );
}
