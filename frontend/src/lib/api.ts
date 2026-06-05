import type { ProblemDetail } from "./types";

/**
 * API access. On the browser everything goes through the Next.js rewrite
 * proxy (/api/*) so the httpOnly accessToken cookie is first-party; on the
 * server we call the backend directly.
 */
const SERVER_BASE = process.env.BACKEND_URL ?? "http://localhost:8080";

export class ApiError extends Error {
  readonly status: number;
  readonly problem: ProblemDetail;

  constructor(status: number, problem: ProblemDetail) {
    super(problem.detail ?? problem.title ?? `Request failed (${status})`);
    this.status = status;
    this.problem = problem;
  }
}

function baseUrl(): string {
  return typeof window === "undefined" ? SERVER_BASE : "";
}

export async function api<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`${baseUrl()}${path}`, {
    ...init,
    headers: {
      "Content-Type": "application/json",
      ...init?.headers,
    },
  });

  if (!response.ok) {
    let problem: ProblemDetail = {};
    try {
      problem = await response.json();
    } catch {
      // non-JSON error body
    }
    throw new ApiError(response.status, problem);
  }

  if (response.status === 204) {
    return undefined as T;
  }
  return response.json();
}
