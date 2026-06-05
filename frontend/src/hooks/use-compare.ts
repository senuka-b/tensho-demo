"use client";

import { useCallback, useSyncExternalStore } from "react";

const STORAGE_KEY = "compare-ids";
const MAX = 4;
const EVENT = "compare-changed";
const EMPTY: number[] = [];

let cache: { raw: string | null; ids: number[] } = { raw: null, ids: EMPTY };

function parse(raw: string | null): number[] {
  try {
    const parsed = raw ? (JSON.parse(raw) as unknown) : [];
    return Array.isArray(parsed) ? parsed.filter((id) => typeof id === "number") : [];
  } catch {
    return [];
  }
}

function getSnapshot(): number[] {
  const raw = localStorage.getItem(STORAGE_KEY);
  if (raw !== cache.raw) {
    cache = { raw, ids: parse(raw) };
  }
  return cache.ids;
}

function subscribe(callback: () => void): () => void {
  window.addEventListener(EVENT, callback);
  window.addEventListener("storage", callback);
  return () => {
    window.removeEventListener(EVENT, callback);
    window.removeEventListener("storage", callback);
  };
}

function write(ids: number[]) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(ids));
  window.dispatchEvent(new Event(EVENT));
}

/**
 * Comparison selection, persisted in localStorage and synced across all
 * components (and tabs). `ready` is false during SSR/hydration — render a
 * neutral state until it flips to avoid hydration mismatches.
 */
export function useCompare() {
  const ids = useSyncExternalStore(subscribe, getSnapshot, () => EMPTY);
  const ready = useSyncExternalStore(
    subscribe,
    () => true,
    () => false,
  );

  const toggle = useCallback((id: number): "added" | "removed" | "full" => {
    const current = getSnapshot();
    if (current.includes(id)) {
      write(current.filter((candidate) => candidate !== id));
      return "removed";
    }
    if (current.length >= MAX) {
      return "full";
    }
    write([...current, id]);
    return "added";
  }, []);

  const remove = useCallback((id: number) => {
    write(getSnapshot().filter((candidate) => candidate !== id));
  }, []);

  const clear = useCallback(() => write([]), []);

  return { ids, ready, toggle, remove, clear };
}
