package br.com.prontuario.web;

import java.util.LinkedHashMap;
import java.util.Map;

/** Monta um Map para o JSON aceitando valores nulos (Map.of não aceita). */
final class Mapa {

    private Mapa() {
    }

    static Map<String, Object> de(Object... chaveValor) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i + 1 < chaveValor.length; i += 2) {
            m.put((String) chaveValor[i], chaveValor[i + 1]);
        }
        return m;
    }
}
