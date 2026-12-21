import { useCallback, useEffect, useState } from 'react';
import { api, SessaoEncerrada } from './api';
import type { Doses } from './tipos';

export function usarDoses(aoSair: () => void) {
  const [dados, setDados] = useState<Doses | null>(null);
  const [erro, setErro] = useState('');
  const [atualizando, setAtualizando] = useState(false);

  const carregar = useCallback(async () => {
    setAtualizando(true);
    try {
      setDados(await api<Doses>('/api/app/doses'));
      setErro('');
    } catch (x) {
      if (x instanceof SessaoEncerrada) aoSair();
      else setErro((x as Error).message);
    } finally {
      setAtualizando(false);
    }
  }, [aoSair]);

  useEffect(() => {
    carregar();
    const t = setInterval(carregar, 60_000);
    return () => clearInterval(t);
  }, [carregar]);

  return { dados, erro, setErro, atualizando, carregar };
}
