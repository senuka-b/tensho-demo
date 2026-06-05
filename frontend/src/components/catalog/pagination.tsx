import Link from "next/link";
import { getTranslations } from "next-intl/server";
import { ChevronLeft, ChevronRight } from "lucide-react";
import { Button } from "@/components/ui/button";
import { toQueryString } from "@/lib/catalog";

export async function Pagination({
  page,
  totalPages,
  params,
}: {
  page: number;
  totalPages: number;
  params: Record<string, string>;
}) {
  const t = await getTranslations("catalog");
  if (totalPages <= 1) {
    return null;
  }

  function pageHref(target: number): string {
    return `/vehicles?${toQueryString({ ...params, page: String(target) })}`;
  }

  return (
    <nav className="flex items-center justify-center gap-3" aria-label="pagination">
      <Button variant="outline" size="sm" disabled={page === 0} asChild={page > 0}>
        {page > 0 ? (
          <Link href={pageHref(page - 1)}>
            <ChevronLeft className="size-4" />
            {t("previous")}
          </Link>
        ) : (
          <span>
            <ChevronLeft className="size-4" />
            {t("previous")}
          </span>
        )}
      </Button>
      <span className="text-sm text-muted-foreground">
        {t("pageOf", { page: page + 1, total: totalPages })}
      </span>
      <Button
        variant="outline"
        size="sm"
        disabled={page >= totalPages - 1}
        asChild={page < totalPages - 1}
      >
        {page < totalPages - 1 ? (
          <Link href={pageHref(page + 1)}>
            {t("next")}
            <ChevronRight className="size-4" />
          </Link>
        ) : (
          <span>
            {t("next")}
            <ChevronRight className="size-4" />
          </span>
        )}
      </Button>
    </nav>
  );
}
