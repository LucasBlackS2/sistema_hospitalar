import { ReactNode, useCallback, useEffect, useState } from 'react';
import { api } from '../api';
import type { ResumoAtendimento } from '../tipos';
import { dataHora, ha, idade, risco } from '../util';

/** Busca dados da API e devolve { dados, erro, carregando, recarregar }. */
export function useDados<T>(url: string | null, inicial: T) {
  const [dados, setDados] = useState<T>(inicial);
  const [erro, setErro] = useState('');
  const [carregando, setCarregando] = useState(true);
  const recarregar = useCallback(() => {
    if (!url) return;
    setCarregando(true);
    api<T>(url)
      .then((d) => {
        setDados(d);
        setErro('');
      })
      .catch((e: Error) => setErro(e.message))
      .finally(() => setCarregando(false));
  }, [url]);
  useEffect(recarregar, [recarregar]);
  return { dados, erro, carregando, recarregar };
}

/** Roda uma ação na API e guarda a mensagem de erro, se houver. */
export function useAcao() {
  const [erro, setErro] = useState('');
  const [ocupado, setOcupado] = useState(false);
  async function rodar<T>(fn: () => Promise<T>): Promise<T | undefined> {
    setErro('');
    setOcupado(true);
    try {
      return await fn();
    } catch (e) {
      setErro((e as Error).message);
      return undefined;
    } finally {
      setOcupado(false);
    }
  }
  return { erro, setErro, ocupado, rodar };
}

export function Aviso({ tipo = 'info', children }: { tipo?: 'info' | 'ok' | 'alerta' | 'perigo'; children: ReactNode }) {
  if (!children) return null;
  return (
    <div className={`aviso aviso-${tipo}`} role={tipo === 'perigo' ? 'alert' : 'status'}>
      {children}
    </div>
  );
}

export function PontoRisco({ k }: { k?: string | null }) {
  const r = risco(k as never);
  return <span className="ponto" style={{ background: r?.cor ?? '#9aa3b2' }} aria-hidden="true" />;
}

export function Chips({ alergias }: { alergias: string[] }) {
  return (
    <div className="chips">
      {alergias.length ? (
        alergias.map((a) => (
          <span key={a} className="pill pill-perigo">Alérgico a {a}</span>
        ))
      ) : (
        <span className="pill pill-ok">Sem alergias registradas</span>
      )}
    </div>
  );
}

/** Topo de qualquer tela de atendimento: nome, idade, cor de risco, alergias e alerta de retorno. */
export function CabecalhoPaciente({ r }: { r: ResumoAtendimento }) {
  const rk = risco(r.atendimento.risco);
  return (
    <>
      <div className="linha entre">
        <div>
          <h2>{r.paciente.nome}{r.paciente.nascimento ? `, ${idade(r.paciente.nascimento)}` : ''}</h2>
          <div className="suave">
            Chegou {dataHora(r.atendimento.chegada)} · há {ha(r.atendimento.chegada)}
            {r.paciente.cartaoSus ? ` · SUS ${r.paciente.cartaoSus}` : ''}
          </div>
        </div>
        <div className="linha">
          <PontoRisco k={r.atendimento.risco} />
          <strong>{rk?.nome ?? 'Sem triagem'}</strong>
        </div>
      </div>
      <Chips alergias={r.alergias} />
      {r.retorno && (
        <Aviso tipo="alerta">
          Voltou em menos de 3 dias. Último atendimento: {dataHora(r.retorno.chegada)}
          {r.retorno.queixa ? ` · ${r.retorno.queixa}` : ''}.
        </Aviso>
      )}
    </>
  );
}

/** Janela com um documento para imprimir (receita, atestado, pulseira, resumo de alta). */
export function Documento({ titulo, onFechar, children }: { titulo: string; onFechar: () => void; children: ReactNode }) {
  useEffect(() => {
    const esc = (e: KeyboardEvent) => e.key === 'Escape' && onFechar();
    window.addEventListener('keydown', esc);
    return () => window.removeEventListener('keydown', esc);
  }, [onFechar]);
  return (
    <div className="fundo-modal" role="dialog" aria-modal="true" aria-label={titulo} onClick={onFechar}>
      <div className="folha" onClick={(e) => e.stopPropagation()}>
        <div className="linha entre nao-imprimir">
          <button className="btn" onClick={() => window.print()}>Imprimir</button>
          <button className="btn btn-borda" onClick={onFechar}>Fechar</button>
        </div>
        <div className="documento">
          <div className="doc-topo">
            <div>
              <strong>Hospital Exemplo</strong>
              <div className="pequeno">Rua Exemplo, 100 · Caruaru/PE</div>
            </div>
            <h2>{titulo}</h2>
          </div>
          {children}
        </div>
      </div>
    </div>
  );
}
