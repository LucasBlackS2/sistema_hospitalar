import { FormEvent, useState } from 'react';
import { api } from '../api';
import { Aviso, CabecalhoPaciente, PontoRisco, useAcao, useDados } from '../componentes/comum';
import { DocAtestado } from '../componentes/documentos';
import Prontuario from '../componentes/Prontuario';
import type { Atestado, DetalheAtendimento, EstoqueItem, ResumoAtendimento } from '../tipos';
import { dataHora, ha } from '../util';

interface ItemNovo {
  remedio: string;
  quantidade: string;
  horarios: string;
  dias: number;
  aplicarAgora: boolean;
}

const SINONIMOS: Record<string, string[]> = {
  dipirona: ['dipirona', 'novalgina', 'metamizol'],
  penicilina: ['penicilina', 'amoxicilina', 'ampicilina', 'benzetacil'],
  aas: ['aas', 'acido acetilsalicilico', 'aspirina'],
  sulfa: ['sulfa', 'sulfametoxazol', 'bactrim'],
  ibuprofeno: ['ibuprofeno', 'advil'],
};
const normal = (s: string) => s.normalize('NFD').replace(/\p{M}/gu, '').toLowerCase();
/** Só para avisar na hora. Quem bloqueia de verdade é o servidor. */
function alergiaDe(alergias: string[], remedio: string) {
  const r = normal(remedio);
  return alergias.find((a) => (SINONIMOS[a] ?? [a]).some((w) => r.includes(w)));
}

const EXAMES = ['Hemograma', 'Glicemia de jejum', 'Raio-X de tórax', 'Eletrocardiograma', 'Urina tipo 1'];

export default function Consultorio() {
  const fila = useDados<ResumoAtendimento[]>('/api/atendimentos?status=MEDICO', []);
  const estoque = useDados<EstoqueItem[]>('/api/estoque/itens', []);
  const [selId, setSelId] = useState<number | null>(null);
  const atualId = selId ?? fila.dados[0]?.atendimento.id ?? null;
  const det = useDados<DetalheAtendimento | null>(atualId ? `/api/atendimentos/${atualId}` : null, null);
  const d = det.dados && det.dados.atendimento.id === atualId ? det.dados : null;

  const [evo, setEvo] = useState('');
  const [itens, setItens] = useState<ItemNovo[]>([]);
  const [novo, setNovo] = useState<ItemNovo>({ remedio: '', quantidade: '1 comprimido', horarios: '08:00, 20:00', dias: 7, aplicarAgora: false });
  const [dias, setDias] = useState(1);
  const [cid, setCid] = useState('');
  const [atestado, setAtestado] = useState<Atestado | null>(null);
  const [ok, setOk] = useState('');
  const { erro, ocupado, rodar } = useAcao();

  const conflito = d && novo.remedio ? alergiaDe(d.alergias, novo.remedio) : undefined;

  function trocar(id: number) {
    setSelId(id);
    setItens([]);
    setEvo('');
    setOk('');
  }

  function depois(msg: string) {
    setOk(msg);
    det.recarregar();
  }

  async function anotar(e: FormEvent) {
    e.preventDefault();
    if (!d || !evo.trim()) return;
    if (await rodar(() => api(`/api/atendimentos/${d.atendimento.id}/evolucoes`, { body: { texto: evo } }))) {
      setEvo('');
      depois('Anotação salva e assinada.');
    }
  }

  function adicionar(e: FormEvent) {
    e.preventDefault();
    if (!novo.remedio.trim() || conflito) return;
    setItens([...itens, novo]);
    setNovo({ ...novo, remedio: '' });
  }

  async function assinarReceita() {
    if (!d) return;
    if (await rodar(() => api(`/api/atendimentos/${d.atendimento.id}/receita`, { body: { itens } }))) {
      setItens([]);
      setSelId(null);
      fila.recarregar();
      setOk('Receita assinada e enviada para a farmácia.');
    }
  }

  async function pedirExame(nome: string) {
    if (!d) return;
    if (await rodar(() => api(`/api/atendimentos/${d.atendimento.id}/exames`, { body: { nome } }))) depois(`${nome} pedido.`);
  }

  async function emitirAtestado(e: FormEvent) {
    e.preventDefault();
    if (!d) return;
    const x = await rodar(() => api<Atestado>(`/api/atendimentos/${d.atendimento.id}/atestados`, { body: { dias, cid } }));
    if (x) {
      setCid('');
      setAtestado(x);
      det.recarregar();
    }
  }

  async function segundaVia(_atendimentoId: number, atestadoId: number) {
    const x = await rodar(() => api<Atestado>(`/api/atendimentos/atestados/${atestadoId}/segunda-via`, { method: 'POST' }));
    if (x) setAtestado(x);
  }

  async function encerrar(acao: 'internar' | 'alta') {
    if (!d) return;
    if (await rodar(() => api(`/api/atendimentos/${d.atendimento.id}/${acao}`, { method: 'POST' }))) {
      setSelId(null);
      fila.recarregar();
      setOk(acao === 'internar' ? 'Paciente internado. Veja na tela de Internação.' : 'Alta registrada.');
    }
  }

  return (
    <div className="pilha">
      <div className="grade grade-lado">
        <section className="card">
          <h2>Fila por cor de risco ({fila.dados.length})</h2>
          {fila.dados.length === 0 && <p className="suave">Ninguém na fila.</p>}
          <div className="lista">
            {fila.dados.map((r) => (
              <div className="item" key={r.atendimento.id}>
                <div className="linha"><PontoRisco k={r.atendimento.risco} /><div><strong>{r.paciente.nome}</strong><div className="suave">{r.atendimento.queixa} · há {ha(r.atendimento.chegada)}</div></div></div>
                <button className={`btn btn-pequeno ${r.atendimento.id === atualId ? '' : 'btn-borda'}`} onClick={() => trocar(r.atendimento.id)}>
                  {r.atendimento.id === atualId ? 'Atendendo' : 'Chamar'}
                </button>
              </div>
            ))}
          </div>
          <Aviso tipo="ok">{ok}</Aviso>
        </section>

        {d && (
          <section className="card">
            <CabecalhoPaciente r={d} />
            <div className="suave">Triagem: PA {d.atendimento.pressao} · Glicemia {d.atendimento.glicemia} · Temp. {d.atendimento.temperatura} °C · {d.atendimento.queixa}</div>
            <Aviso tipo="perigo">{erro}</Aviso>

            <form className="pilha" onSubmit={anotar}>
              <div className="campo"><label htmlFor="evo">Anotação da consulta (assinada com seu nome e registro)</label><textarea id="evo" value={evo} onChange={(e) => setEvo(e.target.value)} /></div>
              <button className="btn btn-borda" disabled={ocupado || !evo.trim()}>Salvar anotação</button>
            </form>

            <h3>Receita</h3>
            <form className="formulario" onSubmit={adicionar}>
              <div className="campo largo">
                <label htmlFor="r-med">Remédio</label>
                <input id="r-med" list="remedios" value={novo.remedio} onChange={(e) => setNovo({ ...novo, remedio: e.target.value })} className={conflito ? 'erro' : ''} />
                <datalist id="remedios">{estoque.dados.map((i) => <option key={i.id} value={i.nome} />)}</datalist>
              </div>
              <div className="campo"><label htmlFor="r-qtd">Quantidade</label><input id="r-qtd" value={novo.quantidade} onChange={(e) => setNovo({ ...novo, quantidade: e.target.value })} /></div>
              <div className="campo"><label htmlFor="r-tipo">Onde toma</label>
                <select id="r-tipo" value={novo.aplicarAgora ? 'aplicar' : 'casa'} onChange={(e) => setNovo({ ...novo, aplicarAgora: e.target.value === 'aplicar' })}>
                  <option value="casa">Em casa</option><option value="aplicar">Aplicar agora no hospital</option>
                </select></div>
              {!novo.aplicarAgora && <>
                <div className="campo"><label htmlFor="r-hor">Horários</label><input id="r-hor" value={novo.horarios} onChange={(e) => setNovo({ ...novo, horarios: e.target.value })} /></div>
                <div className="campo"><label htmlFor="r-dias">Dias</label><input id="r-dias" type="number" min={1} value={novo.dias} onChange={(e) => setNovo({ ...novo, dias: Number(e.target.value) })} /></div>
              </>}
              {conflito && <div className="largo"><Aviso tipo="perigo">Paciente alérgico a {conflito}. Este remédio não entra na receita. Troque o remédio.</Aviso></div>}
              <button className="btn largo" disabled={!!conflito || !novo.remedio.trim()}>Adicionar à receita</button>
            </form>
            {itens.length > 0 && (
              <>
                <div className="lista">
                  {itens.map((i, n) => (
                    <div className="item" key={n}>
                      <div><strong>{i.remedio}</strong> · {i.quantidade} · {i.aplicarAgora ? 'aplicar agora' : `${i.horarios} · ${i.dias} dias`}</div>
                      <button className="btn btn-borda btn-pequeno" onClick={() => setItens(itens.filter((_, k) => k !== n))}>Tirar</button>
                    </div>
                  ))}
                </div>
                <button className="btn btn-ok" onClick={assinarReceita} disabled={ocupado}>Assinar receita e mandar para a farmácia</button>
              </>
            )}

            <h3>Exames</h3>
            <div className="linha">{EXAMES.map((x) => <button key={x} className="btn btn-borda btn-pequeno" onClick={() => pedirExame(x)}>Pedir {x}</button>)}</div>

            <h3>Atestado</h3>
            <form className="formulario" onSubmit={emitirAtestado}>
              <div className="campo"><label htmlFor="a-dias">Dias de afastamento</label><input id="a-dias" type="number" min={1} max={60} value={dias} onChange={(e) => setDias(Number(e.target.value))} /></div>
              <div className="campo"><label htmlFor="a-cid">CID (opcional, com autorização do paciente)</label><input id="a-cid" value={cid} onChange={(e) => setCid(e.target.value)} /></div>
              <div className="largo"><span className="trava">Entrada {dataHora(d.atendimento.chegada)} · a emissão é gravada pelo sistema na hora · ninguém altera</span></div>
              <button className="btn btn-borda largo" disabled={ocupado}>Emitir atestado</button>
            </form>

            <div className="linha">
              <button className="btn btn-borda" onClick={() => encerrar('internar')}>Internar</button>
              <button className="btn btn-borda" onClick={() => encerrar('alta')}>Dar alta sem receita</button>
            </div>
          </section>
        )}
      </div>
      {d && <Prontuario key={d.atendimento.id + '-' + (det.dados?.atestados.length ?? 0)} pacienteId={d.paciente.id} onSegundaVia={segundaVia} />}
      {atestado && d && <DocAtestado paciente={d.paciente} x={atestado} onFechar={() => setAtestado(null)} />}
    </div>
  );
}
