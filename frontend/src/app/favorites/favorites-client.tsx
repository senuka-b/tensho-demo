"use client";

import Image from "next/image";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { useEffect } from "react";
import { useQuery } from "@tanstack/react-query";
import { useLocale, useTranslations } from "next-intl";
import { ImageOff } from "lucide-react";
import { FavoriteToggle } from "@/components/catalog/favorite-toggle";
import { StatusBadge } from "@/components/catalog/status-badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { Skeleton } from "@/components/ui/skeleton";
import { useSession } from "@/hooks/use-session";
import { api } from "@/lib/api";
import { formatPrice } from "@/lib/format";
import type { CatalogVehicle } from "@/lib/types";

export function FavoritesClient() {
  const t = useTranslations("favorites");
  const tCatalog = useTranslations("catalog");
  const locale = useLocale();
  const router = useRouter();
  const { data: user, isLoading: sessionLoading } = useSession();

  useEffect(() => {
    if (!sessionLoading && !user) {
      router.replace("/login");
    }
  }, [sessionLoading, user, router]);

  const { data: vehicles, isLoading } = useQuery({
    queryKey: ["favorites"],
    queryFn: () => api<CatalogVehicle[]>("/api/v1/favorites"),
    enabled: !!user,
  });

  if (sessionLoading || !user || isLoading) {
    return (
      <main className="mx-auto w-full max-w-6xl flex-1 px-4 py-8">
        <Skeleton className="mb-6 h-8 w-40" />
        <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
          {Array.from({ length: 3 }).map((_, index) => (
            <Skeleton key={index} className="aspect-[4/3] w-full" />
          ))}
        </div>
      </main>
    );
  }

  if (!vehicles || vehicles.length === 0) {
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

  return (
    <main className="mx-auto w-full max-w-6xl flex-1 px-4 py-8">
      <h1 className="mb-6 text-2xl font-semibold tracking-tight">{t("title")}</h1>
      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
        {vehicles.map((vehicle) => (
          <Link key={vehicle.id} href={`/vehicles/${vehicle.id}`} className="group">
            <Card className="overflow-hidden py-0 transition-shadow hover:shadow-md">
              <div className="relative aspect-[4/3] bg-muted">
                {vehicle.imageUrl ? (
                  <Image
                    src={vehicle.imageUrl}
                    alt={`${vehicle.brand} ${vehicle.model}`}
                    fill
                    sizes="(max-width: 640px) 100vw, 33vw"
                    className="object-cover"
                  />
                ) : (
                  <div className="flex h-full items-center justify-center text-muted-foreground">
                    <ImageOff className="size-8" />
                  </div>
                )}
                <div className="absolute left-3 top-3">
                  <StatusBadge status={vehicle.status}>
                    {tCatalog(`status${vehicle.status}`)}
                  </StatusBadge>
                </div>
                <div className="absolute right-3 top-3">
                  <FavoriteToggle id={vehicle.id} />
                </div>
              </div>
              <CardContent className="grid gap-1 px-4 pb-4">
                <div className="flex items-baseline justify-between gap-2">
                  <h3 className="font-semibold leading-tight">
                    {vehicle.brand} {vehicle.model}
                  </h3>
                  <span className="text-sm text-muted-foreground">{vehicle.year}</span>
                </div>
                <span className="text-lg font-semibold text-primary">
                  {formatPrice(vehicle.priceCents, locale)}
                </span>
              </CardContent>
            </Card>
          </Link>
        ))}
      </div>
    </main>
  );
}
