import { useState } from 'react';
import { Dialog, FormError } from './Dialog';
import { errorText } from '../api/client.ts';

interface Props {
  open: boolean;
  title: string;
  text: string;
  action: string;
  onConfirm: () => Promise<unknown>;
  onClose: () => void;
}

/** Подтверждение удаления; ошибку сервера (например, 400 для аптеки с лекарствами) показывает в окне. */
export function ConfirmDialog({ open, title, text, action, onConfirm, onClose }: Props) {
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const close = () => {
    setError(null);
    onClose();
  };

  const confirm = async () => {
    setBusy(true);
    setError(null);
    try {
      await onConfirm();
      close();
    } catch (caught) {
      setError(errorText(caught));
    } finally {
      setBusy(false);
    }
  };

  return (
    <Dialog open={open} title={title} onClose={close}>
      <div className="form">
        <p className="confirm__text">{text}</p>
        <FormError message={error} />
        <footer className="form__actions">
          <button type="button" className="btn btn--ghost" onClick={close} data-autofocus>
            Отмена
          </button>
          <button type="button" className="btn btn--danger" onClick={confirm} disabled={busy}>
            {action}
          </button>
        </footer>
      </div>
    </Dialog>
  );
}
