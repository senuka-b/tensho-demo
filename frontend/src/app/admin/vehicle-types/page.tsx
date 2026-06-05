"use client";

import { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useLocale, useTranslations } from "next-intl";
import { Pencil, Plus, Trash2 } from "lucide-react";
import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Skeleton } from "@/components/ui/skeleton";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";
import { api, ApiError } from "@/lib/api";
import { label } from "@/lib/catalog";
import type { VehicleType } from "@/lib/types";
import { TypeFormDialog } from "./type-form-dialog";

export default function AdminVehicleTypesPage() {
  const t = useTranslations("admin");
  const tCommon = useTranslations("common");
  const locale = useLocale();
  const queryClient = useQueryClient();

  const [formOpen, setFormOpen] = useState(false);
  const [editing, setEditing] = useState<VehicleType | null>(null);
  const [deleting, setDeleting] = useState<VehicleType | null>(null);

  const { data: types, isLoading, isError } = useQuery({
    queryKey: ["vehicle-types"],
    queryFn: () => api<VehicleType[]>("/api/v1/vehicle-types"),
  });

  function invalidate() {
    queryClient.invalidateQueries({ queryKey: ["vehicle-types"] });
  }

  const deleteMutation = useMutation({
    mutationFn: (id: number) =>
      api<void>(`/api/v1/admin/vehicle-types/${id}`, { method: "DELETE" }),
    onSuccess: () => {
      toast.success(t("deleted"));
      setDeleting(null);
      invalidate();
    },
    onError: (error) => {
      toast.error(
        error instanceof ApiError && error.status === 409 ? t("typeInUse") : String(error),
      );
      setDeleting(null);
    },
  });

  if (isLoading) {
    return <Skeleton className="h-96 w-full" />;
  }
  if (isError || !types) {
    return <p className="text-muted-foreground">{t("loadError")}</p>;
  }

  return (
    <div className="grid gap-4">
      <div className="flex justify-end">
        <Button
          onClick={() => {
            setEditing(null);
            setFormOpen(true);
          }}
        >
          <Plus className="size-4" />
          {t("newType")}
        </Button>
      </div>

      <div className="rounded-lg border">
        <Table>
          <TableHeader>
            <TableRow>
              <TableHead>{t("typeKey")}</TableHead>
              <TableHead>{t("labelEn")}</TableHead>
              <TableHead>{t("labelDe")}</TableHead>
              <TableHead>{t("attributes")}</TableHead>
              <TableHead className="w-24">{t("actions")}</TableHead>
            </TableRow>
          </TableHeader>
          <TableBody>
            {types.map((type) => (
              <TableRow key={type.id}>
                <TableCell className="font-mono text-sm">{type.typeKey}</TableCell>
                <TableCell>{type.labels.en}</TableCell>
                <TableCell>{type.labels.de}</TableCell>
                <TableCell className="text-muted-foreground">
                  {t("attrCount", { count: type.attributeSchema.length })}
                </TableCell>
                <TableCell>
                  <div className="flex gap-1">
                    <Button
                      variant="ghost"
                      size="icon"
                      className="size-8"
                      title={t("editType")}
                      onClick={() => {
                        setEditing(type);
                        setFormOpen(true);
                      }}
                    >
                      <Pencil className="size-4" />
                    </Button>
                    <Button
                      variant="ghost"
                      size="icon"
                      className="size-8 text-destructive"
                      title={t("delete")}
                      onClick={() => setDeleting(type)}
                    >
                      <Trash2 className="size-4" />
                    </Button>
                  </div>
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </div>

      <TypeFormDialog
        open={formOpen}
        onOpenChange={setFormOpen}
        type={editing}
        onSaved={invalidate}
      />

      <Dialog open={deleting !== null} onOpenChange={(open) => !open && setDeleting(null)}>
        <DialogContent className="max-w-sm">
          <DialogHeader>
            <DialogTitle>{t("deleteTypeTitle")}</DialogTitle>
            <DialogDescription>
              {deleting && label(deleting.labels, locale)} — {t("deleteBody")}
            </DialogDescription>
          </DialogHeader>
          <DialogFooter>
            <Button variant="ghost" onClick={() => setDeleting(null)}>
              {tCommon("cancel")}
            </Button>
            <Button
              variant="destructive"
              disabled={deleteMutation.isPending}
              onClick={() => deleting && deleteMutation.mutate(deleting.id)}
            >
              {t("delete")}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}
