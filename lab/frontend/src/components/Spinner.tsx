interface SpinnerProps {
  size?: number;
  label?: string;
}

export function Spinner({ size = 28, label = 'Загрузка…' }: SpinnerProps) {
  return (
    <svg
      className="spinner"
      width={size}
      height={size}
      viewBox="0 0 50 50"
      role="status"
      aria-label={label}
    >
      <circle
        className="spinner__circle"
        cx="25"
        cy="25"
        r="20"
        fill="none"
        stroke="currentColor"
        strokeWidth="4"
      />
    </svg>
  );
}
