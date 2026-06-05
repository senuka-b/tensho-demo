"use client";

import { useRouter } from "next/navigation";
import { useTranslations } from "next-intl";
import { Heart } from "lucide-react";
import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import { useFavoriteIds, useToggleFavorite } from "@/hooks/use-favorites";
import { useSession } from "@/hooks/use-session";
import { cn } from "@/lib/utils";

export function FavoriteToggle({ id }: { id: number }) {
  const t = useTranslations("favorites");
  const router = useRouter();
  const { data: user } = useSession();
  const { data: ids } = useFavoriteIds();
  const toggle = useToggleFavorite();
  const saved = !!ids?.includes(id);

  return (
    <Button
      type="button"
      size="icon"
      variant="secondary"
      className="size-8"
      aria-pressed={saved}
      title={saved ? t("remove") : t("add")}
      onClick={(event) => {
        event.preventDefault();
        event.stopPropagation();
        if (!user) {
          toast.info(t("loginRequired"));
          router.push("/login");
          return;
        }
        toggle.mutate({ id, saved });
      }}
    >
      <Heart className={cn("size-4", saved && "fill-primary text-primary")} />
    </Button>
  );
}
