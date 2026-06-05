import { getTranslations } from "next-intl/server";
import { CompareClient } from "./compare-client";

export async function generateMetadata() {
  const t = await getTranslations("compare");
  return { title: t("title") };
}

export default function ComparePage() {
  return <CompareClient />;
}
