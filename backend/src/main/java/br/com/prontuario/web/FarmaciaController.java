package br.com.prontuario.web;

import br.com.prontuario.dominio.*;
import br.com.prontuario.repositorio.AtendimentoRepository;
import br.com.prontuario.repositorio.DoseRepository;
import br.com.prontuario.repositorio.ItemReceitaRepository;
import br.com.prontuario.seguranca.Contexto;
import br.com.prontuario.servico.AuditoriaService;
import br.com.prontuario.servico.EstoqueService;
import br.com.prontuario.servico.ProntuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/farmacia")
public class FarmaciaController {

    private final AtendimentoRepository atendimentos;
    private final ItemReceitaRepository itens;
    private final DoseRepository doses;
    private final ProntuarioService prontuario;
    private final EstoqueService estoque;
    private final AuditoriaService auditoria;

    public FarmaciaController(AtendimentoRepository atendimentos, ItemReceitaRepository itens, DoseRepository doses,
                              ProntuarioService prontuario, EstoqueService estoque, AuditoriaService auditoria) {
        this.atendimentos = atendimentos;
        this.itens = itens;
        this.doses = doses;
        this.prontuario = prontuario;
        this.estoque = estoque;
        this.auditoria = auditoria;
    }

    @GetMapping("/fila")
    public List<Map<String, Object>> fila() {
        Contexto.exigir(Perfil.FARMACIA, Perfil.ENFERMAGEM);
        return atendimentos.findByStatusOrderByChegadaAsc(StatusAtendimento.FARMACIA).stream()
                .map(prontuario::detalhe).toList();
    }

    @PostMapping("/itens/{id}/aplicar")
    @Transactional
    public ItemReceita aplicar(@PathVariable Long id) {
        Contexto.exigir(Perfil.FARMACIA, Perfil.ENFERMAGEM);
        ItemReceita i = itens.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!i.aplicarAgora || i.aplicadoEm != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Este remédio não está para aplicar");
        }
        i.aplicadoEm = LocalDateTime.now();
        i.aplicadoPor = Contexto.assinatura();
        var a = prontuario.atendimento(i.atendimentoId);
        estoque.movimentar(i.estoqueItemId, -1, "Aplicado em " + prontuario.paciente(a.pacienteId).nome);
        auditoria.registrar("Aplicou " + i.remedio);
        return itens.save(i);
    }

    /** Entrega os remédios de casa, dá baixa no estoque, manda os horários para o app e dá alta. */
    @PostMapping("/atendimentos/{id}/entregar")
    @Transactional
    public Map<String, Object> entregar(@PathVariable Long id) {
        Contexto.exigir(Perfil.FARMACIA);
        Atendimento a = prontuario.atendimento(id);
        List<ItemReceita> lista = itens.findByAtendimentoIdOrderByIdAsc(a.id);
        if (lista.stream().anyMatch(i -> i.aplicarAgora && i.aplicadoEm == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Marque as doses aplicadas antes de entregar");
        }
        String nome = prontuario.paciente(a.pacienteId).nome;
        LocalDateTime agora = LocalDateTime.now();
        for (ItemReceita i : lista) {
            if (i.aplicarAgora || i.entregueEm != null) {
                continue;
            }
            List<String> horarios = horarios(i.horarios);
            int dias = i.dias == null ? 1 : i.dias;
            estoque.movimentar(i.estoqueItemId, -(horarios.size() * dias), "Entregue para " + nome);
            for (int d = 0; d < Math.min(dias, 60); d++) {
                for (String h : horarios) {
                    LocalDateTime quando = LocalDate.now().plusDays(d).atTime(LocalTime.parse(h));
                    if (quando.isBefore(agora.minusHours(1))) {
                        continue;
                    }
                    Dose dose = new Dose();
                    dose.pacienteId = a.pacienteId;
                    dose.remedio = i.remedio;
                    dose.quantidade = i.quantidade;
                    dose.horario = quando;
                    doses.save(dose);
                }
            }
            i.entregueEm = agora;
            i.entreguePor = Contexto.assinatura();
            itens.save(i);
        }
        a.status = StatusAtendimento.ALTA;
        a.saida = agora;
        atendimentos.save(a);
        auditoria.registrar("Entregou os remédios de " + nome + " e mandou os horários para o app");
        return prontuario.detalhe(a);
    }

    /** "08:00, 20:00" vira ["08:00", "20:00"]. Horários mal escritos são ignorados. */
    static List<String> horarios(String texto) {
        if (texto == null) {
            return List.of();
        }
        return Arrays.stream(texto.split("[,;\\s]+")).map(String::trim)
                .map(h -> h.matches("\\d{1,2}") ? h + ":00" : h)
                .map(h -> h.matches("\\d:\\d{2}") ? "0" + h : h)
                .filter(h -> h.matches("([01]\\d|2[0-3]):[0-5]\\d")).toList();
    }
}
