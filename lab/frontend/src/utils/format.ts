const money = new Intl.NumberFormat('ru-RU', { minimumFractionDigits: 0, maximumFractionDigits: 2 });
const int = new Intl.NumberFormat('ru-RU');

/** «19 450 сом», «45,5 сом». */
export function formatMoney(value: number | null | undefined): string {
  return `${money.format(value ?? 0)} сом`;
}

/** «1 200». */
export function formatInt(value: number | null | undefined): string {
  return int.format(value ?? 0);
}

/** «5 лекарств», «1 лекарство», «2 лекарства». */
export function plural(n: number, one: string, few: string, many: string): string {
  const m10 = n % 10;
  const m100 = n % 100;
  const word = m10 === 1 && m100 !== 11 ? one
    : m10 >= 2 && m10 <= 4 && (m100 < 12 || m100 > 14) ? few : many;
  return `${formatInt(n)} ${word}`;
}

/** Остаток считается низким, если упаковок меньше этого числа. */
export const LOW_STOCK = 25;
