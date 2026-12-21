import type { Perfil, Risco } from './tipos';

export const RISCOS: { k: Risco; nome: string; cor: string; texto: string; prazo: string }[] = [
  { k: 'VERMELHO', nome: 'Vermelho', cor: '#d92d20', texto: '#fff', prazo: 'Emergência · imediato' },
  { k: 'LARANJA', nome: 'Laranja', cor: '#f2730c', texto: '#fff', prazo: 'Muito urgente · 10 min' },
  { k: 'AMARELO', nome: 'Amarelo', cor: '#f5c400', texto: '#2a2000', prazo: 'Urgente · 60 min' },
  { k: 'VERDE', nome: 'Verde', cor: '#2fa35b', texto: '#fff', prazo: 'Pouco urgente · 120 min' },
  { k: 'AZUL', nome: 'Azul', cor: '#2f6fe0', texto: '#fff', prazo: 'Não urgente · 240 min' },
];

export const risco = (k?: Risco | null) => RISCOS.find((r) => r.k === k);

export const SETORES: { perfil: Perfil; nome: string; caminho: string }[] = [
  { perfil: 'RECEPCAO', nome: 'Recepção', caminho: '/recepcao' },
  { perfil: 'ENFERMAGEM', nome: 'Triagem', caminho: '/triagem' },
  { perfil: 'MEDICO', nome: 'Consultório', caminho: '/consultorio' },
  { perfil: 'FARMACIA', nome: 'Farmácia', caminho: '/farmacia' },
  { perfil: 'GESTAO', nome: 'Gestão', caminho: '/gestao' },
];

/** Telas que cada setor vê no menu. */
export const TELAS: Record<Perfil, { nome: string; caminho: string }[]> = {
  RECEPCAO: [{ nome: 'Recepção', caminho: '/recepcao' }],
  ENFERMAGEM: [{ nome: 'Triagem', caminho: '/triagem' }, { nome: 'Internação', caminho: '/internacao' }, { nome: 'Laboratório', caminho: '/laboratorio' }],
  MEDICO: [{ nome: 'Consultório', caminho: '/consultorio' }, { nome: 'Internação', caminho: '/internacao' }, { nome: 'Laboratório', caminho: '/laboratorio' }],
  FARMACIA: [{ nome: 'Farmácia', caminho: '/farmacia' }, { nome: 'Estoque', caminho: '/estoque' }],
  GESTAO: [{ nome: 'Gestão', caminho: '/gestao' }, { nome: 'Estoque', caminho: '/estoque' }, { nome: 'Internação', caminho: '/internacao' }],
  PACIENTE: [],
  FAMILIA: [],
  MASTER: [{ nome: 'Supervisão', caminho: '/supervisao' }],
};

export const NOME_PERFIL: Record<Perfil, string> = {
  RECEPCAO: 'Recepção', ENFERMAGEM: 'Enfermagem', MEDICO: 'Médico', FARMACIA: 'Farmácia',
  GESTAO: 'Gestão', PACIENTE: 'Paciente', FAMILIA: 'Família', MASTER: 'Master',
};

const pad = (n: number) => String(n).padStart(2, '0');
export function dataHora(iso?: string | null) {
  if (!iso) return '';
  const d = new Date(iso);
  return `${pad(d.getDate())}/${pad(d.getMonth() + 1)}/${d.getFullYear()} ${pad(d.getHours())}:${pad(d.getMinutes())}`;
}
export const data = (iso?: string | null) => dataHora(iso).slice(0, 10);
export const hora = (iso?: string | null) => dataHora(iso).slice(11);

export function idade(nasc?: string | null) {
  if (!nasc) return '';
  const [a, m, d] = nasc.split('-').map(Number);
  const h = new Date();
  let i = h.getFullYear() - a;
  if (h.getMonth() + 1 < m || (h.getMonth() + 1 === m && h.getDate() < d)) i--;
  return `${i} anos`;
}

export function ha(iso: string) {
  const min = Math.round((Date.now() - new Date(iso).getTime()) / 60000);
  if (min < 60) return `${min} min`;
  const h = Math.round(min / 60);
  return h < 48 ? `${h} h` : `${Math.round(h / 24)} dias`;
}
