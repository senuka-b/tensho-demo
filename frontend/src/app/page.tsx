import Link from "next/link";
import { getTranslations } from "next-intl/server";
import { ArrowRight } from "lucide-react";
import { Button } from "@/components/ui/button";

export default async function Home() {
  const t = await getTranslations("home");

  return (
    <main className="flex flex-1 flex-col items-center justify-center gap-6 p-8">
      <span className="rounded-full bg-accent px-4 py-1 text-sm font-medium text-accent-foreground">
        {t("badge")}
      </span>
      <h1 className="max-w-2xl text-balance text-center text-4xl font-semibold tracking-tight sm:text-5xl">
        {t("title")}
      </h1>
      <p className="max-w-md text-balance text-center text-muted-foreground">
        {t("subtitle")}
      </p>
      <Button size="lg" asChild>
        <Link href="/vehicles">
          {t("cta")}
          <ArrowRight className="size-4" />
        </Link>
      </Button>
    </main>
  );
}
