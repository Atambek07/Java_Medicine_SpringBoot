import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useState,
  type ReactNode,
} from 'react';

export type ToastType = 'success' | 'error' | 'info';

export interface Toast {
  id: string;
  type: ToastType;
  message: string;
}

interface ToastContextValue {
  readonly toasts: ReadonlyArray<Toast>;
  add: (toast: Omit<Toast, 'id'>) => string;
  remove: (id: string) => void;
}

const ToastContext = createContext<ToastContextValue | null>(null);

export function useToast(): ToastContextValue {
  const ctx = useContext(ToastContext);
  if (ctx === null) {
    throw new Error('useToast должен использоваться внутри ToastStack');
  }
  return ctx;
}

let nextId = 0;
let onAdd: ((toast: Omit<Toast, 'id'>) => void) | null = null;

/**
 * Императивный доступ к тостам из не-компонентного кода (хуки, обработчики API).
 * В компонентах предпочитайте {@link useToast}.
 */
export function toast(message: string, type: ToastType = 'info'): void {
  if (onAdd !== null) {
    onAdd({ message, type });
  }
}

export function ToastStack({ children }: { children: ReactNode }) {
  const [toasts, setToasts] = useState<Toast[]>([]);

  const add = useCallback((item: Omit<Toast, 'id'>): string => {
    const id = `toast-${nextId += 1}`;
    const entry: Toast = { ...item, id };
    setToasts((prev) => [...prev, entry]);
    setTimeout(() => {
      setToasts((prev) => prev.filter((t) => t.id !== id));
    }, 4500);
    return id;
  }, []);

  const remove = useCallback((id: string): void => {
    setToasts((prev) => prev.filter((t) => t.id !== id));
  }, []);

  useEffect(() => {
    onAdd = add;
    return () => {
      onAdd = null;
    };
  }, [add]);

  return (
    <ToastContext.Provider value={{ toasts, add, remove }}>
      {children}
      <div className="toast-stack" role="region" aria-label="Уведомления">
        {toasts.map((t) => (
          <div
            key={t.id}
            className={`toast toast--${t.type}`}
            role="alert"
            aria-live="polite"
          >
            <span className="toast__message">{t.message}</span>
            <button
              type="button"
              className="toast__close"
              onClick={() => remove(t.id)}
              aria-label="Закрыть уведомление"
            >
              ×
            </button>
          </div>
        ))}
      </div>
    </ToastContext.Provider>
  );
}
