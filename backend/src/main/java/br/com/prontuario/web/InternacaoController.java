package br.com.prontuario.web;

import br.com.prontuario.dominio.*;
import br.com.prontuario.repositorio.*;
import br.com.prontuario.seguranca.Contexto;
import br.com.prontuario.servico.Alergias;
import br.com.prontuario.servico.AuditoriaService;
import br.com.prontuario.servico.EstoqueService;
import br.com.prontuario.servico.ProntuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/internacao")
public class InternacaoController {

    public record NovaPrescricao(String remedio, String via, String horarios) {
    }

    public record Checar(String horario, boolean aplicado) {
    }

    private final LeitoRepository leitos;
    private final AtendimentoRepository atendimentos;
    private final PrescricaoInternacaoRepository prescricoes;
    private final ChecagemRepository checagens;
    private final EvolucaoRepository evolucoes;
    private final ProntuarioService prontuario;
    private final EstoqueService estoque;
    private final AuditoriaService auditoria;

    public InternacaoController(LeitoRepository leitos, AtendimentoRepository atendimentos,
                                PrescricaoInternacaoRepository prescricoes, ChecagemRepository checagens,
                                EvolucaoRepository evolucoes, ProntuarioService prontuario, EstoqueService estoque,
                                AuditoriaService auditoria) {
        this.leitos = leitos;
        this.atendimentos = atendimentos;
        this.prescricoes = prescricoes;
        this.checagens = checagens;
        this.evolucoes = evolucoes;
        this.prontuario = prontuario;
        this.estoque = estoque;
        this.auditoria = auditoria;
    }

    /** Mapa de leitos: cada leito com quem está nele, e a lista de quem espera leito. */
    @GetMapping("/leitos")
    public Map<String, Object> mapa() {
        Contexto.exigir(Perfil.ENFERMAGEM, Perfil.MEDICO, Perfil.GESTAO);
        List<Map<String, Object>> lista = new ArrayList<>();
        for (Leito l : leitos.findAllByOrderByIdAsc()) {
            var a = atendimentos.findFirstByLeitoIdAndStatus(l.id, StatusAtendimento.INTERNADO).orElse(null);
            lista.add(Mapa.de("leito", l, "ocupante", a == null ? null : prontuario.resumo(a)));
        }
        var espera = atendimentos.findByStatusOrderByChegadaAsc(StatusAtendimento.AGUARDANDO_LEITO).stream()
                .map(prontuario::resumo).toList();
        return Mapa.de("leitos", lista, "aguardando", espera);
    }

    @PostMapping("/atendimentos/{id}/leito/{leitoId}")
    @Transactional
    public Map<String, Object> colocarNoLeito(@PathVariable Long id, @PathVariable Long leitoId) {
        Contexto.exigir(Perfil.ENFERMAGEM, Perfil.MEDICO);
        Atendimento a = prontuario.atendimento(id);
        Leito l = leitos.findById(leitoId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (atendimentos.findFirstByLeitoIdAndStatus(l.id, StatusAtendimento.INTERNADO).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Este leito está ocupado");
        }
        a.leitoId = l.id;
        a.status = StatusAtendimento.INTERNADO;
        atendimentos.save(a);
        auditoria.registrar("Colocou o atendimento " + a.id + " no " + l.numero);
        return prontuario.resumo(a);
    }

    @PostMapping("/atendimentos/{id}/prescricoes")
    @Transactional
    public PrescricaoInternacao prescrever(@PathVariable Long id, @RequestBody NovaPrescricao d) {
        Contexto.exigir(Perfil.MEDICO);
        Atendimento a = prontuario.atendimento(id);
        if (d.remedio() == null || d.remedio().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o remédio");
        }
        String alergia = Alergias.conflito(prontuario.paciente(a.pacienteId).alergias, d.remedio());
        if (alergia != null) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Paciente alérgico a " + alergia + ". Troque o remédio.");
        }
        if (FarmaciaController.horarios(d.horarios()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe os horários, como 08:00, 20:00");
        }
        PrescricaoInternacao p = new PrescricaoInternacao();
        p.atendimentoId = a.id;
        p.remedio = d.remedio().trim();
        p.via = d.via();
        p.horarios = String.join(", ", FarmaciaController.horarios(d.horarios()));
        p.estoqueItemId = estoque.acharPorRemedio(p.remedio);
        p.assinatura = Contexto.assinatura();
        p.em = LocalDateTime.now();
        auditoria.registrar("Prescreveu " + p.remedio + " na internação " + a.id);
        return prescricoes.save(p);
    }

    /** Doses de hoje, em ordem de horário, com o que a enfermagem já checou. */
    @GetMapping("/atendimentos/{id}/hoje")
    public List<Map<String, Object>> hoje(@PathVariable Long id) {
        Contexto.exigir(Perfil.ENFERMAGEM, Perfil.MEDICO);
        Atendimento a = prontuario.atendimento(id);
        var lista = prescricoes.findByAtendimentoIdOrderByIdAsc(a.id);
        if (lista.isEmpty()) {
            return List.of();
        }
        LocalDate dia = LocalDate.now();
        var feitas = checagens.findByPrescricaoIdInAndDia(lista.stream().map(p -> p.id).toList(), dia);
        List<Map<String, Object>> doses = new ArrayList<>();
        for (PrescricaoInternacao p : lista) {
            for (String h : FarmaciaController.horarios(p.horarios)) {
                var ck = feitas.stream().filter(c -> c.prescricaoId.equals(p.id) && c.horario.equals(h)).findFirst().orElse(null);
                doses.add(Mapa.de("prescricao", p, "horario", h, "checagem", ck,
                        "atrasada", ck == null && dia.atTime(java.time.LocalTime.parse(h)).isBefore(LocalDateTime.now())));
            }
        }
        doses.sort(Comparator.comparing(m -> (String) m.get("horario")));
        return doses;
    }

    @PostMapping("/prescricoes/{id}/checar")
    @Transactional
    public Checagem checar(@PathVariable Long id, @RequestBody Checar d) {
        Contexto.exigir(Perfil.ENFERMAGEM);
        PrescricaoInternacao p = prescricoes.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        LocalDate dia = LocalDate.now();
        if (checagens.existsByPrescricaoIdAndDiaAndHorario(p.id, dia, d.horario())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Esta dose já foi checada");
        }
        Checagem c = new Checagem();
        c.prescricaoId = p.id;
        c.dia = dia;
        c.horario = d.horario();
        c.aplicado = d.aplicado();
        c.por = Contexto.assinatura();
        c.em = LocalDateTime.now();
        if (d.aplicado()) {
            var a = prontuario.atendimento(p.atendimentoId);
            estoque.movimentar(p.estoqueItemId, -1, "Aplicado em " + prontuario.paciente(a.pacienteId).nome + " (internação)");
        }
        auditoria.registrar((d.aplicado() ? "Aplicou " : "Marcou não aplicado: ") + p.remedio + " das " + d.horario());
        return checagens.save(c);
    }

    @PostMapping("/atendimentos/{id}/alta")
    @Transactional
    public Map<String, Object> alta(@PathVariable Long id) {
        Contexto.exigir(Perfil.MEDICO);
        Atendimento a = prontuario.atendimento(id);
        var lista = prescricoes.findByAtendimentoIdOrderByIdAsc(a.id);
        long aplicadas = lista.isEmpty() ? 0 : checagens.findAll().stream()
                .filter(c -> c.aplicado && lista.stream().anyMatch(p -> p.id.equals(c.prescricaoId))).count();
        a.status = StatusAtendimento.ALTA;
        a.saida = LocalDateTime.now();
        a.leitoId = null;
        atendimentos.save(a);
        Evolucao e = new Evolucao();
        e.atendimentoId = a.id;
        e.texto = "Alta da internação. " + aplicadas + " doses aplicadas e checadas pela enfermagem.";
        e.assinatura = Contexto.assinatura();
        e.em = LocalDateTime.now();
        evolucoes.save(e);
        auditoria.registrar("Deu alta da internação " + a.id);
        Map<String, Object> m = prontuario.detalhe(a);
        m.put("dosesAplicadas", aplicadas);
        return m;
    }
}
