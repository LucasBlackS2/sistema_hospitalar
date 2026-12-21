import type { DetalheAtendimento, Paciente } from '../tipos';
import { dataHora, risco } from '../util';
import { useDados } from './comum';

interface Dados {
  paciente: Paciente;
  alergias: string[];
  atendimentos: DetalheAtendimento[];
}

/** Histórico inteiro do paciente, com quem fez cada coisa. Qualquer médico vê. */
export default function Prontuario({ pacienteId, onSegundaVia }: { pacienteId: number; onSegundaVia?: (atendimentoId: number, atestadoId: number) => void }) {
  const { dados } = useDados<Dados | null>(`/api/pacientes/${pacienteId}/prontuario`, null);
  if (!dados) return null;
  const p = dados.paciente;
  return (
    <section className="card">
      <h3>Prontuário de {p.nome}</h3>
      <div className="suave">Doenças: {p.doencasCronicas || 'nenhuma'} · Cirurgias: {p.cirurgias || 'nenhuma'} · Controlados: {p.controlados || 'nenhum'}</div>
      {dados.atendimentos.map((d) => (
        <details key={d.atendimento.id} open={d.atendimento.status !== 'ALTA'}>
          <summary><strong>{dataHora(d.atendimento.chegada)}</strong> · {d.atendimento.queixa ?? 'sem triagem'} · {d.atendimento.status === 'ALTA' ? 'alta' : d.atendimento.status.toLowerCase()}</summary>
          <div className="lista">
            {d.atendimento.triagemEm && (
              <div className="item"><div>Triagem: PA {d.atendimento.pressao} · Glicemia {d.atendimento.glicemia} · Temp. {d.atendimento.temperatura} °C · {risco(d.atendimento.risco)?.nome}
                <div className="assin">{d.atendimento.triagemPor} · {dataHora(d.atendimento.triagemEm)}</div></div></div>
            )}
            {d.evolucoes.map((e) => <div className="item" key={'e' + e.id}><div>{e.texto}<div className="assin">{e.assinatura} · {dataHora(e.em)}</div></div></div>)}
            {d.receita.length > 0 && (
              <div className="item"><div>Receita: {d.receita.map((i) => i.remedio + (i.aplicarAgora ? ' (aplicar)' : '')).join(', ')}
                <div className="assin">{d.receita[0].assinatura} · {dataHora(d.receita[0].em)}</div></div></div>
            )}
            {d.exames.map((x) => <div className="item" key={'x' + x.id}><div>Exame: {x.nome} · {x.resultado ?? 'aguardando resultado'}<div className="assin">Pedido por {x.pedidoPor} · {dataHora(x.pedidoEm)}</div></div></div>)}
            {d.atestados.map((x) => (
              <div className="item" key={'a' + x.id}>
                <div>Atestado de {x.dias} dia(s) · código {x.codigo}<div className="assin">{x.assinatura} · emitido {dataHora(x.emitidoEm)}</div></div>
                {onSegundaVia && <button className="btn btn-borda btn-pequeno" onClick={() => onSegundaVia(d.atendimento.id, x.id)}>2ª via</button>}
              </div>
            ))}
          </div>
        </details>
      ))}
    </section>
  );
}
