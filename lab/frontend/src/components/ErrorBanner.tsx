interface ErrorBannerProps {
  message: string;
  onRetry: () => void;
}

export function ErrorBanner({ message, onRetry }: ErrorBannerProps) {
  return (
    <div className="error-banner" role="alert" aria-live="polite">
      <div className="error-banner__body">
        <p className="error-banner__message">{message}</p>
        <button type="button" className="button" onClick={onRetry}>
          Повторить
        </button>
      </div>
    </div>
  );
}
