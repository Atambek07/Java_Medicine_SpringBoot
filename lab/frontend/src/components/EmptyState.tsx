interface EmptyStateProps {
  message: string;
}

export function EmptyState({ message }: EmptyStateProps) {
  return (
    <div className="empty">
      <p className="empty__message" role="status">
        {message}
      </p>
    </div>
  );
}
