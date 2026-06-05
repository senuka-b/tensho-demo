"use client";

import { useTranslations } from "next-intl";
import { Button } from "@/components/ui/button";

export default function VehiclesError({ reset }: { error: Error; reset: () => void }) {
  const t = useTranslations("common");

  return (
    <main className="flex flex-1 flex-col items-center justify-center gap-4 p-8">
      <p className="text-muted-foreground">{t("error")}</p>
      <Button onClick={reset}>{t("retry")}</Button>
    </main>
  );
}
