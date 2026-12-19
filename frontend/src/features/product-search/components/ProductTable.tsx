import { Badge, BadgeTone } from '../../../shared/ui/index.ts';
import { formatPriceUsd } from '../../../shared/utils/formatters.ts';
import { ProductCategory, ProductItem } from '../model/types.ts';

interface ProductTableProps {
  items: ProductItem[];
}

const CATEGORY_TONES: Record<ProductCategory, BadgeTone> = {
  TOOLS: 'blue',
  ELECTRONICS: 'cyan',
  OFFICE: 'neutral',
};

export function ProductTable({ items }: ProductTableProps) {
  return (
    <div className="table-responsive">
      <table className="table catalog-table">
        <thead>
          <tr>
            <th scope="col">ID</th>
            <th scope="col">Name</th>
            <th scope="col">Category</th>
            <th scope="col" className="text-end">
              Price (USD)
            </th>
          </tr>
        </thead>
        <tbody>
          {items.map((item) => (
            <tr key={item.id}>
              <td className="font-monospace catalog-id">{item.id}</td>
              <td className="catalog-name">{item.name}</td>
              <td>
                <Badge tone={CATEGORY_TONES[item.category] || 'neutral'}>
                  {item.category}
                </Badge>
              </td>
              <td className="text-end font-monospace catalog-price">
                {formatPriceUsd(item.priceCents)}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
