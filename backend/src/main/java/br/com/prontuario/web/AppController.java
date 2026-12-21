package br.com.prontuario.web;

import br.com.prontuario.dominio.Dose;
import br.com.prontuario.dominio.Perfil;
import br.com.prontuario.dominio.Usuario;
import br.com.prontuario.repositorio.DoseRepository;
import br.com.prontuario.seguranca.Contexto;
import br.com.prontuario.servico.AuditoriaService;
import br.com.prontuario.servico.ProntuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** API do app do celular: o paciente marca as doses e a família acompanha. */
@RestController
@RequestMapping("/api/app")
public class AppController {

    public record Marcar(boolean tomou) {
    }

    private final DoseRepository doses;
    private final ProntuarioService prontuario;
    private final AuditoriaService auditoria;

    public AppController(DoseRepository doses, ProntuarioService prontuario, AuditoriaService auditoria) {
        this.doses = doses;
        this.prontuario = prontuario;
        this.auditoria = auditoria;
    }

    private Long pacienteDoUsuario() {
        Usuario u = Contexto.exigir(Perfil.PACIENTE, Perfil.FAMILIA);
        if (u.pacienteId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Este login não está ligado a um paciente");
        }
        return u.pacienteId;
    }

    /** Doses de hoje e de amanhã, a próxima pendente e o resumo dos últimos 7 dias. */
    @GetMapping("/doses")
    public Map<String, Object> doses() {
        Long pid = pacienteDoUsuario();
        LocalDateTime inicioHoje = LocalDate.now().atStartOfDay();
        List<Dose> hoje = doses.findByPacienteIdAndHorarioBetweenOrderByHorarioAsc(pid, inicioHoje, inicioHoje.plusDays(1));
        List<Dose> proximas = doses.findByPacienteIdAndHorarioBetweenOrderByHorarioAsc(pid, inicioHoje, inicioHoje.plusDays(2));
        Dose proxima = proximas.stream().filter(d -> d.tomou == null).findFirst().orElse(null);
        List<Dose> semana = doses.findByPacienteIdAndHorarioBetweenOrderByHorarioAsc(pid, inicioHoje.minusDays(6), LocalDateTime.now());
        long marcadas = semana.stream().filter(d -> d.tomou != null).count();
        long tomadas = semana.stream().filter(d -> Boolean.TRUE.equals(d.tomou)).count();
        List<Dose> alertas = semana.stream()
                .filter(d -> Boolean.FALSE.equals(d.tomou) || (d.tomou == null && d.horario.isBefore(LocalDateTime.now().minusMinutes(30))))
                .toList();
        var p = prontuario.paciente(pid);
        return Mapa.de("paciente", Mapa.de("nome", p.nome, "telefone", p.telefone),
                "proxima", proxima, "hoje", hoje,
                "semana", Mapa.de("marcadas", marcadas, "tomadas", tomadas,
                        "porcentagem", marcadas == 0 ? 0 : Math.round(tomadas * 100.0 / marcadas)),
                "alertas", alertas);
    }

    @PostMapping("/doses/{id}")
    @Transactional
    public Dose marcar(@PathVariable Long id, @RequestBody Marcar m) {
        Usuario u = Contexto.exigir(Perfil.PACIENTE);
        Dose d = doses.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!d.pacienteId.equals(u.pacienteId) && u.perfil != Perfil.MASTER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Esta dose não é sua");
        }
        if (d.tomou != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Esta dose já foi marcada");
        }
        d.tomou = m.tomou();
        d.marcadoEm = LocalDateTime.now();
        auditoria.registrar("Paciente marcou " + (m.tomou() ? "Tomei" : "Não tomei") + ": " + d.remedio);
        return doses.save(d);
    }
}
