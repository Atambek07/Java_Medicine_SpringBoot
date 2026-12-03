import type { Medicine } from '../types.ts';

interface ConfirmDialogProps {
  open: boolean;
  medicine: Medicine | null;
  onConfirm: () => void;
  onClose: () => void;
}

export function ConfirmDialog({
  open,
  medicine,
  onConfirm,
  onClose,
}: ConfirmDialogProps) {
  if (!open) return null;

  return (
    <div className="modal-overlay" onClick={onClose} role="presentation">
      <div
        className="modal modal--confirm"
        role="dialog"
        aria-modal="true"
        aria-labelledby="confirm-dialog-title"
        onClick={(event) => event.stopPropagation()}
      >
        <h2 id="confirm-dialog-title" className="modal__title">
          Удалить лекарство?
        </h2>
        <p className="confirm__message">
          Лекарство <strong>{medicine ? medicine.name : ''}</strong> будет
          удалено без возможности восстановления.
        </p>
        <div className="modal__actions">
          <button type="button" className="button button--ghost" onClick={onClose}>
            Отмена
          </button>
          <button type="button" className="button button--delete" onClick={onConfirm}>
            Удалить
          </button>
        </div>
        <button
          type="button"
          className="modal__close"
          onClick={onClose}
          aria-label="Закрыть"
        >
          ×
        </button>
      </div>
    </div>
  );
}
