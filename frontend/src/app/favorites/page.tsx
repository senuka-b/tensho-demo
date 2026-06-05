import { getTranslations } from "next-intl/server";
import { FavoritesClient } from "./favorites-client";

export async function generateMetadata() {
  const t = await getTranslations("favorites");
  return { title: t("title") };
}

export default function FavoritesPage() {
  return <FavoritesClient />;
}
