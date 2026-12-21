import { createContext, useContext, useEffect, useState } from 'react';
import { Navigate, NavLink, Route, Routes, useNavigate } from 'react-router-dom';
import { api, getToken, setToken } from './api';
import TrocarSenha from './componentes/TrocarSenha';
import type { Perfil, Usuario } from './tipos';
import { NOME_PERFIL, TELAS } from './util';
import Login from './paginas/Login';
import Recepcao from './paginas/Recepcao';
import Triagem from './paginas/Triagem';
import Consultorio from './paginas/Consultorio';
import Laboratorio from './paginas/Laboratorio';
import Farmacia from './paginas/Farmacia';
import Estoque from './paginas/Estoque';
import Internacao from './paginas/Internacao';
import Gestao from './paginas/Gestao';
import Supervisao from './paginas/Supervisao';
import ConferirAtestado from './paginas/ConferirAtestado';

const UsuarioCtx = createContext<Usuario | null>(null);
export const useUsuario = () => useContext(UsuarioCtx)!;

const PERFIS_VER_COMO: Perfil[] = ['MASTER', 'RECEPCAO', 'ENFERMAGEM', 'MEDICO', 'FARMACIA', 'GESTAO'];

export default function App() {
  const [usuario, setUsuario] = useState<Usuario | null>(null);
  const [carregando, setCarregando] = useState(!!getToken());
  const [trocandoSenha, setTrocandoSenha] = useState(false);
  const navegar = useNavigate();

  useEffect(() => {
    if (!getToken()) return;
    api<Usuario>('/api/conta/eu')
      .then(setUsuario)
      .catch(() => setToken(null))
      .finally(() => setCarregando(false));
  }, []);

  async function sair() {
    try {
      await api('/api/conta/sair', { method: 'POST' });
    } catch {
      /* já saiu */
    }
    setToken(null);
    setUsuario(null);
    navegar('/');
  }

  async function verComo(perfil: Perfil) {
    const u = await api<Usuario>('/api/conta/ver-como', { body: { perfil } });
    setUsuario(u);
    navegar(TELAS[u.vendoComo]?.[0]?.caminho ?? '/supervisao');
  }

  if (window.location.pathname.startsWith('/conferir')) {
    return (
      <Routes>
        <Route path="/conferir" element={<ConferirAtestado />} />
      </Routes>
    );
  }
  if (carregando) return <p className="centro suave">Carregando…</p>;
  if (!usuario) return <Login aoEntrar={(u) => { setUsuario(u); navegar(TELAS[u.vendoComo]?.[0]?.caminho ?? '/'); }} />;

  const telas = TELAS[usuario.vendoComo] ?? [];
  const inicio = telas[0]?.caminho;

  return (
    <UsuarioCtx.Provider value={usuario}>
      <header className="topo">
        <div className="topo-linha">
          <div>
            <h1>Prontuário Único</h1>
            <div className="sub">Um prontuário que passa por todos os setores</div>
          </div>
          <div className="topo-acoes">
            {usuario.master ? (
              <label className="ver-como">
                Ver como
                <select value={usuario.vendoComo} onChange={(e) => verComo(e.target.value as Perfil)}>
                  {PERFIS_VER_COMO.map((p) => (
                    <option key={p} value={p}>{NOME_PERFIL[p]}</option>
                  ))}
                </select>
              </label>
            ) : (
              <span>{usuario.nome} · {NOME_PERFIL[usuario.perfil]}</span>
            )}
            <button className="btn btn-claro" onClick={() => setTrocandoSenha(true)}>Trocar senha</button>
            <button className="btn btn-claro" onClick={sair}>Sair</button>
          </div>
        </div>
        <nav className="abas">
          {telas.map((t) => (
            <NavLink key={t.caminho} to={t.caminho}>{t.nome}</NavLink>
          ))}
        </nav>
      </header>
      <main className="conteudo">
        {!inicio ? (
          <div className="card">
            <h2>Este acesso é do app do celular</h2>
            <p>Pacientes e familiares usam o app Prontuário Único no celular para acompanhar os remédios.</p>
          </div>
        ) : (
          <Routes>
            <Route path="/recepcao" element={<Recepcao />} />
            <Route path="/triagem" element={<Triagem />} />
            <Route path="/consultorio" element={<Consultorio />} />
            <Route path="/laboratorio" element={<Laboratorio />} />
            <Route path="/farmacia" element={<Farmacia />} />
            <Route path="/estoque" element={<Estoque />} />
            <Route path="/internacao" element={<Internacao />} />
            <Route path="/gestao" element={<Gestao />} />
            <Route path="/supervisao" element={<Supervisao />} />
            <Route path="*" element={<Navigate to={inicio} replace />} />
          </Routes>
        )}
      </main>
      {trocandoSenha && <TrocarSenha onFechar={() => setTrocandoSenha(false)} />}
    </UsuarioCtx.Provider>
  );
}
