import type { Atestado, DetalheAtendimento, ItemReceita, Paciente, ResumoAtendimento } from '../tipos';
import { data, dataHora, idade } from '../util';
import { Documento } from './comum';

/** Código de barras simples desenhado a partir do texto. */
function Barras({ texto }: { texto: string }) {
  const barras: { x: number; w: number }[] = [];
  let x = 0;
  for (const ch of texto) {
    const c = ch.charCodeAt(0);
    for (let i = 0; i < 4; i++) {
      const w = 1 + ((c >> i) & 1) * 2;
      barras.push({ x, w });
      x += w + 2;
    }
  }
  return (
    <svg width={x} height={40} role="img" aria-label={`Código de barras ${texto}`}>
      {barras.map((b, i) => <rect key={i} x={b.x} y={0} width={b.w} height={40} fill="#111" />)}
    </svg>
  );
}

export function Pulseira({ r, onFechar }: { r: ResumoAtendimento; onFechar: () => void }) {
  const p = r.paciente;
  return (
    <Documento titulo="Pulseira de identificação" onFechar={onFechar}>
      <div className="pulseira">
        <div>
          <strong style={{ fontSize: 18 }}>{p.nome}</strong>
          <div>Nasc. {data(p.nascimento ? p.nascimento + 'T12:00' : null)} · Atendimento {r.atendimento.id}</div>
          {r.alergias.length > 0 && <div className="perigo-texto">ALÉRGICO: {r.alergias.join(', ').toUpperCase()}</div>}
        </div>
        <Barras texto={`A${r.atendimento.id}P${p.id}`} />
      </div>
    </Documento>
  );
}

export function Receita({ paciente, alergias, itens, onFechar }: { paciente: Paciente; alergias: string[]; itens: ItemReceita[]; onFechar: () => void }) {
  const casa = itens.filter((i) => !i.aplicarAgora);
  return (
    <Documento titulo="Receita" onFechar={onFechar}>
      <p><strong>Paciente:</strong> {paciente.nome}{paciente.nascimento ? ` · ${idade(paciente.nascimento)}` : ''}</p>
      {alergias.length > 0 && <p className="perigo-texto">Alergias: {alergias.join(', ')}</p>}
      <table>
        <thead><tr><th>Remédio</th><th>Quanto</th><th>Horários</th><th>Dias</th></tr></thead>
        <tbody>
          {casa.map((i) => (
            <tr key={i.id}><td>{i.remedio}</td><td>{i.quantidade}</td><td>{i.horarios}</td><td>{i.dias}</td></tr>
          ))}
        </tbody>
      </table>
      <p className="assinatura">{casa[0]?.assinatura} · {dataHora(casa[0]?.em)}</p>
    </Documento>
  );
}

export function DocAtestado({ paciente, x, onFechar }: { paciente: Paciente; x: Atestado; onFechar: () => void }) {
  const fim = new Date(new Date(x.emitidoEm).getTime() + (x.dias - 1) * 86400000).toISOString();
  return (
    <Documento titulo="Atestado médico" onFechar={onFechar}>
      <p className="texto-doc">
        Atesto, para os devidos fins, que <strong>{paciente.nome}</strong> deu entrada neste hospital em{' '}
        <strong>{dataHora(x.entradaEm)}</strong> e foi atendido(a) em <strong>{dataHora(x.emitidoEm)}</strong>, devendo
        ficar afastado(a) de suas atividades por <strong>{x.dias} dia(s)</strong>, de {data(x.emitidoEm)} a {data(fim)}
        {x.cid ? `, CID ${x.cid}` : ''}.
      </p>
      <p><span className="trava">Entrada {dataHora(x.entradaEm)} · Emissão {dataHora(x.emitidoEm)} · datas gravadas pelo sistema</span></p>
      {x.vias > 1 && <p className="pequeno">{x.vias}ª via · a data é sempre a da emissão original.</p>}
      <p className="assinatura">{x.assinatura}</p>
      <p className="pequeno">Código de verificação: <strong>{x.codigo}</strong>. Qualquer empresa confere em /conferir.</p>
    </Documento>
  );
}

export function ResumoAlta({ d, onFechar }: { d: DetalheAtendimento & { dosesAplicadas?: number }; onFechar: () => void }) {
  return (
    <Documento titulo="Resumo de alta" onFechar={onFechar}>
      <p><strong>{d.paciente.nome}</strong> · entrada {dataHora(d.atendimento.chegada)} · saída {dataHora(d.atendimento.saida)}</p>
      <h3>Evolução</h3>
      {d.evolucoes.map((e) => <p key={e.id}>{e.texto}<br /><small>{e.assinatura} · {dataHora(e.em)}</small></p>)}
      <h3>Exames</h3>
      {d.exames.length ? d.exames.map((x) => <p key={x.id}>{x.nome}: {x.resultado ?? 'sem resultado'}</p>) : <p>Nenhum.</p>}
      {d.dosesAplicadas !== undefined && <p>{d.dosesAplicadas} doses aplicadas e checadas pela enfermagem.</p>}
    </Documento>
  );
}
