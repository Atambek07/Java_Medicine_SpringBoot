/** Форматирует цену/стоимость в сомах: «19 450,00 сом». */
export function formatMoney(value: number | null | undefined): string {
  const n = value == null ? 0 : Number(value);
  return `${n.toLocaleString('ru-RU', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })} сом`;
}

/** Форматирует цену одной упаковки. */
export function formatPrice(value: number): string {
  return formatMoney(value);
}

/** Форматирует целое количество упаковок. */
export function formatQuantity(value: number): string {
  return String(Math.trunc(Number(value)));
}

/** «Да» / «Нет» для флага рецепта. */
export function formatPrescription(value: boolean): string {
  return value ? 'Да' : 'Нет';
}
