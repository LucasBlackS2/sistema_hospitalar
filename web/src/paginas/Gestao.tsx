import { useDados } from '../componentes/comum';
import type { EstoqueItem } from '../tipos';
import { RISCOS } from '../util';

interface Painel {
  atendimentosHoje: number;
  noHospital: number;
  esperaMediaMinutos: number;
  leitosOcupados: number;
  leitosTotal: number;
  porRisco: Record<string, number>;
  estoqueFaltando: EstoqueItem[];
}

export default function Gestao() {
  const { dados: p } = useDados<Painel | null>('/api/gestao/painel', null);
  if (!p) return <p className="suave">Carregando…</p>;
  const maior = Math.max(1, ...Object.values(p.porRisco));
  return (
    <div className="pilha">
      <div className="grade grade-numeros">
        <div className="card"><div className="suave">Atendimentos hoje</div><div className="numero">{p.atendimentosHoje}</div></div>
        <div className="card"><div className="suave">No hospital agora</div><div className="numero">{p.noHospital}</div></div>
        <div className="card"><div className="suave">Espera média até a triagem</div><div className="numero">{p.esperaMediaMinutos} min</div></div>
        <div className="card"><div className="suave">Leitos ocupados</div><div className="numero">{p.leitosOcupados}/{p.leitosTotal}</div></div>
      </div>
      <div className="grade">
        <section className="card">
          <h2>Pacientes por cor de risco</h2>
          {RISCOS.map((r) => (
            <div key={r.k}>
              <div className="linha entre"><span>{r.nome}</span><strong>{p.porRisco[r.k] ?? 0}</strong></div>
              <div className="barra"><i style={{ width: `${((p.porRisco[r.k] ?? 0) / maior) * 100}%`, background: r.cor }} /></div>
            </div>
          ))}
        </section>
        <section className="card">
          <h2>Faltando no estoque</h2>
          {p.estoqueFaltando.length === 0 ? <p className="suave">Nada abaixo do mínimo.</p> : (
            <div className="lista">{p.estoqueFaltando.map((i) => <div className="item" key={i.id}><div><strong>{i.nome}</strong><div className="suave">{i.quantidade} de mínimo {i.minimo}</div></div></div>)}</div>
          )}
        </section>
      </div>
    </div>
  );
}
