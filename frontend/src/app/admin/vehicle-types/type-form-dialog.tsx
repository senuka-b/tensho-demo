"use client";

import { useEffect, useState } from "react";
import { useFieldArray, useForm } from "react-hook-form";
import { useTranslations } from "next-intl";
import { Plus, Trash2 } from "lucide-react";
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
import { Separator } from "@/components/ui/separator";
import { api, ApiError } from "@/lib/api";
import type { VehicleType } from "@/lib/types";

const FILTER_TYPES: Record<string, string[]> = {
  number: ["range", "select"],
  string: ["text", "select"],
  boolean: ["boolean"],
  enum: ["select"],
};

type AttrRow = {
  key: string;
  type: "number" | "string" | "boolean" | "enum";
  unit: string;
  labelEn: string;
  labelDe: string;
  required: boolean;
  filterable: boolean;
  filterType: string;
  enumValues: string;
};

type FormValues = {
  typeKey: string;
  labelEn: string;
  labelDe: string;
  attrs: AttrRow[];
};

const EMPTY_ROW: AttrRow = {
  key: "",
  type: "number",
  unit: "",
  labelEn: "",
  labelDe: "",
  required: false,
  filterable: true,
  filterType: "range",
  enumValues: "",
};

/**
 * The vehicle-type builder: defines a type and its attribute schema entirely
 * as data. A type created here is immediately live across the public catalog
 * — filters, detail pages and vehicle forms — without a deployment.
 */
export function TypeFormDialog({
  open,
  onOpenChange,
  type,
  onSaved,
}: {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  type: VehicleType | null;
  onSaved: () => void;
}) {
  const t = useTranslations("admin");
  const [serverError, setServerError] = useState<string | null>(null);

  const {
    register,
    control,
    handleSubmit,
    reset,
    watch,
    setValue,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({ defaultValues: { attrs: [] } });

  const { fields, append, remove } = useFieldArray({ control, name: "attrs" });

  useEffect(() => {
    if (!open) {
      return;
    }
    setServerError(null);
    if (type) {
      reset({
        typeKey: type.typeKey,
        labelEn: type.labels.en ?? "",
        labelDe: type.labels.de ?? "",
        attrs: type.attributeSchema.map((def) => ({
          key: def.key,
          type: def.type,
          unit: def.unit ?? "",
          labelEn: def.labels.en ?? "",
          labelDe: def.labels.de ?? "",
          required: def.required,
          filterable: def.filterable,
          filterType: def.filterType ?? FILTER_TYPES[def.type][0],
          enumValues: (def.enumValues ?? []).join(", "),
        })),
      });
    } else {
      reset({ typeKey: "", labelEn: "", labelDe: "", attrs: [{ ...EMPTY_ROW }] });
    }
  }, [open, type, reset]);

  async function onSubmit(values: FormValues) {
    setServerError(null);
    const payload = {
      labels: { en: values.labelEn, de: values.labelDe },
      attributeSchema: values.attrs.map((row) => ({
        key: row.key,
        type: row.type,
        unit: row.unit || null,
        labels: { en: row.labelEn, de: row.labelDe },
        required: row.required,
        filterable: row.filterable,
        filterType: row.filterable ? row.filterType : null,
        enumValues:
          row.type === "enum"
            ? row.enumValues.split(",").map((value) => value.trim()).filter(Boolean)
            : null,
      })),
    };

    try {
      if (type) {
        await api(`/api/v1/admin/vehicle-types/${type.id}`, {
          method: "PUT",
          body: JSON.stringify(payload),
        });
      } else {
        await api("/api/v1/admin/vehicle-types", {
          method: "POST",
          body: JSON.stringify({ ...payload, typeKey: values.typeKey }),
        });
      }
      toast.success(t("saved"));
      onOpenChange(false);
      onSaved();
    } catch (error) {
      if (error instanceof ApiError) {
        setServerError(error.message);
        return;
      }
      toast.error(String(error));
    }
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-h-[85vh] overflow-y-auto sm:max-w-2xl">
        <DialogHeader>
          <DialogTitle>{type ? t("editType") : t("newType")}</DialogTitle>
        </DialogHeader>
        <form onSubmit={handleSubmit(onSubmit)} className="grid gap-4" noValidate>
          {!type && (
            <div className="grid gap-2">
              <Label>{t("typeKey")}</Label>
              <Input
                {...register("typeKey", {
                  required: t("required_error"),
                  pattern: {
                    value: /^[a-z][a-z0-9-]{0,49}$/,
                    message: t("typeKeyHint"),
                  },
                })}
                placeholder="e-scooter"
              />
              <p className="text-xs text-muted-foreground">{t("typeKeyHint")}</p>
              {errors.typeKey && (
                <p className="text-sm text-destructive">{errors.typeKey.message}</p>
              )}
            </div>
          )}

          <div className="grid grid-cols-2 gap-4">
            <div className="grid gap-2">
              <Label>{t("labelEn")}</Label>
              <Input {...register("labelEn", { required: t("required_error") })} />
              {errors.labelEn && (
                <p className="text-sm text-destructive">{errors.labelEn.message}</p>
              )}
            </div>
            <div className="grid gap-2">
              <Label>{t("labelDe")}</Label>
              <Input {...register("labelDe", { required: t("required_error") })} />
              {errors.labelDe && (
                <p className="text-sm text-destructive">{errors.labelDe.message}</p>
              )}
            </div>
          </div>

          <Separator />

          <div className="grid gap-4">
            {fields.map((field, index) => {
              const rowType = watch(`attrs.${index}.type`);
              const filterable = watch(`attrs.${index}.filterable`);
              return (
                <div key={field.id} className="grid gap-3 rounded-lg border p-3">
                  <div className="flex items-center justify-between">
                    <span className="text-sm font-medium">
                      {t("attribute")} {index + 1}
                    </span>
                    <Button
                      type="button"
                      variant="ghost"
                      size="icon"
                      className="size-7 text-destructive"
                      onClick={() => remove(index)}
                    >
                      <Trash2 className="size-4" />
                    </Button>
                  </div>
                  <div className="grid grid-cols-2 gap-3 sm:grid-cols-3">
                    <div className="grid gap-1.5">
                      <Label className="text-xs">{t("key")}</Label>
                      <Input
                        className="h-8"
                        placeholder={t("keyHint")}
                        {...register(`attrs.${index}.key`, { required: true })}
                      />
                    </div>
                    <div className="grid gap-1.5">
                      <Label className="text-xs">{t("attrType")}</Label>
                      <Select
                        value={rowType}
                        onValueChange={(next) => {
                          setValue(
                            `attrs.${index}.type`,
                            next as AttrRow["type"],
                          );
                          setValue(
                            `attrs.${index}.filterType`,
                            FILTER_TYPES[next][0],
                          );
                        }}
                      >
                        <SelectTrigger className="h-8 w-full">
                          <SelectValue />
                        </SelectTrigger>
                        <SelectContent>
                          {Object.keys(FILTER_TYPES).map((candidate) => (
                            <SelectItem key={candidate} value={candidate}>
                              {candidate}
                            </SelectItem>
                          ))}
                        </SelectContent>
                      </Select>
                    </div>
                    <div className="grid gap-1.5">
                      <Label className="text-xs">{t("unit")}</Label>
                      <Input className="h-8" {...register(`attrs.${index}.unit`)} />
                    </div>
                    <div className="grid gap-1.5">
                      <Label className="text-xs">{t("labelEn")}</Label>
                      <Input
                        className="h-8"
                        {...register(`attrs.${index}.labelEn`, { required: true })}
                      />
                    </div>
                    <div className="grid gap-1.5">
                      <Label className="text-xs">{t("labelDe")}</Label>
                      <Input
                        className="h-8"
                        {...register(`attrs.${index}.labelDe`, { required: true })}
                      />
                    </div>
                    {filterable && (
                      <div className="grid gap-1.5">
                        <Label className="text-xs">{t("filterType")}</Label>
                        <Select
                          value={watch(`attrs.${index}.filterType`)}
                          onValueChange={(next) =>
                            setValue(`attrs.${index}.filterType`, next)
                          }
                        >
                          <SelectTrigger className="h-8 w-full">
                            <SelectValue />
                          </SelectTrigger>
                          <SelectContent>
                            {(FILTER_TYPES[rowType] ?? []).map((candidate) => (
                              <SelectItem key={candidate} value={candidate}>
                                {candidate}
                              </SelectItem>
                            ))}
                          </SelectContent>
                        </Select>
                      </div>
                    )}
                  </div>
                  {rowType === "enum" && (
                    <div className="grid gap-1.5">
                      <Label className="text-xs">{t("enumValues")}</Label>
                      <Input
                        className="h-8"
                        placeholder={t("enumValuesHint")}
                        {...register(`attrs.${index}.enumValues`)}
                      />
                    </div>
                  )}
                  <div className="flex gap-6">
                    <label className="flex items-center gap-2 text-sm">
                      <Checkbox
                        checked={watch(`attrs.${index}.required`)}
                        onCheckedChange={(state) =>
                          setValue(`attrs.${index}.required`, state === true)
                        }
                      />
                      {t("required")}
                    </label>
                    <label className="flex items-center gap-2 text-sm">
                      <Checkbox
                        checked={filterable}
                        onCheckedChange={(state) =>
                          setValue(`attrs.${index}.filterable`, state === true)
                        }
                      />
                      {t("filterable")}
                    </label>
                  </div>
                </div>
              );
            })}

            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={() => append({ ...EMPTY_ROW })}
            >
              <Plus className="size-4" />
              {t("addAttribute")}
            </Button>
          </div>

          {serverError && (
            <p className="rounded-md bg-destructive/10 p-3 text-sm text-destructive">
              {serverError}
            </p>
          )}

          <DialogFooter>
            <Button type="submit" disabled={isSubmitting}>
              {t("save")}
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  );
}
