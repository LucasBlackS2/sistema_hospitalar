import { Linking, Pressable, RefreshControl, ScrollView, Text, View } from 'react-native';
import { cor, e } from './tema';
import { diaHora, hora } from './tipos';
import { usarDoses } from './usarDoses';

/** Tela da família: alertas, lista de hoje e quanto foi tomado na semana. */
export default function Familia({ aoSair }: { aoSair: () => void }) {
  const { dados, erro, atualizando, carregar } = usarDoses(aoSair);
  const nome = dados?.paciente.nome ?? '';
  const pct = dados?.semana.porcentagem ?? 0;

  return (
    <View style={e.tela}>
      <View style={e.topo}>
        <View>
          <Text style={e.topoTitulo}>Acompanhando</Text>
          <Text style={e.topoSub}>{nome}</Text>
        </View>
        <Pressable onPress={aoSair} accessibilityRole="button"><Text style={[e.linkTexto, { color: '#fff' }]}>Sair</Text></Pressable>
      </View>
      <ScrollView contentContainerStyle={e.conteudo} refreshControl={<RefreshControl refreshing={atualizando} onRefresh={carregar} />}>
        {erro ? <Text style={e.erro} accessibilityRole="alert">{erro}</Text> : null}
        {dados && dados.alertas.length > 0 && (
          <View style={[e.card, { backgroundColor: cor.perigoFundo, borderColor: cor.perigo, borderWidth: 2 }]}>
            <Text style={[e.titulo, { color: cor.perigo }]}>Atenção</Text>
            {dados.alertas.map((d) => (
              <Text key={d.id} style={[e.texto, { color: cor.perigo }]}>
                {d.tomou === false ? 'Não tomou' : 'Ainda não marcou'} {d.remedio} · {diaHora(d.horario)}
              </Text>
            ))}
            {dados.paciente.telefone ? (
              <Pressable style={[e.botao, { backgroundColor: cor.perigo }]} onPress={() => Linking.openURL(`tel:${dados.paciente.telefone}`)} accessibilityRole="button">
                <Text style={e.botaoTexto}>Ligar para {nome.split(' ')[0]}</Text>
              </Pressable>
            ) : null}
          </View>
        )}
        {dados && dados.alertas.length === 0 && (
          <View style={[e.card, { backgroundColor: cor.okFundo, borderColor: cor.ok }]}>
            <Text style={[e.titulo, { color: cor.ok }]}>✓ Tudo certo até agora</Text>
          </View>
        )}
        {dados && (
          <View style={e.card}>
            <Text style={e.titulo}>Últimos 7 dias</Text>
            <Text style={{ fontSize: 44, fontWeight: '800', color: pct >= 80 ? cor.ok : pct >= 50 ? cor.alerta : cor.perigo }}>{pct}%</Text>
            <View style={{ height: 14, borderRadius: 7, backgroundColor: cor.linha, overflow: 'hidden' }} accessibilityRole="progressbar" accessibilityValue={{ min: 0, max: 100, now: pct }}>
              <View style={{ width: `${pct}%`, height: '100%', backgroundColor: pct >= 80 ? cor.ok : pct >= 50 ? '#d18f1a' : cor.perigo }} />
            </View>
            <Text style={e.suave}>{dados.semana.tomadas} de {dados.semana.marcadas} remédios tomados</Text>
          </View>
        )}
        {dados && (
          <View style={e.card}>
            <Text style={e.titulo}>Hoje</Text>
            {dados.hoje.length === 0 && <Text style={e.suave}>Nenhum remédio hoje.</Text>}
            {dados.hoje.map((d) => (
              <View key={d.id} style={e.item}>
                <Text style={[e.texto, { fontWeight: '800', width: 60 }]}>{hora(d.horario)}</Text>
                <View style={{ flex: 1 }}>
                  <Text style={e.texto}>{d.remedio}</Text>
                  <Text style={e.suave}>{d.quantidade}</Text>
                </View>
                <Text style={{ fontSize: 16, fontWeight: '800', color: d.tomou === true ? cor.ok : d.tomou === false ? cor.perigo : cor.suave }}>
                  {d.tomou === true ? '✓ Tomou' : d.tomou === false ? '✕ Não tomou' : 'Falta'}
                </Text>
              </View>
            ))}
          </View>
        )}
      </ScrollView>
    </View>
  );
}
