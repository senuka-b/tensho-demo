import type { AttributeDef } from "./types";
import { formatNumber } from "./format";

/** Localized label with English fallback. */
export function label(labels: Record<string, string>, locale: string): string {
  return labels[locale] ?? labels.en ?? Object.values(labels)[0] ?? "";
}

export function formatAttributeValue(
  def: AttributeDef,
  value: unknown,
  locale: string,
  booleanLabels: { yes: string; no: string },
): string {
  if (value === null || value === undefined) {
    return "—";
  }
  switch (def.type) {
    case "boolean":
      return value ? booleanLabels.yes : booleanLabels.no;
    case "number": {
      const formatted = formatNumber(Number(value), locale);
      return def.unit ? `${formatted} ${def.unit}` : formatted;
    }
    default:
      return String(value);
  }
}

/** Flatten Next.js searchParams (string | string[] | undefined) to strings. */
export function flattenParams(
  params: Record<string, string | string[] | undefined>,
): Record<string, string> {
  const result: Record<string, string> = {};
  for (const [key, value] of Object.entries(params)) {
    const single = Array.isArray(value) ? value[0] : value;
    if (single !== undefined && single !== "") {
      result[key] = single;
    }
  }
  return result;
}

export function toQueryString(params: Record<string, string>): string {
  const query = new URLSearchParams();
  for (const [key, value] of Object.entries(params)) {
    query.set(key, value);
  }
  return query.toString();
}
