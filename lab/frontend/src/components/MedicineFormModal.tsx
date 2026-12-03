import { useCallback, useEffect, useRef, useState } from 'react';
import type { Medicine, MedicineRequest } from '../types.ts';

type Mode = 'create' | 'edit';

interface MedicineFormModalProps {
  open: boolean;
  mode: Mode;
  medicine: Medicine | null;
  onSave: (request: MedicineRequest) => void;
  onClose: () => void;
  serverError: string | null;
}

export function MedicineFormModal({
  open,
  mode,
  medicine,
  onSave,
  onClose,
  serverError,
}: MedicineFormModalProps) {
  const firstField = useRef<HTMLInputElement>(null);

  const [name, setName] = useState(mode === 'edit' && medicine ? medicine.name : '');
  const [manufacturer, setManufacturer] = useState(
    mode === 'edit' && medicine ? medicine.manufacturer : ''
  );
  const [price, setPrice] = useState(
    mode === 'edit' && medicine ? String(medicine.price) : ''
  );
  const [quantity, setQuantity] = useState(
    mode === 'edit' && medicine ? String(medicine.quantity) : ''
  );

  const [errors, setErrors] = useState<Record<string, string>>({});

  // Сброс формы при смене режима/открытии.
  useEffect(() => {
    if (!open) return;
    setName(mode === 'edit' && medicine ? medicine.name : '');
    setManufacturer(mode === 'edit' && medicine ? medicine.manufacturer : '');
    setPrice(mode === 'edit' && medicine ? String(medicine.price) : '');
    setQuantity(mode === 'edit' && medicine ? String(medicine.quantity) : '');
    setErrors({});
  }, [open, mode, medicine]);

  useEffect(() => {
    if (open) {
      firstField.current?.focus();
    }
  }, [open]);

  const validate = useCallback((): boolean => {
    const next: Record<string, string> = {};
    const trimmedName = name.trim();
    const trimmedManufacturer = manufacturer.trim();

    if (trimmedName === '') {
      next.name = 'Введите название';
    }
    if (trimmedManufacturer === '') {
      next.manufacturer = 'Введите производителя';
    }

    const priceValue = Number(price);
    const quantityValue = Number(quantity);

    if (!Number.isFinite(priceValue) || priceValue < 0) {
      next.price = 'Цена должна быть не меньше 0';
    }
    if (
      !Number.isInteger(quantityValue) ||
      quantityValue < 0 ||
      quantity === ''
    ) {
      next.quantity = 'Количество — целое число >= 0';
    }

    setErrors(next);
    return Object.keys(next).length === 0;
  }, [name, manufacturer, price, quantity]);

  const handleSubmit = (event: React.FormEvent) => {
    event.preventDefault();
    if (!validate()) return;
    onSave({
      name: name.trim(),
      manufacturer: manufacturer.trim(),
      price: Number(price),
      quantity: Number(quantity),
    });
  };

  if (!open) return null;

  return (
    <div className="modal-overlay" onClick={onClose} role="presentation">
      <div
        className="modal"
        role="dialog"
        aria-modal="true"
        aria-labelledby="medicine-form-title"
        onClick={(event) => event.stopPropagation()}
      >
        <h2 id="medicine-form-title" className="modal__title">
          {mode === 'create' ? 'Новое лекарство' : 'Изменение лекарства'}
        </h2>
        <form className="modal__form" onSubmit={handleSubmit}>
          <div className="field">
            <label htmlFor="form-name">Название <span className="field__required">*</span></label>
            <input
              id="form-name"
              ref={firstField}
              type="text"
              value={name}
              onChange={(event) => setName(event.currentTarget.value)}
              aria-invalid={errors.name ? true : undefined}
              aria-describedby={errors.name ? 'form-name-error' : undefined}
            />
            {errors.name ? (
              <p id="form-name-error" className="field__error" role="alert">
                {errors.name}
              </p>
            ) : null}
          </div>
          <div className="field">
            <label htmlFor="form-manufacturer">
              Производитель <span className="field__required">*</span>
            </label>
            <input
              id="form-manufacturer"
              type="text"
              value={manufacturer}
              onChange={(event) => setManufacturer(event.currentTarget.value)}
              aria-invalid={errors.manufacturer ? true : undefined}
              aria-describedby={errors.manufacturer ? 'form-manufacturer-error' : undefined}
            />
            {errors.manufacturer ? (
              <p id="form-manufacturer-error" className="field__error" role="alert">
                {errors.manufacturer}
              </p>
            ) : null}
          </div>
          <div className="field">
            <label htmlFor="form-price">Цена (сом)</label>
            <input
              id="form-price"
              type="number"
              value={price}
              onChange={(event) => setPrice(event.currentTarget.value)}
              aria-invalid={errors.price ? true : undefined}
              aria-describedby={errors.price ? 'form-price-error' : undefined}
            />
            {errors.price ? (
              <p id="form-price-error" className="field__error" role="alert">
                {errors.price}
              </p>
            ) : null}
          </div>
          <div className="field">
            <label htmlFor="form-quantity">Количество упаковок</label>
            <input
              id="form-quantity"
              type="number"
              value={quantity}
              onChange={(event) => setQuantity(event.currentTarget.value)}
              aria-invalid={errors.quantity ? true : undefined}
              aria-describedby={errors.quantity ? 'form-quantity-error' : undefined}
            />
            {errors.quantity ? (
              <p id="form-quantity-error" className="field__error" role="alert">
                {errors.quantity}
              </p>
            ) : null}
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
              {mode === 'create' ? 'Создать' : 'Сохранить'}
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
