"use client";

import { useMemo, useState } from "react";
import { useRouter } from "next/navigation";
import { useLocale, useTranslations } from "next-intl";
import { Button } from "@/components/ui/button";
import { Checkbox } from "@/components/ui/checkbox";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { Separator } from "@/components/ui/separator";
import { label } from "@/lib/catalog";
import type { AttributeDef, VehicleType } from "@/lib/types";

const ANY = "__any";

/**
 * The filter sidebar is generated from the vehicle types' attribute schemas —
 * adding a new type (or attribute) in the admin registry makes its filters
 * appear here without any code change.
 */
export function FilterSidebar({
  types,
  initial,
}: {
  types: VehicleType[];
  initial: Record<string, string>;
}) {
  const t = useTranslations("catalog");
  const locale = useLocale();
  const router = useRouter();

  const [type, setType] = useState(initial.type ?? ANY);
  const [q, setQ] = useState(initial.q ?? "");
  const [status, setStatus] = useState(initial.status ?? ANY);
  const [priceMin, setPriceMin] = useState(
    initial.priceMin ? String(Number(initial.priceMin) / 100) : "",
  );
  const [priceMax, setPriceMax] = useState(
    initial.priceMax ? String(Number(initial.priceMax) / 100) : "",
  );
  const [attrs, setAttrs] = useState<Record<string, string>>(() => {
    const fromUrl: Record<string, string> = {};
    for (const [key, value] of Object.entries(initial)) {
      if (key.startsWith("attr.")) {
        fromUrl[key.substring(5)] = value;
      }
    }
    return fromUrl;
  });

  const selectedType = useMemo(
    () => types.find((candidate) => candidate.typeKey === type),
    [types, type],
  );

  function setAttr(key: string, value: string) {
    setAttrs((current) => {
      const next = { ...current };
      if (value === "" || value === ANY) {
        delete next[key];
      } else {
        next[key] = value;
      }
      return next;
    });
  }

  function changeType(next: string) {
    setType(next);
    setAttrs({});
  }

  function apply() {
    const params = new URLSearchParams();
    if (type !== ANY) params.set("type", type);
    if (q.trim()) params.set("q", q.trim());
    if (status !== ANY) params.set("status", status);
    if (priceMin) params.set("priceMin", String(Math.round(Number(priceMin) * 100)));
    if (priceMax) params.set("priceMax", String(Math.round(Number(priceMax) * 100)));
    if (type !== ANY) {
      for (const [key, value] of Object.entries(attrs)) {
        params.set(`attr.${key}`, value);
      }
    }
    if (initial.sort) params.set("sort", initial.sort);
    router.push(`/vehicles?${params.toString()}`);
  }

  function reset() {
    setType(ANY);
    setQ("");
    setStatus(ANY);
    setPriceMin("");
    setPriceMax("");
    setAttrs({});
    router.push("/vehicles");
  }

  return (
    <aside className="grid h-fit gap-5 rounded-lg border p-4">
      <h2 className="font-semibold">{t("filters")}</h2>

      <div className="grid gap-2">
        <Input
          value={q}
          onChange={(event) => setQ(event.target.value)}
          placeholder={t("searchPlaceholder")}
          onKeyDown={(event) => event.key === "Enter" && apply()}
        />
      </div>

      <div className="grid gap-2">
        <Label>{t("allTypes")}</Label>
        <Select value={type} onValueChange={changeType}>
          <SelectTrigger className="w-full">
            <SelectValue />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value={ANY}>{t("allTypes")}</SelectItem>
            {types.map((candidate) => (
              <SelectItem key={candidate.typeKey} value={candidate.typeKey}>
                {label(candidate.labels, locale)}
              </SelectItem>
            ))}
          </SelectContent>
        </Select>
      </div>

      <div className="grid gap-2">
        <Label>{t("price")}</Label>
        <div className="flex items-center gap-2">
          <Input
            type="number"
            inputMode="numeric"
            min={0}
            placeholder={t("min")}
            value={priceMin}
            onChange={(event) => setPriceMin(event.target.value)}
          />
          <span className="text-muted-foreground">–</span>
          <Input
            type="number"
            inputMode="numeric"
            min={0}
            placeholder={t("max")}
            value={priceMax}
            onChange={(event) => setPriceMax(event.target.value)}
          />
        </div>
      </div>

      <div className="grid gap-2">
        <Label>{t("status")}</Label>
        <Select value={status} onValueChange={setStatus}>
          <SelectTrigger className="w-full">
            <SelectValue />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value={ANY}>{t("anyStatus")}</SelectItem>
            {(["AVAILABLE", "RESERVED", "SOLD"] as const).map((candidate) => (
              <SelectItem key={candidate} value={candidate}>
                {t(`status${candidate}`)}
              </SelectItem>
            ))}
          </SelectContent>
        </Select>
      </div>

      {selectedType && selectedType.attributeSchema.some((def) => def.filterable) && (
        <>
          <Separator />
          <div className="grid gap-4">
            {selectedType.attributeSchema
              .filter((def) => def.filterable)
              .map((def) => (
                <AttributeFilter
                  key={def.key}
                  def={def}
                  locale={locale}
                  attrs={attrs}
                  setAttr={setAttr}
                  minLabel={t("min")}
                  maxLabel={t("max")}
                />
              ))}
          </div>
        </>
      )}

      <Separator />
      <div className="grid gap-2">
        <Button onClick={apply}>{t("apply")}</Button>
        <Button variant="ghost" onClick={reset}>
          {t("reset")}
        </Button>
      </div>
    </aside>
  );
}

function AttributeFilter({
  def,
  locale,
  attrs,
  setAttr,
  minLabel,
  maxLabel,
}: {
  def: AttributeDef;
  locale: string;
  attrs: Record<string, string>;
  setAttr: (key: string, value: string) => void;
  minLabel: string;
  maxLabel: string;
}) {
  const title = label(def.labels, locale) + (def.unit ? ` (${def.unit})` : "");

  if (def.filterType === "range") {
    return (
      <div className="grid gap-2">
        <Label>{title}</Label>
        <div className="flex items-center gap-2">
          <Input
            type="number"
            inputMode="numeric"
            placeholder={minLabel}
            value={attrs[`${def.key}.min`] ?? ""}
            onChange={(event) => setAttr(`${def.key}.min`, event.target.value)}
          />
          <span className="text-muted-foreground">–</span>
          <Input
            type="number"
            inputMode="numeric"
            placeholder={maxLabel}
            value={attrs[`${def.key}.max`] ?? ""}
            onChange={(event) => setAttr(`${def.key}.max`, event.target.value)}
          />
        </div>
      </div>
    );
  }

  if (def.filterType === "boolean") {
    const checked = attrs[def.key] === "true";
    return (
      <div className="flex items-center gap-2">
        <Checkbox
          id={`attr-${def.key}`}
          checked={checked}
          onCheckedChange={(state) => setAttr(def.key, state === true ? "true" : "")}
        />
        <Label htmlFor={`attr-${def.key}`}>{title}</Label>
      </div>
    );
  }

  if (def.filterType === "select" && def.enumValues?.length) {
    return (
      <div className="grid gap-2">
        <Label>{title}</Label>
        <Select
          value={attrs[def.key] ?? "__any"}
          onValueChange={(value) => setAttr(def.key, value)}
        >
          <SelectTrigger className="w-full">
            <SelectValue />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="__any">—</SelectItem>
            {def.enumValues.map((candidate) => (
              <SelectItem key={candidate} value={candidate}>
                {candidate}
              </SelectItem>
            ))}
          </SelectContent>
        </Select>
      </div>
    );
  }

  return (
    <div className="grid gap-2">
      <Label>{title}</Label>
      <Input
        value={attrs[def.key] ?? ""}
        onChange={(event) => setAttr(def.key, event.target.value)}
      />
    </div>
  );
}
