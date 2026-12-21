import { FormEvent, useState } from 'react';
import { api } from '../api';
import { useUsuario } from '../App';
import { Aviso, CabecalhoPaciente, PontoRisco, useAcao, useDados } from '../componentes/comum';
import { ResumoAlta } from '../componentes/documentos';
import type { DetalheAtendimento, EstoqueItem, Leito, Prescricao, ResumoAtendimento } from '../tipos';
import { dataHora, ha } from '../util';

interface Mapa {
  leitos: { leito: Leito; ocupante: ResumoAtendimento | null }[];
  aguardando: ResumoAtendimento[];
}

interface DoseHoje {
  prescricao: Prescricao;
  horario: string;
  checagem: { aplicado: boolean; por: string; em: string } | null;
  atrasada: boolean;
}

export default function Internacao() {
  const u = useUsuario();
  const mapa = useDados<Mapa>('/api/internacao/leitos', { leitos: [], aguardando: [] });
  const estoque = useDados<EstoqueItem[]>(u.vendoComo === 'MEDICO' ? '/api/estoque/itens' : null, []);
  const [sel, setSel] = useState<number | null>(null);
  const ocupante = mapa.dados.leitos.find((l) => l.leito.id === sel)?.ocupante ?? null;
  const hoje = useDados<DoseHoje[]>(ocupante ? `/api/internacao/atendimentos/${ocupante.atendimento.id}/hoje` : null, []);
  const [pres, setPres] = useState({ remedio: '', via: 'oral', horarios: '08:00, 20:00' });
  const [alta, setAlta] = useState<DetalheAtendimento | null>(null);
  const { erro, rodar } = useAcao();
  const medico = u.vendoComo === 'MEDICO';
  const enfermagem = u.vendoComo === 'ENFERMAGEM';
  const livres = mapa.dados.leitos.filter((l) => !l.ocupante);

  async function colocar(atendimentoId: number) {
    if (!livres[0]) return;
    if (await rodar(() => api(`/api/internacao/atendimentos/${atendimentoId}/leito/${livres[0].leito.id}`, { method: 'POST' }))) {
      setSel(livres[0].leito.id);
      mapa.recarregar();
    }
  }

  async function checar(d: DoseHoje, aplicado: boolean) {
    if (await rodar(() => api(`/api/internacao/prescricoes/${d.prescricao.id}/checar`, { body: { horario: d.horario, aplicado } }))) hoje.recarregar();
  }

  async function prescrever(e: FormEvent) {
    e.preventDefault();
    if (!ocupante) return;
    if (await rodar(() => api(`/api/internacao/atendimentos/${ocupante.atendimento.id}/prescricoes`, { body: pres }))) {
      setPres({ ...pres, remedio: '' });
      hoje.recarregar();
    }
  }

  async function darAlta() {
    if (!ocupante) return;
    const r = await rodar(() => api<DetalheAtendimento>(`/api/internacao/atendimentos/${ocupante.atendimento.id}/alta`, { method: 'POST' }));
    if (r) {
      setAlta(r);
      setSel(null);
      mapa.recarregar();
    }
  }

  return (
    <div className="pilha">
      <section className="card">
        <div className="linha entre"><h2>Mapa de leitos</h2><span className="suave">{mapa.dados.leitos.length - livres.length} de {mapa.dados.leitos.length} ocupados</span></div>
        {mapa.dados.aguardando.map((r) => (
          <Aviso key={r.atendimento.id} tipo="info">
            {r.paciente.nome} está esperando leito.{' '}
            {livres.length > 0 && <button className="btn btn-pequeno" onClick={() => colocar(r.atendimento.id)}>Colocar no {livres[0].leito.numero}</button>}
          </Aviso>
        ))}
        <div className="leitos">
          {mapa.dados.leitos.map(({ leito, ocupante: o }) => (
            <button key={leito.id} className={`leito ${o ? 'ocupado' : ''} ${sel === leito.id ? 'sel' : ''}`} aria-pressed={sel === leito.id} onClick={() => setSel(leito.id)}>
              <span className="suave">{leito.setor}</span>
              <strong>{leito.numero}</strong>
              {o ? <><span>{o.paciente.nome}</span><span className="linha"><PontoRisco k={o.atendimento.risco} /><span className="suave">há {ha(o.atendimento.chegada)}</span></span></> : <span className="ok-texto">Livre</span>}
            </button>
          ))}
        </div>
      </section>
      <Aviso tipo="perigo">{erro}</Aviso>
      {ocupante ? (
        <section className="card">
          <CabecalhoPaciente r={ocupante} />
          <h3>Remédios de hoje · checagem da enfermagem</h3>
          {hoje.dados.length === 0 && <p className="suave">Sem prescrição ainda.</p>}
          <div className="lista">
            {hoje.dados.map((d) => (
              <div className="item" key={d.prescricao.id + d.horario}>
                <div>
                  <strong>{d.horario}</strong> · {d.prescricao.remedio} · {d.prescricao.via}
                  {d.checagem ? <div className="assin">{d.checagem.aplicado ? 'Aplicado' : 'Não aplicado'} por {d.checagem.por} · {dataHora(d.checagem.em)}</div>
                    : d.atrasada ? <div className="alerta-texto">Atrasado</div> : null}
                </div>
                {!d.checagem && enfermagem && (
                  <div className="linha">
                    <button className="btn btn-ok btn-pequeno" onClick={() => checar(d, true)}>Aplicado</button>
                    <button className="btn btn-perigo btn-pequeno" onClick={() => checar(d, false)}>Não aplicado</button>
                  </div>
                )}
              </div>
            ))}
          </div>
          {medico && (
            <form className="formulario" onSubmit={prescrever}>
              <div className="campo"><label htmlFor="p-rem">Prescrever</label><input id="p-rem" list="remedios-int" value={pres.remedio} onChange={(e) => setPres({ ...pres, remedio: e.target.value })} required />
                <datalist id="remedios-int">{estoque.dados.map((i) => <option key={i.id} value={i.nome} />)}</datalist></div>
              <div className="campo"><label htmlFor="p-via">Via</label><select id="p-via" value={pres.via} onChange={(e) => setPres({ ...pres, via: e.target.value })}><option>oral</option><option>na veia</option><option>no músculo</option></select></div>
              <div className="campo"><label htmlFor="p-hor">Horários</label><input id="p-hor" value={pres.horarios} onChange={(e) => setPres({ ...pres, horarios: e.target.value })} /></div>
              <button className="btn largo">Adicionar à prescrição</button>
            </form>
          )}
          {medico && <button className="btn btn-borda" onClick={darAlta}>Dar alta e imprimir resumo</button>}
        </section>
      ) : (
        <div className="card"><p className="suave">Toque num leito ocupado para ver os remédios do dia.</p></div>
      )}
      {alta && <ResumoAlta d={alta} onFechar={() => setAlta(null)} />}
    </div>
  );
}
