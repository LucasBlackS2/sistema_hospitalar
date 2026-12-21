import { FormEvent, useState } from 'react';
import { api } from '../api';
import { useUsuario } from '../App';
import { Aviso, useAcao, useDados } from '../componentes/comum';
import type { EstoqueItem } from '../tipos';
import { data, dataHora } from '../util';

interface Movimento {
  id: number;
  item: string;
  quantidade: number;
  motivo: string;
  por: string;
  em: string;
}

export default function Estoque() {
  const u = useUsuario();
  const itens = useDados<EstoqueItem[]>('/api/estoque/itens', []);
  const movs = useDados<Movimento[]>('/api/estoque/movimentos', []);
  const [ent, setEnt] = useState({ itemId: '', quantidade: '', lote: '', validade: '' });
  const { erro, rodar } = useAcao();
  const limite = Date.now() + 60 * 86400000;
  const vence = (i: EstoqueItem) => new Date(i.validade + 'T12:00').getTime() < limite;
  const baixo = itens.dados.filter((i) => i.quantidade < i.minimo);
  const vencendo = itens.dados.filter(vence);
  const podeLancar = u.vendoComo === 'FARMACIA';

  async function entrada(e: FormEvent) {
    e.preventDefault();
    const corpo = { itemId: Number(ent.itemId), quantidade: Number(ent.quantidade), lote: ent.lote || null, validade: ent.validade || null };
    if (await rodar(() => api('/api/estoque/entrada', { body: corpo }))) {
      setEnt({ itemId: '', quantidade: '', lote: '', validade: '' });
      itens.recarregar();
      movs.recarregar();
    }
  }

  return (
    <div className="pilha">
      <div className="grade grade-numeros">
        <div className="card"><div className="numero perigo-texto">{baixo.length}</div><div className="suave">abaixo do mínimo</div></div>
        <div className="card"><div className="numero alerta-texto">{vencendo.length}</div><div className="suave">vencem em 60 dias</div></div>
        <div className="card"><div className="numero">{itens.dados.length}</div><div className="suave">itens</div></div>
      </div>
      {podeLancar && (
        <form className="card formulario" onSubmit={entrada}>
          <h2 className="largo">Entrada de estoque</h2>
          <Aviso tipo="perigo">{erro}</Aviso>
          <div className="campo"><label htmlFor="e-item">Remédio</label>
            <select id="e-item" value={ent.itemId} onChange={(e) => setEnt({ ...ent, itemId: e.target.value })} required>
              <option value="">Escolha</option>
              {itens.dados.map((i) => <option key={i.id} value={i.id}>{i.nome}</option>)}
            </select></div>
          <div className="campo"><label htmlFor="e-qtd">Quantidade</label><input id="e-qtd" type="number" min={1} value={ent.quantidade} onChange={(e) => setEnt({ ...ent, quantidade: e.target.value })} required /></div>
          <div className="campo"><label htmlFor="e-lote">Lote</label><input id="e-lote" value={ent.lote} onChange={(e) => setEnt({ ...ent, lote: e.target.value })} /></div>
          <div className="campo"><label htmlFor="e-val">Validade</label><input id="e-val" type="date" value={ent.validade} onChange={(e) => setEnt({ ...ent, validade: e.target.value })} /></div>
          <button className="btn largo">Registrar entrada</button>
        </form>
      )}
      <section className="card">
        <h2>Itens</h2>
        <div className="rolar">
          <table>
            <thead><tr><th>Remédio</th><th>Quantidade</th><th>Mínimo</th><th>Lote</th><th>Validade</th><th>Situação</th></tr></thead>
            <tbody>
              {itens.dados.map((i) => (
                <tr key={i.id}>
                  <td><strong>{i.nome}</strong></td><td>{i.quantidade} {i.unidade}</td><td>{i.minimo}</td><td>{i.lote}</td><td>{data(i.validade + 'T12:00')}</td>
                  <td>
                    {i.quantidade < i.minimo && <span className="pill pill-perigo">Repor</span>}
                    {vence(i) && <span className="pill pill-alerta">Vence logo</span>}
                    {i.quantidade >= i.minimo && !vence(i) && <span className="pill pill-ok">Em dia</span>}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        <h3>Últimas movimentações</h3>
        {movs.dados.length === 0 && <p className="suave">Nenhuma ainda. Cada dose aplicada ou entregue dá baixa aqui.</p>}
        <div className="lista">
          {movs.dados.map((m) => <div className="item" key={m.id}><div>{m.quantidade > 0 ? '+' : ''}{m.quantidade} · {m.item} · {m.motivo}<div className="assin">{m.por} · {dataHora(m.em)}</div></div></div>)}
        </div>
      </section>
    </div>
  );
}
