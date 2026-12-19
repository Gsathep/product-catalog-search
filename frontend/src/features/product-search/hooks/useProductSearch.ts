import { useEffect, useRef, useState } from 'react';
import { ProductCategory, ProductSearchResponse } from '../model/types.ts';
import { searchProducts } from '../services/productSearchService.ts';
import { useDebouncedValue } from './useDebouncedValue.ts';

export const DEFAULT_PAGE_SIZE = 20;
export const SEARCH_DEBOUNCE_MS = 300;

export function useProductSearch() {
  const [query, setQuery] = useState('');
  const [category, setCategory] = useState<ProductCategory | ''>('');
  const [page, setPage] = useState(0);
  const [reloadToken, setReloadToken] = useState(0);

  const [results, setResults] = useState<ProductSearchResponse>({
    items: [],
    page: 0,
    size: DEFAULT_PAGE_SIZE,
    total: 0,
    totalPages: 0,
  });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const debouncedQuery = useDebouncedValue(query, SEARCH_DEBOUNCE_MS);
  const latestRequestIdRef = useRef(0);

  useEffect(() => {
    const controller = new AbortController();
    const requestId = ++latestRequestIdRef.current;

    setLoading(true);
    setError(null);

    searchProducts(
      {
        q: debouncedQuery,
        category,
        page,
        size: DEFAULT_PAGE_SIZE,
      },
      { signal: controller.signal }
    )
      .then((data) => {
        if (controller.signal.aborted || requestId !== latestRequestIdRef.current) {
          return;
        }
        setResults(data);
        setLoading(false);
      })
      .catch((err: unknown) => {
        // Ignore aborted or superseded requests so stale failures cannot clear newer loading state.
        const isAbort = err instanceof Error && err.name === 'AbortError';
        if (isAbort || controller.signal.aborted || requestId !== latestRequestIdRef.current) {
          return;
        }
        const message = err instanceof Error ? err.message : 'Unable to load product catalog.';
        setError(message);
        setLoading(false);
      });

    return () => {
      controller.abort();
    };
  }, [debouncedQuery, category, page, reloadToken]);

  const updateQuery = (nextQuery: string) => {
    setQuery(nextQuery);
    setPage(0);
  };

  const updateCategory = (nextCategory: ProductCategory | '') => {
    setCategory(nextCategory);
    setPage(0);
  };

  const resetFilters = () => {
    setQuery('');
    setCategory('');
    setPage(0);
  };

  const retry = () => {
    setReloadToken((count) => count + 1);
  };

  return {
    query,
    category,
    page,
    results,
    loading,
    error,
    hasActiveFilters: query.trim() !== '' || category !== '',
    updateQuery,
    updateCategory,
    setPage,
    resetFilters,
    retry,
  };
}
