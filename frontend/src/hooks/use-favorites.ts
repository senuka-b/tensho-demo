"use client";

import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api } from "@/lib/api";
import { useSession } from "./use-session";

const IDS_KEY = ["favorite-ids"];

export function useFavoriteIds() {
  const { data: user } = useSession();
  return useQuery({
    queryKey: IDS_KEY,
    queryFn: () => api<number[]>("/api/v1/favorites/ids"),
    enabled: !!user,
    staleTime: 30_000,
  });
}

export function useToggleFavorite() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ id, saved }: { id: number; saved: boolean }) =>
      api<void>(`/api/v1/favorites/${id}`, { method: saved ? "DELETE" : "PUT" }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: IDS_KEY });
      queryClient.invalidateQueries({ queryKey: ["favorites"] });
    },
  });
}
