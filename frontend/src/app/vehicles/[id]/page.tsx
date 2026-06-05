import Image from "next/image";
import Link from "next/link";
import { notFound } from "next/navigation";
import { getLocale, getTranslations } from "next-intl/server";
import { ArrowLeft, ImageOff } from "lucide-react";
import { StatusBadge } from "@/components/catalog/status-badge";
import { Button } from "@/components/ui/button";
import {
  Table,
  TableBody,
  TableCell,
  TableRow,
} from "@/components/ui/table";
import { api, ApiError } from "@/lib/api";
import { formatAttributeValue, label } from "@/lib/catalog";
import { formatPrice } from "@/lib/format";
import type { CatalogVehicle, VehicleType } from "@/lib/types";

async function loadVehicle(id: string): Promise<CatalogVehicle | null> {
  try {
    return await api<CatalogVehicle>(`/api/v1/vehicles/${id}`);
  } catch (error) {
    if (error instanceof ApiError && error.status === 404) {
      return null;
    }
    throw error;
  }
}

export async function generateMetadata({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = await params;
  const vehicle = await loadVehicle(id);
  return {
    title: vehicle ? `${vehicle.brand} ${vehicle.model}` : "Not found",
  };
}

export default async function VehicleDetailPage({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = await params;
  const vehicle = await loadVehicle(id);
  if (!vehicle) {
    notFound();
  }

  const [locale, t, type] = await Promise.all([
    getLocale(),
    getTranslations("catalog"),
    api<VehicleType>(`/api/v1/vehicle-types/${vehicle.typeKey}`),
  ]);
  const booleanLabels = { yes: t("yes"), no: t("no") };

  return (
    <main className="mx-auto w-full max-w-5xl flex-1 px-4 py-8">
      <Button variant="ghost" size="sm" className="mb-4" asChild>
        <Link href="/vehicles">
          <ArrowLeft className="size-4" />
          {t("title")}
        </Link>
      </Button>

      <div className="grid gap-8 lg:grid-cols-2">
        <div className="relative aspect-[4/3] overflow-hidden rounded-lg bg-muted">
          {vehicle.imageUrl ? (
            <Image
              src={vehicle.imageUrl}
              alt={`${vehicle.brand} ${vehicle.model}`}
              fill
              priority
              sizes="(max-width: 1024px) 100vw, 50vw"
              className="object-cover"
            />
          ) : (
            <div className="flex h-full items-center justify-center text-muted-foreground">
              <ImageOff className="size-10" />
            </div>
          )}
        </div>

        <div className="grid h-fit gap-4">
          <div className="grid gap-2">
            <div className="flex items-center gap-3">
              <span className="text-xs font-medium uppercase tracking-wide text-primary">
                {label(type.labels, locale)}
              </span>
              <StatusBadge status={vehicle.status}>
                {t(`status${vehicle.status}`)}
              </StatusBadge>
            </div>
            <h1 className="text-3xl font-semibold tracking-tight">
              {vehicle.brand} {vehicle.model}
            </h1>
            <p className="text-muted-foreground">
              {t("year")}: {vehicle.year}
            </p>
          </div>

          <div>
            <div className="text-3xl font-semibold text-primary">
              {formatPrice(vehicle.priceCents, locale)}
            </div>
            <div className="text-sm text-muted-foreground">{t("vatNote")}</div>
          </div>

          <div className="grid gap-2">
            <h2 className="font-semibold">{t("specs")}</h2>
            <div className="rounded-lg border">
              <Table>
                <TableBody>
                  {type.attributeSchema.map((def) => (
                    <TableRow key={def.key}>
                      <TableCell className="text-muted-foreground">
                        {label(def.labels, locale)}
                      </TableCell>
                      <TableCell className="text-right font-medium">
                        {formatAttributeValue(
                          def,
                          vehicle.attributes[def.key],
                          locale,
                          booleanLabels,
                        )}
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </div>
          </div>
        </div>
      </div>
    </main>
  );
}
