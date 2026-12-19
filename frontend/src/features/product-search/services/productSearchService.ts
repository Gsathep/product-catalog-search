import { ProductCategory, ProductSearchResponse, SearchProductsParams } from '../model/types.ts';

export const PRODUCT_CATEGORIES: readonly ProductCategory[] = [
  'TOOLS',
  'OFFICE',
  'ELECTRONICS',
];

interface ApiFieldError {
  field: string;
  message: string;
}

interface ApiErrorPayload {
  message?: string;
  fieldErrors?: ApiFieldError[];
}

export async function searchProducts(
  { q = '', category = '', page = 0, size = 20 }: SearchProductsParams,
  options: { signal?: AbortSignal } = {}
): Promise<ProductSearchResponse> {
  const params = new URLSearchParams();
  if (q.trim() !== '') {
    params.set('q', q);
  }
  if (category !== '') {
    params.set('category', category);
  }
  params.set('page', String(page));
  params.set('size', String(size));

  const response = await fetch(`/api/products/search?${params.toString()}`, {
    method: 'GET',
    headers: {
      Accept: 'application/json',
    },
    signal: options.signal,
  });

  if (!response.ok) {
    let message = `Request failed with status ${response.status}`;
    try {
      const errorPayload = (await response.json()) as ApiErrorPayload;
      if (Array.isArray(errorPayload?.fieldErrors) && errorPayload.fieldErrors.length > 0) {
        message = errorPayload.fieldErrors
          .map((item) => `${item.field}: ${item.message}`)
          .join('; ');
      } else if (errorPayload?.message) {
        message = errorPayload.message;
      }
    } catch {
      // Keep default HTTP status message when response body is not JSON.
    }
    const error = new Error(message) as Error & { status?: number };
    error.status = response.status;
    throw error;
  }

  return (await response.json()) as ProductSearchResponse;
}
