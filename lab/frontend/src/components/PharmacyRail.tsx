import type { Pharmacy } from '../types.ts';
import { formatInt } from '../utils/format.ts';

interface Props {
  pharmacies: Pharmacy[];
  perPharmacy: Map<number, number>;
  total: number;
  selected: number | null;
  onSelect: (id: number | null) => void;
  onAdd: () => void;
  onDelete: (p: Pharmacy) => void;
}

/** Связь «один ко многим» (ЛР 10): выбор аптеки = запрос GET /pharmacies/{id}/medicines. */
export function PharmacyRail({ pharmacies, perPharmacy, total, selected, onSelect, onAdd, onDelete }: Props) {
  return (
    <nav className="rail" aria-label="Аптеки">
      <h2 className="rail__title">Аптеки</h2>
      <ul className="rail__list">
        <li>
          <button
            type="button"
            className={`rail__item ${selected === null ? 'is-active' : ''}`}
            onClick={() => onSelect(null)}
            aria-current={selected === null}
          >
            <span className="rail__name">Вся сеть</span>
            <span className="rail__count">{formatInt(total)}</span>
          </button>
        </li>
        {pharmacies.map((p) => {
          const n = perPharmacy.get(p.id) ?? 0;
          return (
            <li key={p.id} className="rail__row">
              <button
                type="button"
                className={`rail__item ${selected === p.id ? 'is-active' : ''}`}
                onClick={() => onSelect(p.id)}
                aria-current={selected === p.id}
              >
                <span className="rail__name">{p.name}</span>
                <span className="rail__addr">{p.address}</span>
                <span className="rail__count">{formatInt(n)}</span>
              </button>
              <button
                type="button"
                className="rail__delete"
                onClick={() => onDelete(p)}
                aria-label={`Удалить аптеку ${p.name}`}
                title={n > 0 ? 'Сервер не даст удалить аптеку с лекарствами' : 'Удалить аптеку'}
              >
                ×
              </button>
            </li>
          );
        })}
      </ul>
      <button type="button" className="btn btn--ghost rail__add" onClick={onAdd}>
        + Аптека <kbd>P</kbd>
      </button>
    </nav>
  );
}
