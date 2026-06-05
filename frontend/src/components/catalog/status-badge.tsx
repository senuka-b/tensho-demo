import { Badge } from "@/components/ui/badge";
import type { VehicleStatus } from "@/lib/types";
import { cn } from "@/lib/utils";

const STYLES: Record<VehicleStatus, string> = {
  AVAILABLE: "bg-emerald-100 text-emerald-800 dark:bg-emerald-950 dark:text-emerald-300",
  RESERVED: "bg-amber-100 text-amber-800 dark:bg-amber-950 dark:text-amber-300",
  SOLD: "bg-zinc-200 text-zinc-600 dark:bg-zinc-800 dark:text-zinc-400",
};

export function StatusBadge({
  status,
  children,
}: {
  status: VehicleStatus;
  children: React.ReactNode;
}) {
  return (
    <Badge variant="secondary" className={cn("border-transparent", STYLES[status])}>
      {children}
    </Badge>
  );
}
