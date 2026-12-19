const CENTS_PER_DOLLAR = 100;

const usdFormatter = new Intl.NumberFormat('en-US', {
  style: 'currency',
  currency: 'USD',
});

export function formatPriceUsd(priceCents: number): string {
  if (typeof priceCents !== 'number' || Number.isNaN(priceCents)) {
    return '$0.00';
  }
  return usdFormatter.format(priceCents / CENTS_PER_DOLLAR);
}
