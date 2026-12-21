import { FormEvent, useEffect, useState } from 'react';
import { api } from '../api';
import { Aviso, CabecalhoPaciente, useAcao, useDados } from '../componentes/comum';
import type { ResumoAtendimento, Risco } from '../tipos';
import { ha, RISCOS } from '../util';

export default function Triagem() {
  const fila = useDados<ResumoAtendimento[]>('/api/atendimentos?status=TRIAGEM', []);
  const [selId, setSelId] = useState<number | null>(null);
  const atual = fila.dados.find((r) => r.atendimento.id === selId) ?? fila.dados[0];
  const [risco, setRisco] = useState<Risco>('AMARELO');
  const [f, setF] = useState({ pressao: '', glicemia: '', temperatura: '', queixa: '', alergias: '', doencasCronicas: '', cirurgias: '', controlados: '' });
  const { erro, ocupado, rodar } = useAcao();

  useEffect(() => {
    if (!atual) return;
    const p = atual.paciente;
    setF({ pressao: '', glicemia: '', temperatura: '', queixa: '', alergias: p.alergias ?? '', doencasCronicas: p.doencasCronicas ?? '', cirurgias: p.cirurgias ?? '', controlados: p.controlados ?? '' });
    setRisco('AMARELO');
  }, [atual?.atendimento.id]); // eslint-disable-line react-hooks/exhaustive-deps

  async function salvar(e: FormEvent) {
    e.preventDefault();
    if (!atual) return;
    const r = await rodar(() => api(`/api/atendimentos/${atual.atendimento.id}/triagem`, { body: { ...f, risco } }));
    if (r) {
      setSelId(null);
      fila.recarregar();
    }
  }

  const muda = (k: keyof typeof f) => (e: React.ChangeEvent<HTMLInputElement>) => setF({ ...f, [k]: e.target.value });
  const rk = RISCOS.find((r) => r.k === risco)!;

  return (
    <div className="grade grade-lado">
      <section className="card">
        <h2>Fila ({fila.dados.length})</h2>
        {fila.dados.length === 0 && <p className="suave">Ninguém esperando triagem.</p>}
        <div className="lista">
          {fila.dados.map((r) => (
            <div className="item" key={r.atendimento.id}>
              <div><strong>{r.paciente.nome}</strong><div className="suave">há {ha(r.atendimento.chegada)}</div></div>
              <button className={`btn btn-pequeno ${r === atual ? '' : 'btn-borda'}`} onClick={() => setSelId(r.atendimento.id)}>
                {r === atual ? 'Atendendo' : 'Chamar'}
              </button>
            </div>
          ))}
        </div>
      </section>

      {atual && (
        <section className="card">
          <CabecalhoPaciente r={atual} />
          <Aviso tipo="perigo">{erro}</Aviso>
          <form className="formulario" onSubmit={salvar}>
            <div className="campo"><label htmlFor="t-pa">Pressão (mmHg)</label><input id="t-pa" placeholder="12 x 8" value={f.pressao} onChange={muda('pressao')} required /></div>
            <div className="campo"><label htmlFor="t-gl">Glicemia (mg/dL)</label><input id="t-gl" inputMode="numeric" value={f.glicemia} onChange={muda('glicemia')} /></div>
            <div className="campo"><label htmlFor="t-te">Temperatura (°C)</label><input id="t-te" placeholder="36,5" value={f.temperatura} onChange={muda('temperatura')} /></div>
            <div className="campo largo"><label htmlFor="t-qx">O que está sentindo</label><input id="t-qx" value={f.queixa} onChange={muda('queixa')} required /></div>
            <div className="campo"><label htmlFor="t-al">Alergias (separe por vírgula)</label><input id="t-al" value={f.alergias} onChange={muda('alergias')} /></div>
            <div className="campo"><label htmlFor="t-cr">Doenças crônicas</label><input id="t-cr" value={f.doencasCronicas} onChange={muda('doencasCronicas')} /></div>
            <div className="campo"><label htmlFor="t-ci">Já fez cirurgia? Qual e quando</label><input id="t-ci" placeholder="Não" value={f.cirurgias} onChange={muda('cirurgias')} /></div>
            <div className="campo"><label htmlFor="t-co">Toma remédio controlado? Qual</label><input id="t-co" placeholder="Não" value={f.controlados} onChange={muda('controlados')} /></div>
            <fieldset className="largo riscos">
              <legend>Classificação de risco</legend>
              <div className="linha">
                {RISCOS.map((r) => (
                  <button type="button" key={r.k} aria-pressed={risco === r.k} className={risco === r.k ? 'sel' : ''}
                    style={{ background: r.cor, color: r.texto }} onClick={() => setRisco(r.k)}>{r.nome}</button>
                ))}
              </div>
              <div className="suave">{rk.prazo}</div>
            </fieldset>
            <button className="btn largo" disabled={ocupado}>Salvar triagem e mandar para o médico</button>
          </form>
        </section>
      )}
    </div>
  );
}
