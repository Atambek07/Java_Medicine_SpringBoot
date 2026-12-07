import type { MedicineDetails } from '../types.ts';
import { formatInt, formatMoney } from '../utils/format.ts';
import { stockLevel } from './MedicineTable';

interface Props {
  medicine: MedicineDetails | null;
  onClose: () => void;
  onSell: () => void;
  onEdit: () => void;
  onDelete: () => void;
}

const LEVEL_TEXT = { ok: 'в наличии', low: 'заканчивается', empty: 'нет на складе' } as const;

/**
 * Подробный ответ ЛР 9–10 (GET /medicines/{id}) в виде аптечной этикетки.
 */
export function MedicineLabel({ medicine, onClose, onSell, onEdit, onDelete }: Props) {
  if (!medicine) {
    return (
      <aside className="label label--empty" aria-label="Карточка лекарства">
        <p>Выберите лекарство в таблице — здесь появится его этикетка.</p>
        <p className="hint">
          <kbd>J</kbd> <kbd>K</kbd> — по строкам, <kbd>S</kbd> — продать, <kbd>E</kbd> — изменить
        </p>
      </aside>
    );
  }
  const level = stockLevel(medicine.quantity);
  return (
    <aside className="label" aria-label={`Этикетка: ${medicine.name}`}>
      <button type="button" className="icon-btn label__close" onClick={onClose} aria-label="Закрыть этикетку">
        ×
      </button>
      <div className="label__sheet">
        <p className="label__id">№ {medicine.id}</p>
        <h2 className="label__name">{medicine.name}</h2>
        <p className="label__maker">{medicine.manufacturer}</p>
        <dl className="label__grid">
          <div>
            <dt>Цена упаковки</dt>
            <dd>{formatMoney(medicine.price)}</dd>
          </div>
          <div>
            <dt>Остаток</dt>
            <dd className={`qty qty--${level}`}>
              {formatInt(medicine.quantity)} уп., {LEVEL_TEXT[level]}
            </dd>
          </div>
          <div>
            <dt>Отпуск</dt>
            <dd>{medicine.prescription ? 'по рецепту' : 'без рецепта'}</dd>
          </div>
          <div>
            <dt>Аптека</dt>
            <dd>{medicine.pharmacy}</dd>
          </div>
        </dl>
        <div className="label__cut" aria-hidden="true" />
        <p className="label__total-caption">Стоимость остатка, totalValue</p>
        <p className="label__total">{formatMoney(medicine.totalValue)}</p>
      </div>
      <div className="label__actions">
        <button type="button" className="btn btn--primary" onClick={onSell} disabled={medicine.quantity === 0}>
          Продать <kbd>S</kbd>
        </button>
        <button type="button" className="btn btn--ghost" onClick={onEdit}>
          Изменить <kbd>E</kbd>
        </button>
        <button type="button" className="btn btn--ghost btn--danger-text" onClick={onDelete}>
          Удалить
        </button>
      </div>
    </aside>
  );
}
