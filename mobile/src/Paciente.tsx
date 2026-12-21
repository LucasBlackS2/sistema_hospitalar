import { useState } from 'react';
import { Pressable, RefreshControl, ScrollView, Text, View } from 'react-native';
import { api } from './api';
import { cor, e } from './tema';
import { diaHora, hora } from './tipos';
import { usarDoses } from './usarDoses';

/** Tela do paciente: um remédio por vez, botões grandes Tomei / Não tomei. */
export default function Paciente({ aoSair }: { aoSair: () => void }) {
  const { dados, erro, setErro, atualizando, carregar } = usarDoses(aoSair);
  const [feito, setFeito] = useState('');

  async function marcar(tomou: boolean) {
    if (!dados?.proxima) return;
    try {
      await api(`/api/app/doses/${dados.proxima.id}`, { tomou });
      setFeito(tomou ? `Pronto! ${dados.proxima.remedio} marcado como tomado.` : 'Anotado. Sua família vai ser avisada.');
      carregar();
    } catch (x) {
      setErro((x as Error).message);
    }
  }

  const p = dados?.proxima;
  return (
    <View style={e.tela}>
      <View style={e.topo}>
        <View>
          <Text style={e.topoTitulo}>Olá, {dados?.paciente.nome.split(' ')[0] ?? ''}</Text>
          <Text style={e.topoSub}>Seus remédios</Text>
        </View>
        <Pressable onPress={aoSair} accessibilityRole="button"><Text style={[e.linkTexto, { color: '#fff' }]}>Sair</Text></Pressable>
      </View>
      <ScrollView contentContainerStyle={e.conteudo} refreshControl={<RefreshControl refreshing={atualizando} onRefresh={carregar} />}>
        {erro ? <Text style={e.erro} accessibilityRole="alert">{erro}</Text> : null}
        {feito ? <Text style={[e.erro, { backgroundColor: cor.okFundo, borderColor: cor.ok, color: cor.ok }]} accessibilityLiveRegion="polite">{feito}</Text> : null}
        {p ? (
          <View style={[e.card, { alignItems: 'center', paddingVertical: 28 }]}>
            <Text style={e.suave}>Próximo remédio · {diaHora(p.horario)}</Text>
            <Text style={{ fontSize: 34, fontWeight: '800', color: cor.tinta, textAlign: 'center' }}>{p.remedio}</Text>
            <Text style={[e.texto, { fontSize: 22 }]}>{p.quantidade}</Text>
            <View style={{ flexDirection: 'row', gap: 14, marginTop: 16, alignSelf: 'stretch' }}>
              <Pressable style={[grande, { backgroundColor: cor.ok }]} onPress={() => marcar(true)} accessibilityRole="button" accessibilityLabel={`Tomei ${p.remedio}`}>
                <Text style={icone}>✓</Text>
                <Text style={rotulo}>Tomei</Text>
              </Pressable>
              <Pressable style={[grande, { backgroundColor: cor.perigo }]} onPress={() => marcar(false)} accessibilityRole="button" accessibilityLabel={`Não tomei ${p.remedio}`}>
                <Text style={icone}>✕</Text>
                <Text style={rotulo}>Não tomei</Text>
              </Pressable>
            </View>
          </View>
        ) : dados ? (
          <View style={[e.card, { alignItems: 'center', paddingVertical: 28 }]}>
            <Text style={{ fontSize: 44 }}>✓</Text>
            <Text style={e.titulo}>Tudo em dia por hoje</Text>
          </View>
        ) : null}
        {dados && dados.hoje.length > 0 && (
          <View style={e.card}>
            <Text style={e.titulo}>Hoje</Text>
            {dados.hoje.map((d) => (
              <View key={d.id} style={e.item}>
                <Text style={[e.texto, { fontWeight: '800', width: 60 }]}>{hora(d.horario)}</Text>
                <Text style={[e.texto, { flex: 1 }]}>{d.remedio}</Text>
                <Text style={{ fontSize: 16, fontWeight: '800', color: d.tomou === true ? cor.ok : d.tomou === false ? cor.perigo : cor.suave }}>
                  {d.tomou === true ? '✓ Tomei' : d.tomou === false ? '✕ Não tomei' : 'Falta'}
                </Text>
              </View>
            ))}
          </View>
        )}
      </ScrollView>
    </View>
  );
}

const grande = { flex: 1, minHeight: 130, borderRadius: 20, alignItems: 'center' as const, justifyContent: 'center' as const, gap: 4 };
const icone = { color: '#fff', fontSize: 44, fontWeight: '800' as const };
const rotulo = { color: '#fff', fontSize: 22, fontWeight: '800' as const };
