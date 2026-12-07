import { useEffect, useState } from 'react';

interface Props {
  online: boolean;
  updatedAt: Date | null;
  onRefresh: () => void;
  onPalette: () => void;
}

function ago(date: Date | null, now: number): string {
  if (!date) return 'ещё не загружено';
  const s = Math.max(0, Math.round((now - date.getTime()) / 1000));
  return s < 5 ? 'обновлено только что' : `обновлено ${s} с назад`;
}

export function Header({ online, updatedAt, onRefresh, onPalette }: Props) {
  const [now, setNow] = useState(() => Date.now());
  useEffect(() => {
    const t = setInterval(() => setNow(Date.now()), 1000);
    return () => clearInterval(t);
  }, []);

  return (
    <header className="topbar">
      <div className="brand">
        <svg className="brand__cross" viewBox="0 0 24 24" aria-hidden="true">
          <path d="M9 2h6v7h7v6h-7v7H9v-7H2V9h7z" />
        </svg>
        <span className="brand__name">Аптечный склад</span>
      </div>
      <button
        type="button"
        className={`status ${online ? 'status--on' : 'status--off'}`}
        onClick={onRefresh}
        title="Обновить сейчас (R)"
      >
        <span className="status__dot" aria-hidden="true" />
        {!online ? 'API не отвечает' : updatedAt ? `API на связи, ${ago(updatedAt, now)}` : 'Подключение к API…'}
      </button>
      <button type="button" className="palette-btn" onClick={onPalette}>
        Команды <kbd>Ctrl</kbd>
        <kbd>K</kbd>
      </button>
    </header>
  );
}
