/** German-market formatting: EUR prices (incl. 19% VAT) and numbers. */

export function formatPrice(priceCents: number, locale: string): string {
  return new Intl.NumberFormat(locale === "de" ? "de-DE" : "en-DE", {
    style: "currency",
    currency: "EUR",
    maximumFractionDigits: 0,
  }).format(priceCents / 100);
}

export function formatNumber(value: number, locale: string): string {
  return new Intl.NumberFormat(locale === "de" ? "de-DE" : "en-DE").format(value);
}
