export type Perfil = 'RECEPCAO' | 'ENFERMAGEM' | 'MEDICO' | 'FARMACIA' | 'GESTAO' | 'PACIENTE' | 'FAMILIA' | 'MASTER';
export type Risco = 'VERMELHO' | 'LARANJA' | 'AMARELO' | 'VERDE' | 'AZUL';
export type Status = 'TRIAGEM' | 'MEDICO' | 'FARMACIA' | 'AGUARDANDO_LEITO' | 'INTERNADO' | 'ALTA';

export interface Usuario {
  id: number;
  login: string;
  nome: string;
  registro?: string | null;
  perfil: Perfil;
  vendoComo: Perfil;
  master: boolean;
  telefone?: string;
  ultimoAcesso?: string | null;
}

export interface Paciente {
  id: number;
  nome: string;
  nascimento?: string | null;
  cpf?: string;
  cartaoSus?: string;
  telefone?: string;
  familiar?: string;
  telefoneFamiliar?: string;
  alergias?: string;
  doencasCronicas?: string;
  cirurgias?: string;
  controlados?: string;
}

export interface Atendimento {
  id: number;
  pacienteId: number;
  chegada: string;
  saida?: string | null;
  status: Status;
  pressao?: string;
  glicemia?: string;
  temperatura?: string;
  queixa?: string;
  risco?: Risco | null;
  triagemPor?: string;
  triagemEm?: string;
  leitoId?: number | null;
}

export interface Leito {
  id: number;
  setor: string;
  numero: string;
}

export interface ResumoAtendimento {
  atendimento: Atendimento;
  paciente: Paciente;
  alergias: string[];
  retorno: { chegada: string; queixa: string } | null;
  leito: Leito | null;
}

export interface Evolucao {
  id: number;
  texto: string;
  assinatura: string;
  em: string;
}

export interface ItemReceita {
  id: number;
  remedio: string;
  quantidade?: string;
  horarios?: string | null;
  dias?: number | null;
  aplicarAgora: boolean;
  assinatura: string;
  em: string;
  aplicadoEm?: string | null;
  entregueEm?: string | null;
}

export interface Exame {
  id: number;
  nome: string;
  pedidoPor: string;
  pedidoEm: string;
  resultado?: string | null;
  resultadoEm?: string | null;
}

export interface Atestado {
  id: number;
  codigo: string;
  dias: number;
  cid?: string | null;
  entradaEm: string;
  emitidoEm: string;
  assinatura: string;
  vias: number;
}

export interface Prescricao {
  id: number;
  remedio: string;
  via: string;
  horarios: string;
  assinatura: string;
}

export interface DetalheAtendimento extends ResumoAtendimento {
  evolucoes: Evolucao[];
  receita: ItemReceita[];
  exames: Exame[];
  atestados: Atestado[];
  prescricoes: Prescricao[];
}

export interface EstoqueItem {
  id: number;
  nome: string;
  unidade: string;
  quantidade: number;
  minimo: number;
  lote: string;
  validade: string;
}
