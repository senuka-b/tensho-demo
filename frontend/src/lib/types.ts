/** Mirrors the backend's published API shapes. */

export interface AttributeDef {
  key: string;
  type: "number" | "string" | "boolean" | "enum";
  unit?: string | null;
  labels: Record<string, string>;
  required: boolean;
  filterable: boolean;
  filterType?: "range" | "select" | "boolean" | "text" | null;
  enumValues?: string[] | null;
}

export interface VehicleType {
  id: number;
  typeKey: string;
  labels: Record<string, string>;
  attributeSchema: AttributeDef[];
  createdAt: string;
}

export type VehicleStatus = "AVAILABLE" | "RESERVED" | "SOLD";

export interface CatalogVehicle {
  id: number;
  typeKey: string;
  brand: string;
  model: string;
  year: number;
  priceCents: number;
  status: VehicleStatus;
  attributes: Record<string, unknown>;
  imageUrl?: string | null;
  version: number;
}

export interface SearchResult {
  items: CatalogVehicle[];
  page: number;
  size: number;
  totalItems: number;
  totalPages: number;
}

export interface User {
  id: number;
  email: string;
  role: "ADMIN" | "CUSTOMER";
}

export interface ProblemDetail {
  title?: string;
  status?: number;
  detail?: string;
  errors?: Record<string, string>;
}
