import {
  formatMoney,
  formatPrescription,
  formatPrice,
  formatQuantity,
} from '../utils/format.ts';
import type { Medicine } from '../types.ts';

interface MedicineTableProps {
  medicines: ReadonlyArray<Medicine>;
  onSell: (medicine: Medicine) => void;
  onEdit: (medicine: Medicine) => void;
  onDelete: (medicine: Medicine) => void;
}

export function MedicineTable({
  medicines,
  onSell,
  onEdit,
  onDelete,
}: MedicineTableProps) {
  return (
    <div className="table-wrap" role="region" aria-label="Таблица лекарств">
      <table
        id="medicines-table"
        role="grid"
        aria-label="Список лекарств на складе"
      >
        <thead>
          <tr>
            <th scope="col">ID</th>
            <th scope="col">Название</th>
            <th scope="col">Производитель</th>
            <th scope="col">Цена</th>
            <th scope="col">Остаток</th>
            <th scope="col">Стоимость позиции</th>
            <th scope="col">По рецепту</th>
            <th scope="col">Действия</th>
          </tr>
        </thead>
        <tbody>
          {medicines.length === 0 ? null : (
            medicines.map((medicine) => (
              <tr key={medicine.id}>
                <td data-label="ID">{medicine.id}</td>
                <td data-label="Название">{medicine.name}</td>
                <td data-label="Производитель">{medicine.manufacturer}</td>
                <td data-label="Цена">{formatPrice(medicine.price)}</td>
                <td data-label="Остаток">{formatQuantity(medicine.quantity)}</td>
                <td data-label="Стоимость позиции">
                  {formatMoney(medicine.price * medicine.quantity)}
                </td>
                <td data-label="По рецепту">
                  {formatPrescription(medicine.prescription)}
                </td>
                <td data-label="Действия">
                  <div className="actions">
                    <button
                      type="button"
                      className="button button--small button--sell"
                      onClick={() => onSell(medicine)}
                      disabled={medicine.quantity === 0}
                      aria-label={`Продать ${medicine.name}`}
                    >
                      Продать
                    </button>
                    <button
                      type="button"
                      className="button button--small"
                      onClick={() => onEdit(medicine)}
                      aria-label={`Изменить ${medicine.name}`}
                    >
                      Изменить
                    </button>
                    <button
                      type="button"
                      className="button button--small button--delete"
                      onClick={() => onDelete(medicine)}
                      aria-label={`Удалить ${medicine.name}`}
                    >
                      Удалить
                    </button>
                  </div>
                </td>
              </tr>
            ))
          )}
        </tbody>
      </table>
    </div>
  );
}
