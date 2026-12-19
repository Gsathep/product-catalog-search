import { Button, FormField, Input, Select } from '../../../shared/ui/index.ts';
import { ProductCategory } from '../model/types.ts';
import { PRODUCT_CATEGORIES } from '../services/productSearchService.ts';

interface SearchFiltersProps {
  query: string;
  category: ProductCategory | '';
  onQueryChange: (query: string) => void;
  onCategoryChange: (category: ProductCategory | '') => void;
  onReset: () => void;
}

export function SearchFilters({
  query,
  category,
  onQueryChange,
  onCategoryChange,
  onReset,
}: SearchFiltersProps) {
  const hasFilters = query !== '' || category !== '';

  return (
    <form
      onSubmit={(event) => event.preventDefault()}
      aria-label="Product search filters"
    >
      <div className="row g-3 align-items-end">
        <div className="col-12 col-md-6">
          <FormField htmlFor="product-search-input" label="Search by name prefix">
            <Input
              id="product-search-input"
              type="search"
              placeholder="e.g. Alpha, A+B, Item 00001..."
              value={query}
              onChange={(event) => onQueryChange(event.target.value)}
              autoComplete="off"
              aria-describedby="product-search-help"
            />
          </FormField>
        </div>

        <div className="col-12 col-sm-7 col-md-4">
          <FormField htmlFor="category-filter-select" label="Category">
            <Select
              id="category-filter-select"
              value={category}
              onChange={(event) =>
                onCategoryChange(event.target.value as ProductCategory | '')
              }
            >
              <option value="">All categories</option>
              {PRODUCT_CATEGORIES.map((cat) => (
                <option key={cat} value={cat}>
                  {cat}
                </option>
              ))}
            </Select>
          </FormField>
        </div>

        <div className="col-12 col-sm-5 col-md-2">
          <div className="d-grid">
            <Button variant="neutral" onClick={onReset} disabled={!hasFilters}>
              Reset
            </Button>
          </div>
        </div>
      </div>

      <div id="product-search-help" className="form-text mt-2">
        Case-insensitive literal prefix match (up to 80 characters).
      </div>
    </form>
  );
}
