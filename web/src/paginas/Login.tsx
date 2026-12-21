import { FormEvent, useEffect, useState } from 'react';
import { api, setToken } from '../api';
import { Aviso, useAcao } from '../componentes/comum';
import type { Usuario } from '../tipos';

type Tela = 'login' | 'master' | 'esqueci' | 'codigo';

export default function Login({ aoEntrar }: { aoEntrar: (u: Usuario) => void }) {
  const [tela, setTela] = useState<Tela>('login');
  const [ok, setOk] = useState('');
  const [login, setLogin] = useState('');
  const [senha, setSenha] = useState('');
  const [telefone, setTelefone] = useState('');
  const [nome, setNome] = useState('');
  const [codigo, setCodigo] = useState('');
  const [codigoDemo, setCodigoDemo] = useState('');
  const { erro, setErro, ocupado, rodar } = useAcao();

  useEffect(() => {
    api<{ precisaCriarMaster: boolean }>('/api/auth/estado')
      .then((r) => r.precisaCriarMaster && setTela('master'))
      .catch(() => setErro('Não consegui falar com o servidor. Ele está ligado?'));
  }, [setErro]);

  function ir(t: Tela) {
    setErro('');
    setOk('');
    setSenha('');
    setTela(t);
  }

  async function entrar(e: FormEvent) {
    e.preventDefault();
    const r = await rodar(() => api<{ token: string; usuario: Usuario }>('/api/auth/login', { body: { login, senha } }));
    if (r) {
      setToken(r.token);
      aoEntrar(r.usuario);
    }
  }

  async function criarMaster(e: FormEvent) {
    e.preventDefault();
    const r = await rodar(() => api<{ mensagem: string }>('/api/auth/primeiro-acesso', { body: { login, nome, senha, telefone } }));
    if (r) {
      ir('login');
      setOk(r.mensagem);
    }
  }

  async function pedirCodigo(e: FormEvent) {
    e.preventDefault();
    const r = await rodar(() => api<{ mensagem: string; codigoDemonstracao: string }>('/api/auth/esqueci', { body: { login, telefone } }));
    if (r) {
      setCodigoDemo(r.codigoDemonstracao);
      setOk(r.mensagem);
      setTela('codigo');
    }
  }

  async function redefinir(e: FormEvent) {
    e.preventDefault();
    const r = await rodar(() => api<{ mensagem: string }>('/api/auth/redefinir', { body: { login, codigo, novaSenha: senha } }));
    if (r) {
      ir('login');
      setOk(r.mensagem);
    }
  }

  return (
    <div className="tela-login">
      <div className="login-marca">
        <h1>Prontuário Único</h1>
        <p>Recepção, triagem, consultório, farmácia e internação num prontuário só.</p>
      </div>
      <div className="card login-card">
        <Aviso tipo="perigo">{erro}</Aviso>
        <Aviso tipo="ok">{ok}</Aviso>

        {tela === 'master' && (
          <form className="pilha" onSubmit={criarMaster}>
            <h2>Primeiro acesso</h2>
            <p className="suave">Crie o acesso master. Ele não aparece para os outros usuários e vê tudo o que acontece, para dar suporte.</p>
            <Campo id="m-login" rotulo="Login do master" valor={login} muda={setLogin} auto="username" />
            <Campo id="m-nome" rotulo="Seu nome" valor={nome} muda={setNome} />
            <Campo id="m-senha" rotulo="Senha" valor={senha} muda={setSenha} tipo="password" auto="new-password" />
            <Campo id="m-tel" rotulo="Telefone para recuperar a senha" valor={telefone} muda={setTelefone} tipo="tel" />
            <button className="btn" disabled={ocupado}>Criar acesso master</button>
          </form>
        )}

        {tela === 'login' && (
          <form className="pilha" onSubmit={entrar}>
            <h2>Entrar</h2>
            <Campo id="l-login" rotulo="Login" valor={login} muda={setLogin} auto="username" />
            <Campo id="l-senha" rotulo="Senha" valor={senha} muda={setSenha} tipo="password" auto="current-password" />
            <button className="btn" disabled={ocupado}>Entrar</button>
            <button type="button" className="btn btn-borda" onClick={() => ir('esqueci')}>Esqueci minha senha</button>
            <p className="pequeno suave">
              Logins de exemplo (senha 1234): ana (recepção), carla (enfermagem), paulo e fernanda (médicos),
              ricardo (farmácia), diretoria (gestão).
            </p>
          </form>
        )}

        {tela === 'esqueci' && (
          <form className="pilha" onSubmit={pedirCodigo}>
            <h2>Recuperar senha</h2>
            <Campo id="e-login" rotulo="Seu login" valor={login} muda={setLogin} />
            <Campo id="e-tel" rotulo="Telefone cadastrado" valor={telefone} muda={setTelefone} tipo="tel" />
            <button className="btn" disabled={ocupado}>Mandar código</button>
            <button type="button" className="btn btn-borda" onClick={() => ir('login')}>Voltar</button>
          </form>
        )}

        {tela === 'codigo' && (
          <form className="pilha" onSubmit={redefinir}>
            <h2>Criar nova senha</h2>
            <Aviso tipo="info">Na demonstração, o código é {codigoDemo}. Num sistema real ele chega por SMS.</Aviso>
            <Campo id="c-cod" rotulo="Código" valor={codigo} muda={setCodigo} />
            <Campo id="c-nova" rotulo="Nova senha" valor={senha} muda={setSenha} tipo="password" auto="new-password" />
            <button className="btn" disabled={ocupado}>Salvar nova senha</button>
            <button type="button" className="btn btn-borda" onClick={() => ir('login')}>Voltar</button>
          </form>
        )}
      </div>
    </div>
  );
}

function Campo(p: { id: string; rotulo: string; valor: string; muda: (v: string) => void; tipo?: string; auto?: string }) {
  return (
    <div className="campo">
      <label htmlFor={p.id}>{p.rotulo}</label>
      <input id={p.id} type={p.tipo ?? 'text'} autoComplete={p.auto} value={p.valor} onChange={(e) => p.muda(e.target.value)} required />
    </div>
  );
}
