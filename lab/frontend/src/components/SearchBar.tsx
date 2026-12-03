interface SearchBarProps {
  value: string;
  onChange: (value: string) => void;
  onReset: () => void;
  onAdd: () => void;
  shown: number;
  total: number | null;
}

export function SearchBar({
  value,
  onChange,
  onReset,
  onAdd,
  shown,
  total,
}: SearchBarProps) {
  const handleChange = (event: React.ChangeEvent<HTMLInputElement>) => {
    onChange(event.currentTarget.value);
  };

  return (
    <div className="toolbar" aria-label="Панель управления">
      <div className="toolbar__search">
        <label htmlFor="manufacturer-search" className="visually-hidden">
          Поиск по производителю
        </label>
        <input
          id="manufacturer-search"
          type="search"
          value={value}
          onChange={handleChange}
          placeholder="Производитель…"
          aria-label="Поиск по производителю"
          aria-controls="medicines-table"
        />
        <button
          type="button"
          className="button button--ghost"
          onClick={onReset}
          disabled={value === ''}
        >
          Сброс
        </button>
      </div>
      <div className="toolbar__actions">
        <button type="button" className="button" onClick={onAdd}>
          Добавить лекарство
        </button>
      </div>
      <div className="toolbar__counter">
        Показано{' '}
        <span className="toolbar__counter__shown" aria-live="polite">
          {shown}
        </span>{' '}
        из{' '}
        <span className="toolbar__counter__total" aria-live="polite">
          {total ?? '—'}
        </span>
      </div>
    </div>
  );
}
