import AsyncStorage from '@react-native-async-storage/async-storage';

/** Endereço do servidor Spring Boot. No celular, use o IP do computador (ex.: http://192.168.0.10:8080). */
let base = process.env.EXPO_PUBLIC_API_URL ?? 'http://localhost:8080';
let token: string | null = null;

export async function carregarSessao() {
  base = (await AsyncStorage.getItem('servidor')) ?? base;
  token = await AsyncStorage.getItem('token');
  return { servidor: base, logado: token !== null };
}

export async function definirServidor(url: string) {
  base = url.trim().replace(/\/+$/, '');
  await AsyncStorage.setItem('servidor', base);
}

export async function definirToken(t: string | null) {
  token = t;
  if (t) await AsyncStorage.setItem('token', t);
  else await AsyncStorage.removeItem('token');
}

export class SessaoEncerrada extends Error {}

export async function api<T>(url: string, body?: unknown): Promise<T> {
  const headers: Record<string, string> = {};
  if (token) headers.Authorization = `Bearer ${token}`;
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  let res: Response;
  try {
    res = await fetch(base + url, {
      method: body !== undefined ? 'POST' : 'GET',
      headers,
      body: body !== undefined ? JSON.stringify(body) : undefined,
    });
  } catch {
    throw new Error('Sem conexão com o servidor. Confira o endereço e a internet.');
  }
  if (res.status === 401 && !url.startsWith('/api/auth')) {
    await definirToken(null);
    throw new SessaoEncerrada('Sessão encerrada. Entre de novo.');
  }
  const texto = await res.text();
  const dados = texto ? JSON.parse(texto) : null;
  if (!res.ok) throw new Error(dados?.mensagem ?? 'Algo deu errado. Tente de novo.');
  return dados as T;
}
