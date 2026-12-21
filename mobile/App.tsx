import { StatusBar } from 'expo-status-bar';
import { useCallback, useEffect, useState } from 'react';
import { ActivityIndicator, View } from 'react-native';
import { api, carregarSessao, definirToken } from './src/api';
import Familia from './src/Familia';
import Login from './src/Login';
import Paciente from './src/Paciente';
import { cor } from './src/tema';
import type { Usuario } from './src/tipos';

export default function App() {
  const [pronto, setPronto] = useState(false);
  const [servidor, setServidor] = useState('');
  const [usuario, setUsuario] = useState<Usuario | null>(null);

  useEffect(() => {
    (async () => {
      const s = await carregarSessao();
      setServidor(s.servidor);
      if (s.logado) {
        try {
          setUsuario(await api<Usuario>('/api/conta/eu'));
        } catch {
          await definirToken(null);
        }
      }
      setPronto(true);
    })();
  }, []);

  const sair = useCallback(async () => {
    try {
      await api('/api/conta/sair', {});
    } catch {
      /* já saiu */
    }
    await definirToken(null);
    setUsuario(null);
  }, []);

  if (!pronto) {
    return <View style={{ flex: 1, alignItems: 'center', justifyContent: 'center', backgroundColor: cor.topo }}><ActivityIndicator color="#fff" size="large" /></View>;
  }
  return (
    <>
      <StatusBar style="light" />
      {!usuario ? <Login servidor={servidor} aoEntrar={setUsuario} />
        : usuario.perfil === 'FAMILIA' ? <Familia aoSair={sair} />
        : <Paciente aoSair={sair} />}
    </>
  );
}
