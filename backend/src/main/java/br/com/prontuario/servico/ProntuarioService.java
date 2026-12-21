package br.com.prontuario.servico;

import br.com.prontuario.dominio.*;
import br.com.prontuario.repositorio.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.*;

/** Monta o que as telas mostram de um atendimento e do prontuário inteiro do paciente. */
@Service
public class ProntuarioService {

    private final PacienteRepository pacientes;
    private final AtendimentoRepository atendimentos;
    private final EvolucaoRepository evolucoes;
    private final ItemReceitaRepository itens;
    private final ExameRepository exames;
    private final AtestadoRepository atestados;
    private final PrescricaoInternacaoRepository prescricoes;
    private final LeitoRepository leitos;

    public ProntuarioService(PacienteRepository pacientes, AtendimentoRepository atendimentos,
                             EvolucaoRepository evolucoes, ItemReceitaRepository itens, ExameRepository exames,
                             AtestadoRepository atestados, PrescricaoInternacaoRepository prescricoes,
                             LeitoRepository leitos) {
        this.pacientes = pacientes;
        this.atendimentos = atendimentos;
        this.evolucoes = evolucoes;
        this.itens = itens;
        this.exames = exames;
        this.atestados = atestados;
        this.prescricoes = prescricoes;
        this.leitos = leitos;
    }

    public Paciente paciente(Long id) {
        return pacientes.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente não encontrado"));
    }

    public Atendimento atendimento(Long id) {
        return atendimentos.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Atendimento não encontrado"));
    }

    /** Atendimento anterior se o paciente voltou em menos de 3 dias. */
    public Atendimento retornoRecente(Atendimento a) {
        return atendimentos.findByPacienteIdOrderByChegadaDesc(a.pacienteId).stream()
                .filter(x -> !x.id.equals(a.id) && x.chegada.isBefore(a.chegada))
                .filter(x -> Duration.between(x.chegada, a.chegada).toHours() < 72)
                .findFirst().orElse(null);
    }

    /** Resumo para filas e listas. */
    public Map<String, Object> resumo(Atendimento a) {
        Paciente p = paciente(a.pacienteId);
        Atendimento anterior = retornoRecente(a);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("atendimento", a);
        m.put("paciente", p);
        m.put("alergias", Alergias.lista(p.alergias));
        m.put("retorno", anterior == null ? null : Map.of("chegada", anterior.chegada,
                "queixa", anterior.queixa == null ? "" : anterior.queixa));
        m.put("leito", a.leitoId == null ? null : leitos.findById(a.leitoId).orElse(null));
        return m;
    }

    /** Tudo de um atendimento. */
    public Map<String, Object> detalhe(Atendimento a) {
        Map<String, Object> m = resumo(a);
        m.put("evolucoes", evolucoes.findByAtendimentoIdOrderByEmAsc(a.id));
        m.put("receita", itens.findByAtendimentoIdOrderByIdAsc(a.id));
        m.put("exames", exames.findByAtendimentoIdOrderByIdAsc(a.id));
        m.put("atestados", atestados.findByAtendimentoIdOrderByIdAsc(a.id));
        m.put("prescricoes", prescricoes.findByAtendimentoIdOrderByIdAsc(a.id));
        return m;
    }

    /** O prontuário é do paciente: todos os atendimentos, com quem fez cada coisa. */
    public Map<String, Object> prontuario(Long pacienteId) {
        Paciente p = paciente(pacienteId);
        List<Map<String, Object>> lista = new ArrayList<>();
        for (Atendimento a : atendimentos.findByPacienteIdOrderByChegadaDesc(pacienteId)) {
            lista.add(detalhe(a));
        }
        return Map.of("paciente", p, "alergias", Alergias.lista(p.alergias), "atendimentos", lista);
    }
}
