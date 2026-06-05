"use client";

import Image from "next/image";
import Link from "next/link";
import { useQuery } from "@tanstack/react-query";
import { useLocale, useTranslations } from "next-intl";
import { ImageOff, X } from "lucide-react";
import { StatusBadge } from "@/components/catalog/status-badge";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { useCompare } from "@/hooks/use-compare";
import { api } from "@/lib/api";
import { formatAttributeValue, label } from "@/lib/catalog";
import { formatPrice } from "@/lib/format";
import { cn } from "@/lib/utils";
import type { CatalogVehicle, VehicleType } from "@/lib/types";

export function CompareClient() {
  const t = useTranslations("compare");
  const tCatalog = useTranslations("catalog");
  const locale = useLocale();
  const { ids, ready, remove, clear } = useCompare();

  const { data: vehicles, isLoading } = useQuery({
    queryKey: ["compare", ids],
    queryFn: () =>
      api<CatalogVehicle[]>(`/api/v1/vehicles/compare?ids=${ids.join(",")}`),
    enabled: ready && ids.length >= 2,
  });

  const { data: types } = useQuery({
    queryKey: ["vehicle-types"],
    queryFn: () => api<VehicleType[]>("/api/v1/vehicle-types"),
    enabled: ready && ids.length >= 2,
    staleTime: 60_000,
  });

  if (!ready || (ids.length >= 2 && (isLoading || !types))) {
    return (
      <main className="mx-auto w-full max-w-6xl flex-1 px-4 py-8">
        <Skeleton className="mb-6 h-8 w-64" />
        <Skeleton className="h-96 w-full" />
      </main>
    );
  }

  if (ids.length < 2 || !vehicles || !types) {
    return (
      <main className="flex flex-1 flex-col items-center justify-center gap-4 p-8">
        <h1 className="text-2xl font-semibold tracking-tight">{t("title")}</h1>
        <p className="text-muted-foreground">{t("empty")}</p>
        <Button asChild>
          <Link href="/vehicles">{t("emptyCta")}</Link>
        </Button>
      </main>
    );
  }

  const typesByKey = new Map(types.map((type) => [type.typeKey, type]));
  const representedTypes = [...new Set(vehicles.map((vehicle) => vehicle.typeKey))]
    .map((key) => typesByKey.get(key))
    .filter((type): type is VehicleType => type !== undefined);
  const booleanLabels = { yes: tCatalog("yes"), no: tCatalog("no") };

  function differs(values: unknown[]): boolean {
    return new Set(values.map((value) => JSON.stringify(value ?? null))).size > 1;
  }

  const priceRow = vehicles.map((vehicle) => formatPrice(vehicle.priceCents, locale));
  const yearRow = vehicles.map((vehicle) => vehicle.year);

  return (
    <main className="mx-auto w-full max-w-6xl flex-1 px-4 py-8">
      <div className="mb-6 flex items-center justify-between gap-4">
        <h1 className="text-2xl font-semibold tracking-tight">{t("title")}</h1>
        <Button variant="ghost" size="sm" onClick={clear}>
          {t("clear")}
        </Button>
      </div>

      <div className="overflow-x-auto">
        <table className="w-full min-w-[640px] border-separate border-spacing-0 text-sm">
          <thead>
            <tr>
              <th className="w-44 border-b p-3" />
              {vehicles.map((vehicle) => (
                <th key={vehicle.id} className="border-b p-3 text-left align-top">
                  <div className="relative mb-2 aspect-[4/3] overflow-hidden rounded-md bg-muted">
                    {vehicle.imageUrl ? (
                      <Image
                        src={vehicle.imageUrl}
                        alt={`${vehicle.brand} ${vehicle.model}`}
                        fill
                        sizes="25vw"
                        className="object-cover"
                      />
                    ) : (
                      <div className="flex h-full items-center justify-center text-muted-foreground">
                        <ImageOff className="size-6" />
                      </div>
                    )}
                    <Button
                      size="icon"
                      variant="secondary"
                      className="absolute right-2 top-2 size-7"
                      title={t("remove")}
                      onClick={() => remove(vehicle.id)}
                    >
                      <X className="size-4" />
                    </Button>
                  </div>
                  <Link
                    href={`/vehicles/${vehicle.id}`}
                    className="font-semibold hover:text-primary"
                  >
                    {vehicle.brand} {vehicle.model}
                  </Link>
                  <div className="text-xs font-normal text-primary">
                    {label(typesByKey.get(vehicle.typeKey)?.labels ?? {}, locale)}
                  </div>
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            <Row
              title={t("price")}
              values={priceRow}
              highlight={differs(priceRow)}
            />
            <Row title={t("year")} values={yearRow} highlight={differs(yearRow)} />
            <tr>
              <td className="border-b p-3 text-muted-foreground">{t("status")}</td>
              {vehicles.map((vehicle) => (
                <td key={vehicle.id} className="border-b p-3">
                  <StatusBadge status={vehicle.status}>
                    {tCatalog(`status${vehicle.status}`)}
                  </StatusBadge>
                </td>
              ))}
            </tr>

            {representedTypes.map((type) =>
              type.attributeSchema.map((def) => {
                const values = vehicles.map((vehicle) =>
                  vehicle.typeKey === type.typeKey
                    ? formatAttributeValue(
                        def,
                        vehicle.attributes[def.key],
                        locale,
                        booleanLabels,
                      )
                    : t("differentType"),
                );
                return (
                  <Row
                    key={`${type.typeKey}-${def.key}`}
                    title={
                      label(def.labels, locale) +
                      (representedTypes.length > 1
                        ? ` · ${label(type.labels, locale)}`
                        : "")
                    }
                    values={values}
                    highlight={differs(values)}
                  />
                );
              }),
            )}
          </tbody>
        </table>
      </div>
    </main>
  );
}

function Row({
  title,
  values,
  highlight,
}: {
  title: string;
  values: React.ReactNode[];
  highlight: boolean;
}) {
  return (
    <tr>
      <td className="border-b p-3 text-muted-foreground">{title}</td>
      {values.map((value, index) => (
        <td
          key={index}
          className={cn(
            "border-b p-3 font-medium",
            highlight && "bg-accent/60 text-accent-foreground",
          )}
        >
          {value}
        </td>
      ))}
    </tr>
  );
}
