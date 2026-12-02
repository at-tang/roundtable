export type HttpMethod = "GET" | "POST" | "PUT" | "PATCH" | "DELETE";

export interface ApiRequestOptions<TBody = unknown> {
  method?: HttpMethod;
  body?: TBody;
  token?: string | null;
  headers?: HeadersInit;
  signal?: AbortSignal;
}

export async function apiRequest<TResponse = unknown, TBody = unknown>(
  url: string,
  options: ApiRequestOptions<TBody> = {}
): Promise<TResponse | undefined> {
  const { method = "GET", body, token, headers: customHeaders, signal } = options;

  const headers = new Headers(customHeaders);

  if (!headers.has("Accept")) {
    headers.set("Accept", "application/json, text/plain;q=0.9, */*;q=0.8");
  }

  if (token) {
    headers.set("Authorization", `Bearer ${token}`);
  }

  let serializedBody: BodyInit | undefined;
  if (body !== undefined && body !== null) {
    if (body instanceof FormData) {
      serializedBody = body;
    } else {
      if (!headers.has("Content-Type")) {
        headers.set("Content-Type", "application/json");
      }
      serializedBody = JSON.stringify(body);
    }
  }

  try {
    const response = await fetch(url, {
      method: method,
      headers: headers,
      body: serializedBody,
      signal: signal,
    });

    const text = await response.text();
    let parsed: unknown = undefined;

    if (text) {
      try {
        parsed = JSON.parse(text);
      } catch {
        parsed = text;
      }
    }

    if (!response.ok) {
      console.error(`API error [${method} ${url}] (${response.status}):`, parsed ?? response.statusText);
      return undefined;
    }

    return parsed as TResponse;
  } catch (err) {
    console.error(`Network error [${method} ${url}]:`, err);
    return undefined;
  }
}