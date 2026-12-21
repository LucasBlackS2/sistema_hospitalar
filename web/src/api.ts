/** Chamadas à API do Spring Boot. O token de login fica no navegador. */
const BASE = import.meta.env.VITE_API_URL ?? '';

export function getToken() {
  try {
    return localStorage.getItem('token');
  } catch {
    return null;
  }
}

export function setToken(t: string | null) {
  try {
    if (t) localStorage.setItem('token', t);
    else localStorage.removeItem('token');
  } catch {
    /* sem armazenamento: fica só nesta aba */
  }
}

export async function api<T = unknown>(url: string, opcoes: { method?: string; body?: unknown } = {}): Promise<T> {
  const headers: Record<string, string> = {};
  const token = getToken();
  if (token) headers.Authorization = `Bearer ${token}`;
  if (opcoes.body !== undefined) headers['Content-Type'] = 'application/json';
  const res = await fetch(BASE + url, {
    method: opcoes.method ?? (opcoes.body !== undefined ? 'POST' : 'GET'),
    headers,
    body: opcoes.body !== undefined ? JSON.stringify(opcoes.body) : undefined,
  });
  if (res.status === 401 && !url.startsWith('/api/auth')) {
    setToken(null);
    window.location.href = '/';
    throw new Error('Sessão encerrada. Entre de novo.');
  }
  const texto = await res.text();
  const dados = texto ? JSON.parse(texto) : null;
  if (!res.ok) throw new Error(dados?.mensagem ?? 'Algo deu errado. Tente de novo.');
  return dados as T;
}
