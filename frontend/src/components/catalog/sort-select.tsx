"use client";

import { useRouter, useSearchParams } from "next/navigation";
import { useTranslations } from "next-intl";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";

const OPTIONS = [
  { value: "created_desc", key: "sortCreatedDesc" },
  { value: "price_asc", key: "sortPriceAsc" },
  { value: "price_desc", key: "sortPriceDesc" },
  { value: "year_desc", key: "sortYearDesc" },
] as const;

export function SortSelect({ current }: { current: string }) {
  const t = useTranslations("catalog");
  const router = useRouter();
  const searchParams = useSearchParams();

  function change(sort: string) {
    const params = new URLSearchParams(searchParams.toString());
    params.set("sort", sort);
    params.delete("page");
    router.push(`/vehicles?${params.toString()}`);
  }

  return (
    <Select value={current || "created_desc"} onValueChange={change}>
      <SelectTrigger className="w-48" aria-label={t("sort")}>
        <SelectValue />
      </SelectTrigger>
      <SelectContent>
        {OPTIONS.map((option) => (
          <SelectItem key={option.value} value={option.value}>
            {t(option.key)}
          </SelectItem>
        ))}
      </SelectContent>
    </Select>
  );
}
