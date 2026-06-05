"use client";

import { useLocale } from "next-intl";
import { useRouter } from "next/navigation";
import { Button } from "@/components/ui/button";

function setLocaleCookie(locale: string) {
  document.cookie = `NEXT_LOCALE=${locale}; path=/; max-age=31536000; samesite=lax`;
}

export function LocaleSwitcher() {
  const locale = useLocale();
  const router = useRouter();

  function switchTo(next: string) {
    setLocaleCookie(next);
    router.refresh();
  }

  return (
    <div className="flex items-center gap-1 text-sm">
      {(["en", "de"] as const).map((candidate) => (
        <Button
          key={candidate}
          variant={locale === candidate ? "secondary" : "ghost"}
          size="sm"
          className="px-2 uppercase"
          onClick={() => switchTo(candidate)}
          aria-pressed={locale === candidate}
        >
          {candidate}
        </Button>
      ))}
    </div>
  );
}
