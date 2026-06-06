import Image from "next/image";
import Link from "next/link";
import { getTranslations } from "next-intl/server";
import { ArrowRight, Scale } from "lucide-react";
import { Button } from "@/components/ui/button";

const HERO_IMAGE =
  "https://upload.wikimedia.org/wikipedia/commons/thumb/a/ab/Tesla_Model_3_%282023%29_Autofr%C3%BChling_Ulm_IMG_9282.jpg/960px-Tesla_Model_3_%282023%29_Autofr%C3%BChling_Ulm_IMG_9282.jpg";

export default async function Home() {
  const t = await getTranslations();

  return (
    <main className="flex flex-1 flex-col">
      <section className="relative flex min-h-[70vh] items-center overflow-hidden">
        <Image
          src={HERO_IMAGE}
          alt=""
          fill
          priority
          sizes="100vw"
          className="object-cover"
        />
        {/* readability overlay: dark left-to-right + purple tint */}
        <div className="absolute inset-0 bg-gradient-to-r from-black/80 via-black/50 to-black/20" />
        <div className="absolute inset-0 bg-primary/15 mix-blend-multiply" />

        <div className="relative z-10 mx-auto w-full max-w-6xl px-4 py-16">
          <div className="max-w-xl space-y-6">
            <span className="inline-block rounded-full bg-primary px-4 py-1 text-sm font-medium text-primary-foreground">
              {t("home.badge")}
            </span>
            <h1 className="text-balance text-4xl font-semibold tracking-tight text-white sm:text-6xl">
              {t("home.title")}
            </h1>
            <p className="max-w-md text-balance text-lg text-white/80">
              {t("home.subtitle")}
            </p>
            <div className="flex flex-wrap gap-3">
              <Button size="lg" asChild>
                <Link href="/vehicles">
                  {t("home.cta")}
                  <ArrowRight className="size-4" />
                </Link>
              </Button>
              <Button
                size="lg"
                variant="outline"
                className="border-white/40 bg-white/10 text-white backdrop-blur hover:bg-white/20 hover:text-white"
                asChild
              >
                <Link href="/compare">
                  <Scale className="size-4" />
                  {t("nav.compare")}
                </Link>
              </Button>
            </div>
          </div>
        </div>
      </section>
    </main>
  );
}
