import { FormEvent, useState } from 'react';
import { api } from '../api';
import { Aviso, useAcao, useDados } from '../componentes/comum';
import { Pulseira } from '../componentes/documentos';
import type { Atendimento, Paciente, ResumoAtendimento } from '../tipos';
import { dataHora, ha, hora, idade } from '../util';

interface Achado {
  paciente: Paciente;
  ultimoAtendimento: Atendimento | null;
  voltouEmMenosDe3Dias: boolean;
}

const VAZIO = { nome: '', nascimento: '', cpf: '', cartaoSus: '', telefone: '', familiar: '', telefoneFamiliar: '' };

export default function Recepcao() {
  const fila = useDados<ResumoAtendimento[]>('/api/atendimentos?status=TRIAGEM', []);
  const [busca, setBusca] = useState('');
  const [achados, setAchados] = useState<Achado[] | null>(null);
  const [form, setForm] = useState(VAZIO);
  const [pulseira, setPulseira] = useState<ResumoAtendimento | null>(null);
  const { erro, ocupado, rodar } = useAcao();

  async function buscar(e: FormEvent) {
    e.preventDefault();
    const r = await rodar(() => api<Achado[]>(`/api/pacientes?q=${encodeURIComponent(busca)}`));
    if (r) setAchados(r);
  }

  async function abrir(id: number) {
    const r = await rodar(() => api<ResumoAtendimento>(`/api/pacientes/${id}/atendimentos`, { method: 'POST' }));
    if (r) {
      setAchados(null);
      setBusca('');
      fila.recarregar();
      setPulseira(r);
    }
  }

  async function cadastrar(e: FormEvent) {
    e.preventDefault();
    const r = await rodar(() => api<ResumoAtendimento>('/api/pacientes', { body: { ...form, nascimento: form.nascimento || null } }));
    if (r) {
      setForm(VAZIO);
      fila.recarregar();
      setPulseira(r);
    }
  }

  const muda = (k: keyof typeof VAZIO) => (e: React.ChangeEvent<HTMLInputElement>) => setForm({ ...form, [k]: e.target.value });

  return (
    <div className="grade">
      <section className="card">
        <h2>Buscar paciente</h2>
        <p className="suave">Pelo nome, CPF ou cartão do SUS. Quem já veio aparece com o último atendimento.</p>
        <form className="linha" onSubmit={buscar}>
          <div className="campo cresce">
            <label htmlFor="busca">Nome, CPF ou SUS</label>
            <input id="busca" value={busca} onChange={(e) => setBusca(e.target.value)} placeholder="Ex.: Maria" />
          </div>
          <button className="btn" disabled={ocupado}>Buscar</button>
        </form>
        <Aviso tipo="perigo">{erro}</Aviso>
        {achados && (achados.length === 0 ? (
          <p className="suave">Ninguém encontrado. Cadastre ao lado.</p>
        ) : (
          <div className="lista">
            {achados.map((a) => (
              <div className="item" key={a.paciente.id}>
                <div>
                  <strong>{a.paciente.nome}</strong>{a.paciente.nascimento ? ` · ${idade(a.paciente.nascimento)}` : ''}
                  <div className="suave">
                    {a.ultimoAtendimento ? `Último atendimento: ${dataHora(a.ultimoAtendimento.chegada)} (há ${ha(a.ultimoAtendimento.chegada)})` : 'Nunca atendido'}
                  </div>
                  {a.voltouEmMenosDe3Dias && <Aviso tipo="alerta">Voltou em menos de 3 dias</Aviso>}
                </div>
                <button className="btn btn-pequeno" onClick={() => abrir(a.paciente.id)}>Abrir atendimento</button>
              </div>
            ))}
          </div>
        ))}
      </section>

      <section className="card">
        <h2>Novo cadastro</h2>
        <form className="formulario" onSubmit={cadastrar}>
          <div className="campo largo"><label htmlFor="c-nome">Nome completo</label><input id="c-nome" value={form.nome} onChange={muda('nome')} required /></div>
          <div className="campo"><label htmlFor="c-nasc">Nascimento</label><input id="c-nasc" type="date" value={form.nascimento} onChange={muda('nascimento')} /></div>
          <div className="campo"><label htmlFor="c-cpf">CPF</label><input id="c-cpf" inputMode="numeric" value={form.cpf} onChange={muda('cpf')} /></div>
          <div className="campo"><label htmlFor="c-sus">Cartão do SUS ou convênio</label><input id="c-sus" value={form.cartaoSus} onChange={muda('cartaoSus')} /></div>
          <div className="campo"><label htmlFor="c-tel">Telefone</label><input id="c-tel" type="tel" value={form.telefone} onChange={muda('telefone')} /></div>
          <div className="campo"><label htmlFor="c-fam">Familiar e parentesco</label><input id="c-fam" value={form.familiar} onChange={muda('familiar')} /></div>
          <div className="campo"><label htmlFor="c-famtel">Telefone do familiar</label><input id="c-famtel" type="tel" value={form.telefoneFamiliar} onChange={muda('telefoneFamiliar')} /></div>
          <button className="btn largo" disabled={ocupado}>Cadastrar e mandar para a triagem</button>
        </form>
      </section>

      <section className="card">
        <h2>Esperando triagem ({fila.dados.length})</h2>
        {fila.dados.length === 0 ? <p className="suave">Ninguém esperando.</p> : (
          <div className="lista">
            {fila.dados.map((r) => (
              <div className="item" key={r.atendimento.id}>
                <div><strong>{r.paciente.nome}</strong><div className="suave">Chegou {hora(r.atendimento.chegada)} · há {ha(r.atendimento.chegada)}</div></div>
                <button className="btn btn-borda btn-pequeno" onClick={() => setPulseira(r)}>Imprimir pulseira</button>
              </div>
            ))}
          </div>
        )}
      </section>
      {pulseira && <Pulseira r={pulseira} onFechar={() => setPulseira(null)} />}
    </div>
  );
}
