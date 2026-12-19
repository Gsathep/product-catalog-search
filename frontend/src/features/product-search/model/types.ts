export type ProductCategory = 'TOOLS' | 'OFFICE' | 'ELECTRONICS';

export interface ProductItem {
  id: string;
  name: string;
  category: ProductCategory;
  priceCents: number;
}

export interface ProductSearchResponse {
  items: ProductItem[];
  page: number;
  size: number;
  total: number;
  totalPages: number;
}

export interface SearchProductsParams {
  q?: string;
  category?: ProductCategory | '';
  page?: number;
  size?: number;
}
