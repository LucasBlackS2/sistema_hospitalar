import { useState } from 'react';
import { api } from '../api';
import { Aviso, Chips, useAcao, useDados } from '../componentes/comum';
import { Receita } from '../componentes/documentos';
import type { DetalheAtendimento } from '../tipos';
import { dataHora, hora } from '../util';

export default function Farmacia() {
  const fila = useDados<DetalheAtendimento[]>('/api/farmacia/fila', []);
  const [impressa, setImpressa] = useState<DetalheAtendimento | null>(null);
  const [ok, setOk] = useState('');
  const { erro, rodar } = useAcao();

  async function aplicarDose(id: number) {
    if (await rodar(() => api(`/api/farmacia/itens/${id}/aplicar`, { method: 'POST' }))) fila.recarregar();
  }

  async function entregar(d: DetalheAtendimento) {
    const r = await rodar(() => api<DetalheAtendimento>(`/api/farmacia/atendimentos/${d.atendimento.id}/entregar`, { method: 'POST' }));
    if (r) {
      setOk(`Remédios de ${d.paciente.nome} entregues. O estoque baixou e os horários foram para o app.`);
      setImpressa(r);
      fila.recarregar();
    }
  }

  return (
    <div className="pilha">
      <Aviso tipo="perigo">{erro}</Aviso>
      <Aviso tipo="ok">{ok}</Aviso>
      {fila.dados.length === 0 && <div className="card"><h2>Farmácia</h2><p className="suave">Nenhuma receita esperando.</p></div>}
      <div className="grade">
        {fila.dados.map((d) => {
          const aplicar = d.receita.filter((i) => i.aplicarAgora);
          const casa = d.receita.filter((i) => !i.aplicarAgora);
          const falta = aplicar.some((i) => !i.aplicadoEm);
          return (
            <section className="card" key={d.atendimento.id}>
              <div className="linha entre"><h2>{d.paciente.nome}</h2><button className="btn btn-borda btn-pequeno" onClick={() => setImpressa(d)}>Imprimir receita</button></div>
              <Chips alergias={d.alergias} />
              <div className="assin">Receita de {d.receita[0]?.assinatura} · {dataHora(d.receita[0]?.em)}</div>
              {aplicar.length > 0 && <>
                <h3>Aplicar agora</h3>
                {aplicar.map((i) => (
                  <div className="item" key={i.id}>
                    <div><strong>{i.remedio}</strong> · {i.quantidade}</div>
                    {i.aplicadoEm ? <span className="pill pill-ok">Aplicado {hora(i.aplicadoEm)}</span> : <button className="btn btn-ok btn-pequeno" onClick={() => aplicarDose(i.id)}>Marcar aplicado</button>}
                  </div>
                ))}
              </>}
              {casa.length > 0 && <>
                <h3>Para levar para casa</h3>
                {casa.map((i) => <div className="item" key={i.id}><div><strong>{i.remedio}</strong> · {i.quantidade}<div className="suave">{i.horarios} · {i.dias} dias</div></div></div>)}
              </>}
              <button className="btn btn-ok" disabled={falta} onClick={() => entregar(d)}>Entregar, dar baixa no estoque e mandar os horários para o app</button>
              {falta && <div className="suave">Marque as doses aplicadas antes de entregar.</div>}
            </section>
          );
        })}
      </div>
      {impressa && <Receita paciente={impressa.paciente} alergias={impressa.alergias} itens={impressa.receita} onFechar={() => setImpressa(null)} />}
    </div>
  );
}
