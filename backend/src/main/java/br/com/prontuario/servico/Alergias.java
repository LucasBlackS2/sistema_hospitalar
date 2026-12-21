package br.com.prontuario.servico;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/** Confere se um remédio bate com alguma alergia do paciente, incluindo nomes comerciais. */
public final class Alergias {

    private static final Map<String, List<String>> SINONIMOS = Map.of(
            "dipirona", List.of("dipirona", "novalgina", "metamizol"),
            "penicilina", List.of("penicilina", "amoxicilina", "ampicilina", "benzetacil"),
            "aas", List.of("aas", "acido acetilsalicilico", "aspirina"),
            "sulfa", List.of("sulfa", "sulfametoxazol", "bactrim"),
            "ibuprofeno", List.of("ibuprofeno", "advil"));

    private Alergias() {
    }

    static String normal(String s) {
        return Normalizer.normalize(s == null ? "" : s, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase().trim();
    }

    public static List<String> lista(String alergias) {
        if (alergias == null || alergias.isBlank()) {
            return List.of();
        }
        return Arrays.stream(alergias.split(",")).map(Alergias::normal).filter(s -> !s.isEmpty()).toList();
    }

    /** Devolve a alergia que bate com o remédio, ou null. */
    public static String conflito(String alergias, String remedio) {
        String r = normal(remedio);
        for (String a : lista(alergias)) {
            for (String palavra : SINONIMOS.getOrDefault(a, List.of(a))) {
                if (r.contains(palavra)) {
                    return a;
                }
            }
        }
        return null;
    }
}
