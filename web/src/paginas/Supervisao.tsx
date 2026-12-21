import { useState } from 'react';
import { api } from '../api';
import { Aviso, useAcao, useDados } from '../componentes/comum';
import type { Usuario } from '../tipos';
import { dataHora, NOME_PERFIL } from '../util';

interface Registro {
  id: number;
  por: string;
  acao: string;
  em: string;
}

export default function Supervisao() {
  const usuarios = useDados<Usuario[]>('/api/supervisao/usuarios', []);
  const log = useDados<Registro[]>('/api/supervisao/auditoria', []);
  const [ok, setOk] = useState('');
  const { erro, rodar } = useAcao();

  async function zerar(u: Usuario) {
    const r = await rodar(() => api<{ mensagem: string }>(`/api/supervisao/usuarios/${u.id}/zerar-senha`, { method: 'POST' }));
    if (r) {
      setOk(r.mensagem);
      log.recarregar();
    }
  }

  return (
    <div className="grade">
      <section className="card">
        <h2>Acesso master</h2>
        <p className="suave">Este acesso não aparece para ninguém. Use "Ver como" no topo para abrir a tela de qualquer setor e ajudar quem pediu suporte. Cada vez que você faz isso, fica registrado abaixo.</p>
      </section>
      <section className="card">
        <h2>Usuários</h2>
        <Aviso tipo="perigo">{erro}</Aviso>
        <Aviso tipo="ok">{ok}</Aviso>
        <div className="lista">
          {usuarios.dados.map((u) => (
            <div className="item" key={u.id}>
              <div><strong>{u.nome}</strong> · {NOME_PERFIL[u.perfil]}<div className="suave">login {u.login}{u.ultimoAcesso ? ` · último acesso ${dataHora(u.ultimoAcesso)}` : ' · nunca entrou'}</div></div>
              <button className="btn btn-borda btn-pequeno" onClick={() => zerar(u)}>Zerar senha para 1234</button>
            </div>
          ))}
        </div>
      </section>
      <section className="card largo-grade">
        <h2>Tudo o que aconteceu</h2>
        <div className="lista">
          {log.dados.map((l) => <div className="item" key={l.id}><div>{l.acao}<div className="assin">{l.por} · {dataHora(l.em)}</div></div></div>)}
        </div>
      </section>
    </div>
  );
}
