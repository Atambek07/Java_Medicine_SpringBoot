import { useCallback, useEffect, useRef, useState } from 'react';
import type { Medicine } from '../types.ts';
import { formatQuantity } from '../utils/format.ts';

interface SellModalProps {
  open: boolean;
  medicine: Medicine | null;
  onSell: (count: number) => void;
  onClose: () => void;
  serverError: string | null;
}

export function SellModal({
  open,
  medicine,
  onSell,
  onClose,
  serverError,
}: SellModalProps) {
  const countField = useRef<HTMLInputElement>(null);

  const [count, setCount] = useState('');
  const [errors, setErrors] = useState<Record<string, string>>({});

  const remaining = medicine ? medicine.quantity : 0;

  useEffect(() => {
    if (!open) return;
    setCount('');
    setErrors({});
    countField.current?.focus();
  }, [open, medicine]);

  const setCountValue = useCallback((value: string) => {
    setCount(value);
    setErrors({});
  }, []);

  const validate = useCallback((): boolean => {
    const next: Record<string, string> = {};
    const value = Number(count);
    if (count === '' || !Number.isInteger(value) || value < 1 || value > remaining) {
      next.count = `Укажите число от 1 до ${remaining}`;
    }
    setErrors(next);
    return Object.keys(next).length === 0;
  }, [count, remaining]);

  const handleSubmit = (event: React.FormEvent) => {
    event.preventDefault();
    if (!validate()) return;
    onSell(Number(count));
  };

  const handleQuick = (value: number) => {
    setCount(String(value));
    setErrors({});
  };

  if (!open) return null;

  return (
    <div className="modal-overlay" onClick={onClose} role="presentation">
      <div
        className="modal"
        role="dialog"
        aria-modal="true"
        aria-labelledby="sell-modal-title"
        onClick={(event) => event.stopPropagation()}
      >
        <h2 id="sell-modal-title" className="modal__title">
          Продажа: {medicine ? medicine.name : ''}
        </h2>
        <p className="sell__remaining">
          Остаток на складе: <strong>{formatQuantity(remaining)}</strong> уп.
        </p>
        <form className="modal__form" onSubmit={handleSubmit}>
          <div className="field">
            <label htmlFor="sell-count">Количество к продаже</label>
            <input
              id="sell-count"
              ref={countField}
              type="number"
              value={count}
              onChange={(event) => setCountValue(event.currentTarget.value)}
              min="1"
              max={remaining}
              aria-invalid={errors.count ? true : undefined}
              aria-describedby={errors.count ? 'sell-count-error' : undefined}
            />
            {errors.count ? (
              <p id="sell-count-error" className="field__error" role="alert">
                {errors.count}
              </p>
            ) : null}
          </div>
          <div className="field field--buttons">
            <span className="field__label">Быстро:</span>
            <button type="button" className="button button--small" onClick={() => handleQuick(1)}>
              1
            </button>
            <button type="button" className="button button--small" onClick={() => handleQuick(5)}>
              5
            </button>
            <button type="button" className="button button--small" onClick={() => handleQuick(10)}>
              10
            </button>
            <button
              type="button"
              className="button button--small"
              onClick={() => handleQuick(remaining)}
              disabled={remaining < 1}
            >
              Весь остаток
            </button>
          </div>
          {serverError ? (
            <p className="field__error field__error--server" role="alert">
              {serverError}
            </p>
          ) : null}
          <div className="modal__actions">
            <button type="button" className="button button--ghost" onClick={onClose}>
              Отмена
            </button>
            <button type="submit" className="button">
              Продать
            </button>
          </div>
        </form>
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
