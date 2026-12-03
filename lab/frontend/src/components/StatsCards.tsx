import { formatMoney, formatQuantity } from '../utils/format.ts';

interface StatsCardsProps {
  totalStockValue: number | null;
  totalCount: number | null;
  totalQuantity: number;
}

export function StatsCards({
  totalStockValue,
  totalCount,
  totalQuantity,
}: StatsCardsProps) {
  return (
    <div className="stats" aria-label="Статистика склада">
      <div className="stat-card">
        <div className="stat-card__label">Лекарств</div>
        <div className="stat-card__value">{totalCount ?? '—'}</div>
      </div>
      <div className="stat-card">
        <div className="stat-card__label">Упаковок на складе</div>
        <div className="stat-card__value">{formatQuantity(totalQuantity)}</div>
      </div>
      <div className="stat-card">
        <div className="stat-card__label">Стоимость склада</div>
        <div className="stat-card__value">{formatMoney(totalStockValue)}</div>
      </div>
    </div>
  );
}
