/**
 * Низкоуровневая обёртка над fetch.
 * Базовый URL берётся из VITE_API_BASE_URL (по умолчанию «/api», что в
 * разработке уходит через Vite-прокси на http://localhost:8080).
 */

export class ApiError extends Error {
  readonly status: number;
  readonly body: unknown;

  constructor(status: number, body: unknown, message: string, options?: ErrorOptions) {
    super(message, options);
    this.name = 'ApiError';
    this.status = status;
    this.body = body;
  }
}

const BASE = (import.meta.env.VITE_API_BASE_URL ?? '/api').replace(/\/+$/, '');

function resolveUrl(path: string): string {
  if (/^https?:\/\//i.test(path)) return path;
  const normalized = path.startsWith('/') ? path : `/${path}`;
  return `${BASE}${normalized}`;
}

type RequestBody = unknown;

interface RequestInitExt {
  method?: string;
  body?: RequestBody;
  headers?: Record<string, string>;
  [key: string]: unknown;
}

/**
 * Выполняет запрос и возвращает тело, разобранное как JSON.
 * - 204 No Content -> undefined.
 * - HTTP-ошибка (не ok) -> выбрасывает ApiError { status, body }.
 * - Ошибка сети -> ApiError со status === 0.
 * Заголовок Content-Type ставится только при наличии тела.
 */
export async function request<T>(
  path: string,
  { method = 'GET', body, headers, ...rest }: RequestInitExt = {}
): Promise<T> {
  const url = resolveUrl(path);
  const headersMap: Record<string, string> = { Accept: 'application/json', ...headers };
  let requestBody: BodyInit | null = null;

  if (body !== undefined && body !== null) {
    requestBody = typeof body === 'string' ? body : JSON.stringify(body);
    headersMap['Content-Type'] = 'application/json';
  }

  let response: Response;
  try {
    response = await fetch(url, {
      ...rest,
      method,
      headers: headersMap as HeadersInit,
      body: requestBody,
    });
  } catch (cause) {
    throw new ApiError(0, undefined, 'Сеть недоступна', { cause });
  }

  if (response.status === 204) {
    return undefined as T;
  }

  const contentType = response.headers.get('content-type') ?? '';
  let parsed: unknown = undefined;
  if (contentType.includes('application/json')) {
    try {
      parsed = await response.json();
    } catch {
      parsed = undefined;
    }
  } else {
    parsed = await response.text();
  }

  if (!response.ok) {
    throw new ApiError(response.status, parsed, `HTTP ${response.status}`);
  }

  return parsed as T;
}

/**
 * Текст ошибки для человека. С ЛР 9 сервер присылает {"error": "…"} —
 * показываем его как есть; иначе — понятная замена по коду.
 */
export function errorText(error: unknown): string {
  if (error instanceof ApiError) {
    const body = error.body as { error?: unknown } | undefined;
    if (body && typeof body.error === 'string') return body.error;
    // 0 — нет сети; 502–504 — Vite-прокси не достучался до Spring Boot
    if ([0, 502, 503, 504].includes(error.status) || (error.status === 500 && !body?.error)) return 'Сервер не отвечает. Запустите lab/lr10: mvn spring-boot:run';
    return `Сервер ответил кодом ${error.status}`;
  }
  return error instanceof Error ? error.message : 'Неизвестная ошибка';
}
