export interface Usuario {
  id: number;
  nome: string;
  perfil: string;
  vendoComo: string;
}

export interface Dose {
  id: number;
  remedio: string;
  quantidade: string;
  horario: string;
  tomou: boolean | null;
  marcadoEm: string | null;
}

export interface Doses {
  paciente: { nome: string; telefone: string | null };
  proxima: Dose | null;
  hoje: Dose[];
  semana: { marcadas: number; tomadas: number; porcentagem: number };
  alertas: Dose[];
}

export const hora = (iso: string) => iso.slice(11, 16);
export const diaHora = (iso: string) => `${iso.slice(8, 10)}/${iso.slice(5, 7)} às ${hora(iso)}`;
