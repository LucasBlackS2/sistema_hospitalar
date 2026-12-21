import { FormEvent, useState } from 'react';
import { api } from '../api';
import { Aviso, useAcao } from '../componentes/comum';
import { dataHora } from '../util';

interface Resultado {
  codigo: string;
  paciente: string;
  entradaEm: string;
  emitidoEm: string;
  dias: number;
  medico: string;
}

/** Página pública: qualquer empresa confere se um atestado é verdadeiro. */
export default function ConferirAtestado() {
  const [codigo, setCodigo] = useState('');
  const [r, setR] = useState<Resultado | null>(null);
  const { erro, rodar } = useAcao();

  async function conferir(e: FormEvent) {
    e.preventDefault();
    setR(null);
    const x = await rodar(() => api<Resultado>(`/api/publico/atestados/${encodeURIComponent(codigo.trim())}`));
    if (x) setR(x);
  }

  return (
    <div className="tela-login">
      <div className="card login-card">
        <h2>Conferir atestado</h2>
        <form className="pilha" onSubmit={conferir}>
          <div className="campo"><label htmlFor="cod">Código do atestado</label><input id="cod" placeholder="AT-XXXXXXXX" value={codigo} onChange={(e) => setCodigo(e.target.value)} required /></div>
          <button className="btn">Conferir</button>
        </form>
        <Aviso tipo="perigo">{erro}</Aviso>
        {r && (
          <Aviso tipo="ok">
            Atestado {r.codigo} é verdadeiro. Paciente {r.paciente}, entrada em {dataHora(r.entradaEm)}, emitido em {dataHora(r.emitidoEm)},
            {' '}{r.dias} dia(s) de afastamento, por {r.medico}.
          </Aviso>
        )}
      </div>
    </div>
  );
}
