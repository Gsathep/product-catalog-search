import { AlertBanner, Card, EmptyState, Spinner } from '../../shared/ui/index.ts';
import { PaginationControls } from './components/PaginationControls.tsx';
import { ProductTable } from './components/ProductTable.tsx';
import { SearchFilters } from './components/SearchFilters.tsx';
import { DEFAULT_PAGE_SIZE, useProductSearch } from './hooks/useProductSearch.ts';

export function ProductSearchPage() {
  const {
    query,
    category,
    page,
    results,
    loading,
    error,
    hasActiveFilters,
    updateQuery,
    updateCategory,
    setPage,
    resetFilters,
    retry,
  } = useProductSearch();

  return (
    <main className="container py-4 py-md-5">
      <div className="row justify-content-center">
        <div className="col-12 col-xl-10">
          <header className="mb-4">
            <h1 className="catalog-title mb-1">Product Catalog Search</h1>
            <p className="catalog-subtitle mb-0">
              Search active products by name prefix and category with server-side pagination.
            </p>
          </header>

          <Card className="mb-4">
            <SearchFilters
              query={query}
              category={category}
              onQueryChange={updateQuery}
              onCategoryChange={updateCategory}
              onReset={resetFilters}
            />
          </Card>

          <Card ariaLabel="Search results">
            {loading && <Spinner label="Loading products..." />}

            {error && (
              <AlertBanner
                title="Search error:"
                message={error}
                actionLabel="Retry"
                onAction={retry}
              />
            )}

            {!error && !loading && results.items.length === 0 && (
              <EmptyState
                title="No matching products found."
                description="Try adjusting your search prefix or selecting a different category."
                actionLabel={hasActiveFilters ? 'Clear search filters' : undefined}
                onAction={hasActiveFilters ? resetFilters : undefined}
              />
            )}

            {!error && results.items.length > 0 && (
              <div className={loading ? 'opacity-50' : ''}>
                <ProductTable items={results.items} />
              </div>
            )}

            <PaginationControls
              page={page}
              size={results.size || DEFAULT_PAGE_SIZE}
              total={results.total || 0}
              totalPages={results.totalPages || 0}
              loading={loading}
              onPageChange={setPage}
            />
          </Card>
        </div>
      </div>
    </main>
  );
}
