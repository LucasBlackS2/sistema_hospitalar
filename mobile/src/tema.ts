import { StyleSheet } from 'react-native';

export const cor = {
  fundo: '#f4f6fa',
  card: '#ffffff',
  tinta: '#121826',
  suave: '#4b5567',
  linha: '#dde3ec',
  azul: '#0a4fd6',
  topo: '#0a2b6b',
  ok: '#137a3d',
  okFundo: '#e3f6ea',
  perigo: '#b42318',
  perigoFundo: '#fdecea',
  alerta: '#8a5300',
  alertaFundo: '#fff3dc',
};

export const e = StyleSheet.create({
  tela: { flex: 1, backgroundColor: cor.fundo },
  conteudo: { padding: 20, gap: 16, paddingBottom: 48 },
  topo: { backgroundColor: cor.topo, paddingHorizontal: 20, paddingTop: 52, paddingBottom: 18, flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  topoTitulo: { color: '#fff', fontSize: 22, fontWeight: '800' },
  topoSub: { color: '#c9d6f2', fontSize: 15 },
  card: { backgroundColor: cor.card, borderRadius: 18, borderWidth: 1, borderColor: cor.linha, padding: 18, gap: 10 },
  titulo: { fontSize: 20, fontWeight: '800', color: cor.tinta },
  texto: { fontSize: 18, color: cor.tinta },
  suave: { fontSize: 16, color: cor.suave },
  rotulo: { fontSize: 16, fontWeight: '700', color: cor.suave },
  campo: { borderWidth: 2, borderColor: cor.linha, borderRadius: 12, paddingHorizontal: 14, minHeight: 54, fontSize: 18, backgroundColor: '#fff', color: cor.tinta },
  botao: { backgroundColor: cor.azul, borderRadius: 14, minHeight: 56, alignItems: 'center', justifyContent: 'center', paddingHorizontal: 18 },
  botaoTexto: { color: '#fff', fontSize: 18, fontWeight: '800' },
  linkTexto: { color: cor.azul, fontSize: 16, fontWeight: '700', padding: 10 },
  erro: { backgroundColor: cor.perigoFundo, borderColor: cor.perigo, borderWidth: 2, borderRadius: 12, padding: 12, color: cor.perigo, fontSize: 16, fontWeight: '700' },
  item: { flexDirection: 'row', alignItems: 'center', gap: 12, paddingVertical: 12, borderBottomWidth: 1, borderBottomColor: cor.linha },
});
