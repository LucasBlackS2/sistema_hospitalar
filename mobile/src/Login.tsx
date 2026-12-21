import { useState } from 'react';
import { ActivityIndicator, KeyboardAvoidingView, Platform, Pressable, ScrollView, Text, TextInput, View } from 'react-native';
import { api, definirServidor, definirToken } from './api';
import { cor, e } from './tema';
import type { Usuario } from './tipos';

export default function Login({ servidor, aoEntrar }: { servidor: string; aoEntrar: (u: Usuario) => void }) {
  const [login, setLogin] = useState('');
  const [senha, setSenha] = useState('');
  const [url, setUrl] = useState(servidor);
  const [verServidor, setVerServidor] = useState(false);
  const [erro, setErro] = useState('');
  const [carregando, setCarregando] = useState(false);

  async function entrar() {
    setErro('');
    setCarregando(true);
    try {
      await definirServidor(url);
      const r = await api<{ token: string; usuario: Usuario }>('/api/auth/login', { login, senha });
      if (r.usuario.perfil !== 'PACIENTE' && r.usuario.perfil !== 'FAMILIA') {
        throw new Error('Este app é para paciente e família. A equipe usa o site.');
      }
      await definirToken(r.token);
      aoEntrar(r.usuario);
    } catch (x) {
      setErro((x as Error).message);
    } finally {
      setCarregando(false);
    }
  }

  return (
    <KeyboardAvoidingView style={e.tela} behavior={Platform.OS === 'ios' ? 'padding' : undefined}>
      <View style={[e.topo, { flexDirection: 'column', alignItems: 'flex-start', paddingBottom: 32 }]}>
        <Text style={[e.topoTitulo, { fontSize: 30 }]}>Prontuário Único</Text>
        <Text style={e.topoSub}>Seus remédios na hora certa.</Text>
      </View>
      <ScrollView contentContainerStyle={e.conteudo} keyboardShouldPersistTaps="handled">
        <View style={e.card}>
          <Text style={e.titulo}>Entrar</Text>
          <Text style={e.rotulo} nativeID="rot-login">Login</Text>
          <TextInput style={e.campo} value={login} onChangeText={setLogin} autoCapitalize="none" autoCorrect={false} accessibilityLabelledBy="rot-login" accessibilityLabel="Login" />
          <Text style={e.rotulo} nativeID="rot-senha">Senha</Text>
          <TextInput style={e.campo} value={senha} onChangeText={setSenha} secureTextEntry accessibilityLabelledBy="rot-senha" accessibilityLabel="Senha" onSubmitEditing={entrar} />
          {erro ? <Text style={e.erro} accessibilityRole="alert">{erro}</Text> : null}
          <Pressable style={[e.botao, carregando && { opacity: 0.6 }]} onPress={entrar} disabled={carregando} accessibilityRole="button">
            {carregando ? <ActivityIndicator color="#fff" /> : <Text style={e.botaoTexto}>Entrar</Text>}
          </Pressable>
          <Text style={e.suave}>Esqueceu a senha? Peça na recepção do hospital.</Text>
        </View>
        <Pressable onPress={() => setVerServidor(!verServidor)} accessibilityRole="button">
          <Text style={e.linkTexto}>{verServidor ? 'Esconder endereço do servidor' : 'Endereço do servidor'}</Text>
        </Pressable>
        {verServidor && (
          <View style={e.card}>
            <Text style={e.rotulo}>Servidor</Text>
            <TextInput style={e.campo} value={url} onChangeText={setUrl} autoCapitalize="none" autoCorrect={false} keyboardType="url" accessibilityLabel="Endereço do servidor" />
            <Text style={[e.suave, { color: cor.suave }]}>No celular, use o IP do computador, por exemplo http://192.168.0.10:8080</Text>
          </View>
        )}
      </ScrollView>
    </KeyboardAvoidingView>
  );
}
