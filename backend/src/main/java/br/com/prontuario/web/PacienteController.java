package br.com.prontuario.web;

import br.com.prontuario.dominio.*;
import br.com.prontuario.repositorio.AtendimentoRepository;
import br.com.prontuario.repositorio.PacienteRepository;
import br.com.prontuario.seguranca.Contexto;
import br.com.prontuario.servico.AuditoriaService;
import br.com.prontuario.servico.ProntuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** Recepção: busca, cadastro e abertura de atendimento. */
@RestController
@RequestMapping("/api/pacientes")
public class PacienteController {

    private final PacienteRepository pacientes;
    private final AtendimentoRepository atendimentos;
    private final ProntuarioService prontuario;
    private final AuditoriaService auditoria;

    public PacienteController(PacienteRepository pacientes, AtendimentoRepository atendimentos,
                              ProntuarioService prontuario, AuditoriaService auditoria) {
        this.pacientes = pacientes;
        this.atendimentos = atendimentos;
        this.prontuario = prontuario;
        this.auditoria = auditoria;
    }

    /** Busca por nome, CPF ou cartão do SUS. Mostra o último atendimento de cada um. */
    @GetMapping
    public List<Map<String, Object>> buscar(@RequestParam(defaultValue = "") String q) {
        Contexto.exigir(Perfil.RECEPCAO, Perfil.ENFERMAGEM, Perfil.MEDICO);
        String texto = q.trim().toLowerCase();
        String numeros = q.replaceAll("\\D", "");
        if (texto.length() < 2) {
            return List.of();
        }
        return pacientes.findAll().stream()
                .filter(p -> (p.nome != null && p.nome.toLowerCase().contains(texto))
                        || (!numeros.isEmpty() && ((p.cpf != null && p.cpf.replaceAll("\\D", "").contains(numeros))
                        || (p.cartaoSus != null && p.cartaoSus.replaceAll("\\D", "").contains(numeros)))))
                .limit(20)
                .map(p -> {
                    var ultimo = atendimentos.findByPacienteIdOrderByChegadaDesc(p.id).stream().findFirst().orElse(null);
                    return Mapa.de("paciente", p, "ultimoAtendimento", ultimo,
                            "voltouEmMenosDe3Dias", ultimo != null && ultimo.chegada.isAfter(LocalDateTime.now().minusDays(3)));
                }).toList();
    }

    @PostMapping
    @Transactional
    public Map<String, Object> cadastrar(@RequestBody Paciente dados) {
        Contexto.exigir(Perfil.RECEPCAO);
        if (dados.nome == null || dados.nome.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o nome");
        }
        dados.id = null;
        dados.alergias = dados.alergias == null ? "" : dados.alergias.toLowerCase();
        Paciente p = pacientes.save(dados);
        auditoria.registrar("Cadastrou o paciente " + p.nome);
        return abrir(p.id);
    }

    @PostMapping("/{id}/atendimentos")
    @Transactional
    public Map<String, Object> abrir(@PathVariable Long id) {
        Contexto.exigir(Perfil.RECEPCAO);
        Paciente p = prontuario.paciente(id);
        boolean jaAberto = atendimentos.findByPacienteIdOrderByChegadaDesc(id).stream()
                .anyMatch(a -> a.status != StatusAtendimento.ALTA);
        if (jaAberto) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Este paciente já está em atendimento");
        }
        Atendimento a = new Atendimento();
        a.pacienteId = p.id;
        a.chegada = LocalDateTime.now();
        a.status = StatusAtendimento.TRIAGEM;
        atendimentos.save(a);
        auditoria.registrar("Abriu atendimento de " + p.nome);
        return prontuario.resumo(a);
    }

    @GetMapping("/{id}/prontuario")
    public Map<String, Object> verProntuario(@PathVariable Long id) {
        Contexto.exigir(Perfil.ENFERMAGEM, Perfil.MEDICO);
        return prontuario.prontuario(id);
    }
}
