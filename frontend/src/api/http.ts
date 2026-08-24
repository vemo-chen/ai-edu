const API_BASE = import.meta.env.VITE_API_BASE_URL ?? "/api";

type ApiBody<T> = {
  success: boolean;
  data: T;
  message: string;
};

export async function apiGet<T>(path: string): Promise<T> {
  const response = await fetch(`${API_BASE}${path}`);
  const body = (await response.json()) as ApiBody<T>;
  if (!body.success) {
    throw new Error(body.message || "请求失败");
  }
  return body.data;
}

export async function apiPost<T>(path: string, data?: unknown): Promise<T> {
  const response = await fetch(`${API_BASE}${path}`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(data ?? {})
  });
  const body = (await response.json()) as ApiBody<T>;
  if (!body.success) {
    throw new Error(body.message || "请求失败");
  }
  return body.data;
}
