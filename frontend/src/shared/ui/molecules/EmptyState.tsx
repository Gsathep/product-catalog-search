import { Button } from '../atoms/Button.tsx';

interface EmptyStateProps {
  title: string;
  description: string;
  actionLabel?: string;
  onAction?: () => void;
}

export function EmptyState({ title, description, actionLabel, onAction }: EmptyStateProps) {
  return (
    <div className="text-center py-5">
      <p className="fw-semibold text-dark mb-1">{title}</p>
      <p className="text-muted small mb-3">{description}</p>
      {actionLabel && onAction && (
        <Button variant="neutral" size="sm" className="px-3" onClick={onAction}>
          {actionLabel}
        </Button>
      )}
    </div>
  );
}
