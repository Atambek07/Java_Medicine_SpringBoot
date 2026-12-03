interface HeaderProps {
  apiOnline: boolean | null;
  apiChecking: boolean;
  onCheckApi: () => void;
}

export function Header({ apiOnline, apiChecking, onCheckApi }: HeaderProps) {
  const status =
    apiOnline === null
      ? 'Проверка подключения к API…'
      : apiOnline
      ? 'API онлайн'
      : 'API офлайн';
  const indicatorClass = `api-indicator ${
    apiOnline === null
      ? 'api-indicator--unknown'
      : apiOnline
      ? 'api-indicator--online'
      : 'api-indicator--offline'
  }`;

  return (
    <header className="header">
      <div className="header__inner">
        <div className="header__brand">
          <span className="header__brand__text">Аптека · ЛР8</span>
        </div>
        <div className="header__api">
          <span className={indicatorClass} role="status" aria-label={status}></span>
          <span className="api-indicator__text">{status}</span>
          <button
            type="button"
            className="button button--ghost"
            onClick={onCheckApi}
            disabled={apiChecking}
          >
            {apiChecking ? 'Проверка…' : 'Обновить'}
          </button>
          <a
            href="http://localhost:8080/swagger-ui.html"
            target="_blank"
            rel="noopener noreferrer"
            className="button button--ghost"
          >
            Swagger UI
          </a>
        </div>
      </div>
    </header>
  );
}
