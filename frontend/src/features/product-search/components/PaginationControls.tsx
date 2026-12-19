import { Button } from '../../../shared/ui/index.ts';

interface PaginationControlsProps {
  page: number;
  size: number;
  total: number;
  totalPages: number;
  loading: boolean;
  onPageChange: (page: number) => void;
}

export function PaginationControls({
  page,
  size,
  total,
  totalPages,
  loading,
  onPageChange,
}: PaginationControlsProps) {
  const hasPrevious = page > 0;
  const hasNext = totalPages > 0 && page < totalPages - 1;
  const startItem = total === 0 || page >= totalPages ? 0 : page * size + 1;
  const endItem =
    total === 0 || page >= totalPages ? 0 : Math.min((page + 1) * size, total);
  const displayPage = totalPages === 0 ? 0 : page + 1;

  return (
    <div className="d-flex flex-column flex-sm-row justify-content-between align-items-sm-center gap-3 pt-3 mt-2 border-top">
      <div className="text-muted small" aria-live="polite">
        {total === 0 ? (
          <span>Total: 0 products</span>
        ) : startItem > 0 ? (
          <span>
            Showing <strong>{startItem.toLocaleString()}–{endItem.toLocaleString()}</strong> of{' '}
            <strong>{total.toLocaleString()}</strong> products
          </span>
        ) : (
          <span>
            Total: <strong>{total.toLocaleString()}</strong> products (no items on
            this page)
          </span>
        )}
      </div>

      <nav aria-label="Product catalog pagination" className="d-flex align-items-center gap-2">
        <Button
          variant="pagination"
          size="sm"
          onClick={() => onPageChange(page - 1)}
          disabled={loading || !hasPrevious}
        >
          Previous
        </Button>

        <span className="small text-muted text-nowrap d-inline-flex align-items-center gap-1 px-1">
          <span>Page</span>
          <span className={totalPages > 0 ? 'catalog-page-active' : 'fw-semibold text-dark'}>
            {displayPage}
          </span>
          <span>of {totalPages}</span>
        </span>

        <Button
          variant="pagination"
          size="sm"
          onClick={() => onPageChange(page + 1)}
          disabled={loading || !hasNext}
        >
          Next
        </Button>
      </nav>
    </div>
  );
}
