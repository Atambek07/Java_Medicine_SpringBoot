import { useState, type FormEvent } from 'react';
import { Dialog, FormError } from './Dialog';
import { errorText } from '../api/client.ts';
import type { PharmacyRequest } from '../types.ts';

interface Props {
  open: boolean;
  onSave: (body: PharmacyRequest) => Promise<unknown>;
  onClose: () => void;
}

export function PharmacyForm({ open, onSave, onClose }: Props) {
  return (
    <Dialog open={open} title="Новая аптека" onClose={onClose}>
      <Fields key={String(open)} onSave={onSave} onClose={onClose} />
    </Dialog>
  );
}

function Fields({ onSave, onClose }: Omit<Props, 'open'>) {
  const [name, setName] = useState('');
  const [address, setAddress] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    setBusy(true);
    setError(null);
    try {
      await onSave({ name, address });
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
        <input value={name} onChange={(e) => setName(e.target.value)} data-autofocus placeholder="Аптека Плюс" />
      </label>
      <label className="field field--wide">
        <span>Адрес</span>
        <input value={address} onChange={(e) => setAddress(e.target.value)} placeholder="Ош, ул. Ленина, 1" />
      </label>
      <FormError message={error} />
      <footer className="form__actions">
        <button type="button" className="btn btn--ghost" onClick={onClose}>
          Отмена
        </button>
        <button type="submit" className="btn btn--primary" disabled={busy}>
          Добавить аптеку
        </button>
      </footer>
    </form>
  );
}
