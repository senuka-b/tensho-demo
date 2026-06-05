import { getLocale, getTranslations } from "next-intl/server";
import { FilterSidebar } from "@/components/catalog/filter-sidebar";
import { Pagination } from "@/components/catalog/pagination";
import { SortSelect } from "@/components/catalog/sort-select";
import { VehicleCard } from "@/components/catalog/vehicle-card";
import { api } from "@/lib/api";
import { flattenParams, label, toQueryString } from "@/lib/catalog";
import type { SearchResult, VehicleType } from "@/lib/types";

export async function generateMetadata() {
  const t = await getTranslations("catalog");
  return { title: t("title") };
}

export default async function VehiclesPage({
  searchParams,
}: {
  searchParams: Promise<Record<string, string | string[] | undefined>>;
}) {
  const params = flattenParams(await searchParams);
  const locale = await getLocale();
  const t = await getTranslations("catalog");

  const [types, result] = await Promise.all([
    api<VehicleType[]>("/api/v1/vehicle-types"),
    api<SearchResult>(`/api/v1/vehicles?${toQueryString(params)}`),
  ]);

  const typeLabels = new Map(
    types.map((type) => [type.typeKey, label(type.labels, locale)]),
  );

  return (
    <main className="mx-auto w-full max-w-6xl flex-1 px-4 py-8">
      <div className="mb-6 flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight">{t("title")}</h1>
          <p className="text-sm text-muted-foreground">
            {t("results", { count: result.totalItems })}
          </p>
        </div>
        <SortSelect current={params.sort ?? "created_desc"} />
      </div>

      <div className="grid gap-6 lg:grid-cols-[260px_1fr]">
        <FilterSidebar types={types} initial={params} />

        <div className="grid gap-6">
          {result.items.length === 0 ? (
            <div className="flex min-h-60 items-center justify-center rounded-lg border border-dashed text-muted-foreground">
              {t("empty")}
            </div>
          ) : (
            <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
              {result.items.map((vehicle) => (
                <VehicleCard
                  key={vehicle.id}
                  vehicle={vehicle}
                  typeLabel={typeLabels.get(vehicle.typeKey) ?? vehicle.typeKey}
                />
              ))}
            </div>
          )}
          <Pagination page={result.page} totalPages={result.totalPages} params={params} />
        </div>
      </div>
    </main>
  );
}
