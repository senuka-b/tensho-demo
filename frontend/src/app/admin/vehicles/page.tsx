"use client";

import { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useLocale, useTranslations } from "next-intl";
import { MoreHorizontal, Pencil, Plus, Trash2 } from "lucide-react";
import { toast } from "sonner";
import { StatusBadge } from "@/components/catalog/status-badge";
import { Button } from "@/components/ui/button";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu";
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
import { formatPrice } from "@/lib/format";
import type {
  CatalogVehicle,
  SearchResult,
  VehicleStatus,
  VehicleType,
} from "@/lib/types";
import { VehicleFormDialog } from "./vehicle-form-dialog";

const TRANSITIONS: Record<VehicleStatus, VehicleStatus[]> = {
  AVAILABLE: ["RESERVED", "SOLD"],
  RESERVED: ["AVAILABLE", "SOLD"],
  SOLD: [],
};

export default function AdminVehiclesPage() {
  const t = useTranslations("admin");
  const tCatalog = useTranslations("catalog");
  const tCommon = useTranslations("common");
  const locale = useLocale();
  const queryClient = useQueryClient();

  const [formOpen, setFormOpen] = useState(false);
  const [editing, setEditing] = useState<CatalogVehicle | null>(null);
  const [deleting, setDeleting] = useState<CatalogVehicle | null>(null);

  const { data: types } = useQuery({
    queryKey: ["vehicle-types"],
    queryFn: () => api<VehicleType[]>("/api/v1/vehicle-types"),
  });

  const { data: result, isLoading, isError } = useQuery({
    queryKey: ["admin-vehicles"],
    queryFn: () => api<SearchResult>("/api/v1/vehicles?size=50&sort=created_desc"),
  });

  function invalidate() {
    queryClient.invalidateQueries({ queryKey: ["admin-vehicles"] });
  }

  const statusMutation = useMutation({
    mutationFn: ({ id, status }: { id: number; status: VehicleStatus }) =>
      api(`/api/v1/admin/vehicles/${id}/status`, {
        method: "PATCH",
        body: JSON.stringify({ status }),
      }),
    onSuccess: () => {
      toast.success(t("saved"));
      invalidate();
    },
    onError: (error) => {
      toast.error(error instanceof ApiError ? error.message : t("conflict"));
      invalidate();
    },
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) =>
      api<void>(`/api/v1/admin/vehicles/${id}`, { method: "DELETE" }),
    onSuccess: () => {
      toast.success(t("deleted"));
      setDeleting(null);
      invalidate();
    },
    onError: (error) => {
      toast.error(error instanceof ApiError ? error.message : String(error));
      setDeleting(null);
      invalidate();
    },
  });

  if (isLoading || !types) {
    return <Skeleton className="h-96 w-full" />;
  }
  if (isError || !result) {
    return <p className="text-muted-foreground">{t("loadError")}</p>;
  }

  const typeLabels = new Map(
    types.map((type) => [type.typeKey, label(type.labels, locale)]),
  );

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
          {t("newVehicle")}
        </Button>
      </div>

      {result.items.length === 0 ? (
        <p className="text-muted-foreground">{t("noVehicles")}</p>
      ) : (
        <div className="rounded-lg border">
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead>{t("brand")}</TableHead>
                <TableHead>{t("type")}</TableHead>
                <TableHead>{t("year")}</TableHead>
                <TableHead>{t("price")}</TableHead>
                <TableHead>{t("status")}</TableHead>
                <TableHead className="w-12" />
              </TableRow>
            </TableHeader>
            <TableBody>
              {result.items.map((vehicle) => (
                <TableRow key={vehicle.id}>
                  <TableCell className="font-medium">
                    {vehicle.brand} {vehicle.model}
                  </TableCell>
                  <TableCell className="text-muted-foreground">
                    {typeLabels.get(vehicle.typeKey) ?? vehicle.typeKey}
                  </TableCell>
                  <TableCell>{vehicle.year}</TableCell>
                  <TableCell>{formatPrice(vehicle.priceCents, locale)}</TableCell>
                  <TableCell>
                    <StatusBadge status={vehicle.status}>
                      {tCatalog(`status${vehicle.status}`)}
                    </StatusBadge>
                  </TableCell>
                  <TableCell>
                    <DropdownMenu>
                      <DropdownMenuTrigger asChild>
                        <Button variant="ghost" size="icon" className="size-8">
                          <MoreHorizontal className="size-4" />
                        </Button>
                      </DropdownMenuTrigger>
                      <DropdownMenuContent align="end">
                        <DropdownMenuItem
                          onClick={() => {
                            setEditing(vehicle);
                            setFormOpen(true);
                          }}
                        >
                          <Pencil className="size-4" />
                          {t("editVehicle")}
                        </DropdownMenuItem>
                        {TRANSITIONS[vehicle.status].length > 0 && (
                          <>
                            <DropdownMenuSeparator />
                            <DropdownMenuLabel>{t("changeStatus")}</DropdownMenuLabel>
                            {TRANSITIONS[vehicle.status].map((status) => (
                              <DropdownMenuItem
                                key={status}
                                onClick={() =>
                                  statusMutation.mutate({ id: vehicle.id, status })
                                }
                              >
                                {tCatalog(`status${status}`)}
                              </DropdownMenuItem>
                            ))}
                          </>
                        )}
                        <DropdownMenuSeparator />
                        <DropdownMenuItem
                          variant="destructive"
                          onClick={() => setDeleting(vehicle)}
                        >
                          <Trash2 className="size-4" />
                          {t("delete")}
                        </DropdownMenuItem>
                      </DropdownMenuContent>
                    </DropdownMenu>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </div>
      )}

      <VehicleFormDialog
        open={formOpen}
        onOpenChange={setFormOpen}
        types={types}
        vehicle={editing}
        onSaved={invalidate}
      />

      <Dialog open={deleting !== null} onOpenChange={(open) => !open && setDeleting(null)}>
        <DialogContent className="max-w-sm">
          <DialogHeader>
            <DialogTitle>{t("deleteVehicleTitle")}</DialogTitle>
            <DialogDescription>{t("deleteBody")}</DialogDescription>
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
