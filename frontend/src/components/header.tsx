import Link from "next/link";
import { getTranslations } from "next-intl/server";
import { Zap } from "lucide-react";
import { LocaleSwitcher } from "./locale-switcher";
import { UserMenu } from "./user-menu";

export async function Header() {
  const t = await getTranslations();

  return (
    <header className="sticky top-0 z-40 border-b bg-background/95 backdrop-blur">
      <div className="mx-auto flex h-14 max-w-6xl items-center justify-between gap-4 px-4">
        <div className="flex items-center gap-6">
          <Link href="/" className="flex items-center gap-2 font-semibold">
            <span className="flex size-7 items-center justify-center rounded-md bg-primary text-primary-foreground">
              <Zap className="size-4" />
            </span>
            {t("common.appName")}
          </Link>
          <nav className="flex items-center gap-1 text-sm">
            <Link
              href="/vehicles"
              className="rounded-md px-3 py-1.5 text-muted-foreground transition-colors hover:bg-accent hover:text-accent-foreground"
            >
              {t("nav.vehicles")}
            </Link>
            <Link
              href="/compare"
              className="rounded-md px-3 py-1.5 text-muted-foreground transition-colors hover:bg-accent hover:text-accent-foreground"
            >
              {t("nav.compare")}
            </Link>
          </nav>
        </div>
        <div className="flex items-center gap-2">
          <LocaleSwitcher />
          <UserMenu />
        </div>
      </div>
    </header>
  );
}
