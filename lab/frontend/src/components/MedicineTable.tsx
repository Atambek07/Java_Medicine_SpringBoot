import { useMemo, useState } from 'react';
import type { MedicineDetails } from '../types.ts';
import { formatInt, formatMoney, LOW_STOCK } from '../utils/format.ts';

type SortKey = 'name' | 'pharmacy' | 'price' | 'quantity' | 'totalValue';

interface Props {
  medicines: MedicineDetails[];
  selectedId: number | null;
  onSelect: (id: number) => void;
  onSell: (m: MedicineDetails) => void;
}

const COLUMNS: { key: SortKey; label: string; numeric?: boolean }[] = [
  { key: 'name', label: 'Лекарство' },
  { key: 'pharmacy', label: 'Аптека' },
  { key: 'price', label: 'Цена', numeric: true },
  { key: 'quantity', label: 'Остаток', numeric: true },
  { key: 'totalValue', label: 'На сумму', numeric: true },
];

export function stockLevel(q: number): 'empty' | 'low' | 'ok' {
  return q === 0 ? 'empty' : q < LOW_STOCK ? 'low' : 'ok';
}

export function MedicineTable({ medicines, selectedId, onSelect, onSell }: Props) {
  const [sort, setSort] = useState<{ key: SortKey; dir: 1 | -1 }>({ key: 'name', dir: 1 });

  const rows = useMemo(() => {
    const copy = [...medicines];
    copy.sort((a, b) => {
      const x = a[sort.key];
      const y = b[sort.key];
      const c = typeof x === 'number' && typeof y === 'number' ? x - y : String(x).localeCompare(String(y), 'ru');
      return c * sort.dir;
    });
    return copy;
  }, [medicines, sort]);

  const maxQty = Math.max(1, ...medicines.map((m) => m.quantity));

  const toggle = (key: SortKey) =>
    setSort((s) => (s.key === key ? { key, dir: s.dir === 1 ? -1 : 1 } : { key, dir: 1 }));

  return (
    <table className="stock">
      <thead>
        <tr>
          {COLUMNS.map((c) => (
            <th
              key={c.key}
              className={c.numeric ? 'num' : ''}
              aria-sort={sort.key === c.key ? (sort.dir === 1 ? 'ascending' : 'descending') : 'none'}
            >
              <button type="button" onClick={() => toggle(c.key)}>
                {c.label}
                <span className="sort-mark" aria-hidden="true">
                  {sort.key === c.key ? (sort.dir === 1 ? '▲' : '▼') : ''}
                </span>
              </button>
            </th>
          ))}
          <th className="actions-col">
            <span className="sr-only">Действия</span>
          </th>
        </tr>
      </thead>
      <tbody>
        {rows.map((m) => {
          const level = stockLevel(m.quantity);
          return (
            <tr
              key={m.id}
              className={m.id === selectedId ? 'is-selected' : ''}
              onClick={() => onSelect(m.id)}
              data-id={m.id}
            >
              <td>
                <button type="button" className="stock__name" onClick={() => onSelect(m.id)}>
                  {m.name}
                </button>
                <span className="stock__maker">{m.manufacturer}</span>
              </td>
              <td className="stock__pharmacy">{m.pharmacy}</td>
              <td className="num">{formatMoney(m.price)}</td>
              <td className="num">
                <span className={`gauge gauge--${level}`}>
                  <span className="gauge__bar" style={{ width: `${(m.quantity / maxQty) * 100}%` }} />
                </span>
                <span className={`qty qty--${level}`}>{formatInt(m.quantity)}</span>
              </td>
              <td className="num">{formatMoney(m.totalValue)}</td>
              <td className="actions-col">
                <button
                  type="button"
                  className="btn btn--small"
                  disabled={m.quantity === 0}
                  onClick={(e) => {
                    e.stopPropagation();
                    onSell(m);
                  }}
                >
                  Продать
                </button>
              </td>
            </tr>
          );
        })}
      </tbody>
    </table>
  );
}
