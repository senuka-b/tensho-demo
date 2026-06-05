import Image from "next/image";
import Link from "next/link";
import { getLocale, getTranslations } from "next-intl/server";
import { ImageOff } from "lucide-react";
import { Card, CardContent } from "@/components/ui/card";
import { CompareToggle } from "./compare-toggle";
import { FavoriteToggle } from "./favorite-toggle";
import { StatusBadge } from "./status-badge";
import { formatPrice } from "@/lib/format";
import type { CatalogVehicle } from "@/lib/types";

export async function VehicleCard({
  vehicle,
  typeLabel,
}: {
  vehicle: CatalogVehicle;
  typeLabel: string;
}) {
  const locale = await getLocale();
  const t = await getTranslations("catalog");

  return (
    <Link href={`/vehicles/${vehicle.id}`} className="group">
      <Card className="overflow-hidden py-0 transition-shadow hover:shadow-md">
        <div className="relative aspect-[4/3] bg-muted">
          {vehicle.imageUrl ? (
            <Image
              src={vehicle.imageUrl}
              alt={`${vehicle.brand} ${vehicle.model}`}
              fill
              sizes="(max-width: 640px) 100vw, (max-width: 1024px) 50vw, 33vw"
              className="object-cover transition-transform duration-300 group-hover:scale-[1.02]"
            />
          ) : (
            <div className="flex h-full items-center justify-center text-muted-foreground">
              <ImageOff className="size-8" />
            </div>
          )}
          <div className="absolute left-3 top-3">
            <StatusBadge status={vehicle.status}>
              {t(`status${vehicle.status}`)}
            </StatusBadge>
          </div>
          <div className="absolute right-3 top-3 flex gap-1.5">
            <FavoriteToggle id={vehicle.id} />
            <CompareToggle id={vehicle.id} />
          </div>
        </div>
        <CardContent className="grid gap-1 px-4 pb-4">
          <div className="text-xs font-medium uppercase tracking-wide text-primary">
            {typeLabel}
          </div>
          <div className="flex items-baseline justify-between gap-2">
            <h3 className="font-semibold leading-tight">
              {vehicle.brand} {vehicle.model}
            </h3>
            <span className="text-sm text-muted-foreground">{vehicle.year}</span>
          </div>
          <div className="mt-1">
            <span className="text-lg font-semibold text-primary">
              {formatPrice(vehicle.priceCents, locale)}
            </span>
            <span className="ml-2 text-xs text-muted-foreground">{t("vatNote")}</span>
          </div>
        </CardContent>
      </Card>
    </Link>
  );
}
