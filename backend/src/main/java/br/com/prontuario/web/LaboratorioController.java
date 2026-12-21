package br.com.prontuario.web;

import br.com.prontuario.dominio.Exame;
import br.com.prontuario.dominio.Perfil;
import br.com.prontuario.repositorio.ExameRepository;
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

@RestController
@RequestMapping("/api/laboratorio")
public class LaboratorioController {

    public record Resultado(String resultado) {
    }

    private final ExameRepository exames;
    private final ProntuarioService prontuario;
    private final AuditoriaService auditoria;

    public LaboratorioController(ExameRepository exames, ProntuarioService prontuario, AuditoriaService auditoria) {
        this.exames = exames;
        this.prontuario = prontuario;
        this.auditoria = auditoria;
    }

    private Map<String, Object> comPaciente(Exame e) {
        var a = prontuario.atendimento(e.atendimentoId);
        return Mapa.de("exame", e, "paciente", prontuario.paciente(a.pacienteId).nome);
    }

    @GetMapping("/pendentes")
    public List<Map<String, Object>> pendentes() {
        Contexto.exigir(Perfil.MEDICO, Perfil.ENFERMAGEM);
        return exames.findByResultadoEmIsNullOrderByPedidoEmAsc().stream().map(this::comPaciente).toList();
    }

    @GetMapping("/prontos")
    public List<Map<String, Object>> prontos() {
        Contexto.exigir(Perfil.MEDICO, Perfil.ENFERMAGEM);
        return exames.findTop20ByResultadoEmIsNotNullOrderByResultadoEmDesc().stream().map(this::comPaciente).toList();
    }

    @PostMapping("/exames/{id}/resultado")
    @Transactional
    public Exame lancar(@PathVariable Long id, @RequestBody Resultado r) {
        Contexto.exigir(Perfil.MEDICO, Perfil.ENFERMAGEM);
        Exame e = exames.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (r.resultado() == null || r.resultado().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Escreva o resultado");
        }
        e.resultado = r.resultado().trim();
        e.resultadoPor = Contexto.assinatura();
        e.resultadoEm = LocalDateTime.now();
        auditoria.registrar("Lançou resultado de " + e.nome);
        return exames.save(e);
    }
}
