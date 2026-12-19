import { Button } from '../atoms/Button.tsx';

interface AlertBannerProps {
  title: string;
  message: string;
  actionLabel?: string;
  onAction?: () => void;
}

export function AlertBanner({ title, message, actionLabel, onAction }: AlertBannerProps) {
  return (
    <div
      className="alert alert-danger d-flex flex-column flex-sm-row justify-content-between align-items-sm-center gap-2 mb-3"
      role="alert"
    >
      <div className="small">
        <strong>{title}</strong> {message}
      </div>
      {actionLabel && onAction && (
        <Button
          variant="danger-outline"
          size="sm"
          className="align-self-start align-self-sm-center"
          onClick={onAction}
        >
          {actionLabel}
        </Button>
      )}
    </div>
  );
}
