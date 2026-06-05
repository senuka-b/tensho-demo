"use client";

import { useTranslations } from "next-intl";
import { Scale } from "lucide-react";
import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import { useCompare } from "@/hooks/use-compare";
import { cn } from "@/lib/utils";

export function CompareToggle({ id }: { id: number }) {
  const t = useTranslations("compare");
  const { ids, ready, toggle } = useCompare();
  const selected = ready && ids.includes(id);

  return (
    <Button
      type="button"
      size="icon"
      variant={selected ? "default" : "secondary"}
      className={cn("size-8", selected && "shadow-md")}
      aria-pressed={selected}
      title={selected ? t("remove") : t("add")}
      onClick={(event) => {
        event.preventDefault();
        event.stopPropagation();
        if (toggle(id) === "full") {
          toast.info(t("full"));
        }
      }}
    >
      <Scale className="size-4" />
    </Button>
  );
}
