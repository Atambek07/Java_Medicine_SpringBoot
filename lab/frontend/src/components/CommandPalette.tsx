import { useEffect, useMemo, useRef, useState } from 'react';

export interface Command {
  id: string;
  title: string;
  hint?: string;
  group: string;
  run: () => void;
}

interface Props {
  open: boolean;
  commands: Command[];
  onClose: () => void;
}

/** Ctrl+K: поиск по действиям, лекарствам и аптекам; ↑ ↓ Enter. */
export function CommandPalette({ open, commands, onClose }: Props) {
  const ref = useRef<HTMLDialogElement>(null);
  const [query, setQuery] = useState('');
  const [active, setActive] = useState(0);

  useEffect(() => {
    const d = ref.current;
    if (!d) return;
    if (open && !d.open) {
      setQuery('');
      setActive(0);
      d.showModal();
    }
    if (!open && d.open) d.close();
  }, [open]);

  const found = useMemo(() => {
    const words = query.toLowerCase().split(/\s+/).filter(Boolean);
    return commands
      .filter((c) => {
        const text = `${c.title} ${c.hint ?? ''} ${c.group}`.toLowerCase();
        return words.every((w) => text.includes(w));
      })
      .slice(0, 12);
  }, [commands, query]);

  const run = (c: Command | undefined) => {
    if (!c) return;
    onClose();
    c.run();
  };

  return (
    <dialog
      ref={ref}
      className="palette"
      aria-label="Команды"
      onCancel={(e) => {
        e.preventDefault();
        onClose();
      }}
      onClick={(e) => {
        if (e.target === ref.current) onClose();
      }}
    >
      {open && (
        <div className="palette__body">
          <input
            className="palette__input"
            value={query}
            autoFocus
            placeholder="Что сделать? Например: продать аспирин"
            aria-label="Поиск команды"
            role="combobox"
            aria-expanded="true"
            aria-controls="palette-list"
            aria-activedescendant={found[active] ? `cmd-${found[active].id}` : undefined}
            onChange={(e) => {
              setQuery(e.target.value);
              setActive(0);
            }}
            onKeyDown={(e) => {
              if (e.key === 'ArrowDown') {
                e.preventDefault();
                setActive((i) => Math.min(i + 1, found.length - 1));
              } else if (e.key === 'ArrowUp') {
                e.preventDefault();
                setActive((i) => Math.max(i - 1, 0));
              } else if (e.key === 'Enter') {
                e.preventDefault();
                run(found[active]);
              }
            }}
          />
          <ul className="palette__list" id="palette-list" role="listbox">
            {found.length === 0 && <li className="palette__empty">Ничего не найдено</li>}
            {found.map((c, i) => (
              <li
                key={c.id}
                id={`cmd-${c.id}`}
                role="option"
                aria-selected={i === active}
                className={`palette__item ${i === active ? 'is-active' : ''}`}
                onMouseMove={() => setActive(i)}
                onClick={() => run(c)}
              >
                <span className="palette__group">{c.group}</span>
                <span className="palette__title">{c.title}</span>
                {c.hint && <span className="palette__hint">{c.hint}</span>}
              </li>
            ))}
          </ul>
        </div>
      )}
    </dialog>
  );
}
