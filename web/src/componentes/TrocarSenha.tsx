import { FormEvent, useState } from 'react';
import { api } from '../api';
import { Aviso, useAcao } from './comum';

export default function TrocarSenha({ onFechar }: { onFechar: () => void }) {
  const [atual, setAtual] = useState('');
  const [nova, setNova] = useState('');
  const [ok, setOk] = useState('');
  const { erro, ocupado, rodar } = useAcao();

  async function enviar(e: FormEvent) {
    e.preventDefault();
    const r = await rodar(() => api<{ mensagem: string }>('/api/conta/trocar-senha', { body: { atual, nova } }));
    if (r) {
      setOk(r.mensagem);
      setAtual('');
      setNova('');
    }
  }

  return (
    <div className="fundo-modal" role="dialog" aria-modal="true" aria-label="Trocar senha" onClick={onFechar}>
      <form className="card modal" onClick={(e) => e.stopPropagation()} onSubmit={enviar}>
        <h2>Trocar minha senha</h2>
        <Aviso tipo="perigo">{erro}</Aviso>
        <Aviso tipo="ok">{ok}</Aviso>
        <div className="campo">
          <label htmlFor="ts-atual">Senha atual</label>
          <input id="ts-atual" type="password" autoComplete="current-password" value={atual} onChange={(e) => setAtual(e.target.value)} required />
        </div>
        <div className="campo">
          <label htmlFor="ts-nova">Nova senha</label>
          <input id="ts-nova" type="password" autoComplete="new-password" minLength={4} value={nova} onChange={(e) => setNova(e.target.value)} required />
        </div>
        <div className="linha">
          <button className="btn" disabled={ocupado}>Salvar</button>
          <button type="button" className="btn btn-borda" onClick={onFechar}>Fechar</button>
        </div>
      </form>
    </div>
  );
}
