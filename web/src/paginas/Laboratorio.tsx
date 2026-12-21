import { FormEvent, useState } from 'react';
import { api } from '../api';
import { Aviso, useAcao, useDados } from '../componentes/comum';
import type { Exame } from '../tipos';
import { dataHora } from '../util';

interface ComPaciente {
  exame: Exame;
  paciente: string;
}

export default function Laboratorio() {
  const pend = useDados<ComPaciente[]>('/api/laboratorio/pendentes', []);
  const prontos = useDados<ComPaciente[]>('/api/laboratorio/prontos', []);
  const [resultados, setResultados] = useState<Record<number, string>>({});
  const { erro, rodar } = useAcao();

  async function lancar(e: FormEvent, id: number) {
    e.preventDefault();
    if (await rodar(() => api(`/api/laboratorio/exames/${id}/resultado`, { body: { resultado: resultados[id] ?? '' } }))) {
      pend.recarregar();
      prontos.recarregar();
    }
  }

  return (
    <div className="grade">
      <section className="card">
        <h2>Exames pedidos ({pend.dados.length})</h2>
        <Aviso tipo="perigo">{erro}</Aviso>
        {pend.dados.length === 0 && <p className="suave">Nenhum exame esperando.</p>}
        {pend.dados.map(({ exame, paciente }) => (
          <form key={exame.id} className="item" onSubmit={(e) => lancar(e, exame.id)}>
            <div className="cresce">
              <strong>{exame.nome}</strong> · {paciente}
              <div className="suave">Pedido por {exame.pedidoPor} · {dataHora(exame.pedidoEm)}</div>
              <input aria-label={`Resultado de ${exame.nome}`} placeholder="Resultado" value={resultados[exame.id] ?? ''}
                onChange={(e) => setResultados({ ...resultados, [exame.id]: e.target.value })} required />
            </div>
            <button className="btn btn-pequeno">Lançar</button>
          </form>
        ))}
      </section>
      <section className="card">
        <h2>Prontos</h2>
        <div className="lista">
          {prontos.dados.map(({ exame, paciente }) => (
            <div className="item" key={exame.id}><div><strong>{exame.nome}</strong> · {paciente}<div>{exame.resultado}</div><div className="suave">{dataHora(exame.resultadoEm)}</div></div></div>
          ))}
        </div>
      </section>
    </div>
  );
}
