import { formatInt, formatMoney, plural } from '../utils/format.ts';

interface Props {
  stockValue: number | null;
  count: number | null;
  packs: number;
  low: number;
}

/** Главная цифра — стоимость склада (GET /medicines/stats), рядом — подсчёты. */
export function Overview({ stockValue, count, packs, low }: Props) {
  return (
    <section className="overview" aria-label="Сводка склада">
      <div className="overview__main">
        <p className="overview__caption">Товара на складе на сумму</p>
        <p className="overview__value">{stockValue === null ? '…' : formatMoney(stockValue)}</p>
      </div>
      <dl className="overview__facts">
        <div>
          <dt>Наименований</dt>
          <dd>{count === null ? '…' : formatInt(count)}</dd>
        </div>
        <div>
          <dt>Упаковок</dt>
          <dd>{formatInt(packs)}</dd>
        </div>
        <div className={low > 0 ? 'is-warn' : ''}>
          <dt>Заканчиваются</dt>
          <dd>{low > 0 ? plural(low, 'позиция', 'позиции', 'позиций') : 'нет'}</dd>
        </div>
      </dl>
    </section>
  );
}
