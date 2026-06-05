"use client";

import { useState } from "react";
import { useForm } from "react-hook-form";
import { useLocale, useTranslations } from "next-intl";
import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import { Checkbox } from "@/components/ui/checkbox";
import {
  Dialog,
  DialogContent,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { api, ApiError } from "@/lib/api";
import { label } from "@/lib/catalog";
import type { AttributeDef, CatalogVehicle, VehicleType } from "@/lib/types";

type FormValues = {
  typeKey: string;
  brand: string;
  model: string;
  year: number;
  priceEur: number;
  imageUrl: string;
  attrs: Record<string, string | number | boolean>;
};

/**
 * Create/edit form for vehicles. The attribute inputs are generated from the
 * selected type's schema; server-side validation errors come back per field
 * and are mapped onto the matching inputs.
 */
export function VehicleFormDialog({
  open,
  onOpenChange,
  types,
  vehicle,
  onSaved,
}: {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  types: VehicleType[];
  vehicle: CatalogVehicle | null;
  onSaved: () => void;
}) {
  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-h-[85vh] overflow-y-auto sm:max-w-lg">
        {open && (
          <VehicleForm
            key={vehicle?.id ?? "new"}
            onOpenChange={onOpenChange}
            types={types}
            vehicle={vehicle}
            onSaved={onSaved}
          />
        )}
      </DialogContent>
    </Dialog>
  );
}

function VehicleForm({
  onOpenChange,
  types,
  vehicle,
  onSaved,
}: {
  onOpenChange: (open: boolean) => void;
  types: VehicleType[];
  vehicle: CatalogVehicle | null;
  onSaved: () => void;
}) {
  const t = useTranslations("admin");
  const locale = useLocale();
  const [typeKey, setTypeKey] = useState(vehicle?.typeKey ?? types[0]?.typeKey ?? "");

  const {
    register,
    handleSubmit,
    setError,
    setValue,
    watch,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({
    defaultValues: vehicle
      ? {
          typeKey: vehicle.typeKey,
          brand: vehicle.brand,
          model: vehicle.model,
          year: vehicle.year,
          priceEur: vehicle.priceCents / 100,
          imageUrl: vehicle.imageUrl ?? "",
          attrs: Object.fromEntries(
            Object.entries(vehicle.attributes).map(([key, value]) => [
              key,
              value as string | number | boolean,
            ]),
          ),
        }
      : {
          typeKey: types[0]?.typeKey ?? "",
          brand: "",
          model: "",
          year: new Date().getFullYear(),
          priceEur: 0,
          imageUrl: "",
          attrs: {},
        },
  });

  const selectedType = types.find((candidate) => candidate.typeKey === typeKey);

  async function onSubmit(values: FormValues) {
    const attributes: Record<string, unknown> = {};
    for (const def of selectedType?.attributeSchema ?? []) {
      const raw = values.attrs?.[def.key];
      if (raw === "" || raw === undefined || raw === null) {
        continue;
      }
      attributes[def.key] = def.type === "number" ? Number(raw) : raw;
    }

    const payload = {
      brand: values.brand,
      model: values.model,
      year: Number(values.year),
      priceCents: Math.round(Number(values.priceEur) * 100),
      attributes,
      imageUrl: values.imageUrl || null,
    };

    try {
      if (vehicle) {
        await api(`/api/v1/admin/vehicles/${vehicle.id}`, {
          method: "PUT",
          body: JSON.stringify({ ...payload, version: vehicle.version }),
        });
      } else {
        await api("/api/v1/admin/vehicles", {
          method: "POST",
          body: JSON.stringify({ ...payload, typeKey }),
        });
      }
      toast.success(t("saved"));
      onOpenChange(false);
      onSaved();
    } catch (error) {
      if (error instanceof ApiError) {
        if (error.status === 409) {
          toast.error(t("conflict"));
          onOpenChange(false);
          onSaved();
          return;
        }
        const fieldErrors = error.problem.errors ?? {};
        let mapped = false;
        for (const [field, message] of Object.entries(fieldErrors)) {
          mapped = true;
          if (field.startsWith("attributes.")) {
            setError(`attrs.${field.substring(11)}`, { message });
          } else if (["brand", "model", "year", "typeKey"].includes(field)) {
            setError(field as "brand" | "model" | "year" | "typeKey", { message });
          } else if (field === "priceCents") {
            setError("priceEur", { message });
          }
        }
        if (!mapped) {
          toast.error(error.message);
        }
        return;
      }
      toast.error(String(error));
    }
  }

  return (
    <>
      <DialogHeader>
        <DialogTitle>{vehicle ? t("editVehicle") : t("newVehicle")}</DialogTitle>
      </DialogHeader>
      <form onSubmit={handleSubmit(onSubmit)} className="grid gap-4" noValidate>
          {!vehicle && (
            <div className="grid gap-2">
              <Label>{t("type")}</Label>
              <Select
                value={typeKey}
                onValueChange={(next) => {
                  setTypeKey(next);
                  setValue("attrs", {});
                }}
              >
                <SelectTrigger className="w-full">
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  {types.map((candidate) => (
                    <SelectItem key={candidate.typeKey} value={candidate.typeKey}>
                      {label(candidate.labels, locale)}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
          )}

          <div className="grid grid-cols-2 gap-4">
            <Field label={t("brand")} error={errors.brand?.message}>
              <Input {...register("brand", { required: t("required_error") })} />
            </Field>
            <Field label={t("model")} error={errors.model?.message}>
              <Input {...register("model", { required: t("required_error") })} />
            </Field>
            <Field label={t("year")} error={errors.year?.message}>
              <Input
                type="number"
                {...register("year", { required: t("required_error"), min: 1950, max: 2100 })}
              />
            </Field>
            <Field label={t("price")} error={errors.priceEur?.message}>
              <Input
                type="number"
                step="0.01"
                {...register("priceEur", { required: t("required_error"), min: 0.01 })}
              />
            </Field>
          </div>

          <Field label={t("imageUrl")} error={errors.imageUrl?.message}>
            <Input {...register("imageUrl")} placeholder="https://…" />
          </Field>

          {selectedType && selectedType.attributeSchema.length > 0 && (
            <fieldset className="grid gap-4 rounded-lg border p-4">
              <legend className="px-1 text-sm font-medium">{t("attributes")}</legend>
              {selectedType.attributeSchema.map((def) => (
                <AttributeInput
                  key={`${selectedType.typeKey}-${def.key}`}
                  def={def}
                  locale={locale}
                  error={errors.attrs?.[def.key]?.message as string | undefined}
                  register={register}
                  watch={watch}
                  setValue={setValue}
                />
              ))}
            </fieldset>
          )}

        <DialogFooter>
          <Button type="submit" disabled={isSubmitting}>
            {t("save")}
          </Button>
        </DialogFooter>
      </form>
    </>
  );
}

function Field({
  label: title,
  error,
  children,
}: {
  label: string;
  error?: string;
  children: React.ReactNode;
}) {
  return (
    <div className="grid gap-2">
      <Label>{title}</Label>
      {children}
      {error && <p className="text-sm text-destructive">{error}</p>}
    </div>
  );
}

function AttributeInput({
  def,
  locale,
  error,
  register,
  watch,
  setValue,
}: {
  def: AttributeDef;
  locale: string;
  error?: string;
  register: ReturnType<typeof useForm<FormValues>>["register"];
  watch: ReturnType<typeof useForm<FormValues>>["watch"];
  setValue: ReturnType<typeof useForm<FormValues>>["setValue"];
}) {
  const title =
    label(def.labels, locale) + (def.unit ? ` (${def.unit})` : "") + (def.required ? " *" : "");
  const path = `attrs.${def.key}` as const;

  if (def.type === "boolean") {
    const checked = watch(path) === true;
    return (
      <div className="grid gap-1">
        <div className="flex items-center gap-2">
          <Checkbox
            id={path}
            checked={checked}
            onCheckedChange={(state) => setValue(path, state === true)}
          />
          <Label htmlFor={path}>{title}</Label>
        </div>
        {error && <p className="text-sm text-destructive">{error}</p>}
      </div>
    );
  }

  if (def.type === "enum") {
    const value = watch(path);
    return (
      <Field label={title} error={error}>
        <Select
          value={typeof value === "string" ? value : ""}
          onValueChange={(next) => setValue(path, next)}
        >
          <SelectTrigger className="w-full">
            <SelectValue />
          </SelectTrigger>
          <SelectContent>
            {(def.enumValues ?? []).map((candidate) => (
              <SelectItem key={candidate} value={candidate}>
                {candidate}
              </SelectItem>
            ))}
          </SelectContent>
        </Select>
      </Field>
    );
  }

  return (
    <Field label={title} error={error}>
      <Input
        type={def.type === "number" ? "number" : "text"}
        step={def.type === "number" ? "any" : undefined}
        {...register(path)}
      />
    </Field>
  );
}
