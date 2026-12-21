package br.com.prontuario.web;

import br.com.prontuario.dominio.*;
import br.com.prontuario.repositorio.AtendimentoRepository;
import br.com.prontuario.repositorio.EstoqueItemRepository;
import br.com.prontuario.repositorio.LeitoRepository;
import br.com.prontuario.seguranca.Contexto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/gestao")
public class GestaoController {

    private final AtendimentoRepository atendimentos;
    private final LeitoRepository leitos;
    private final EstoqueItemRepository estoque;

    public GestaoController(AtendimentoRepository atendimentos, LeitoRepository leitos, EstoqueItemRepository estoque) {
        this.atendimentos = atendimentos;
        this.leitos = leitos;
        this.estoque = estoque;
    }

    @GetMapping("/painel")
    public Map<String, Object> painel() {
        Contexto.exigir(Perfil.GESTAO);
        var hoje = atendimentos.findByChegadaAfter(LocalDate.now().atStartOfDay());
        var abertos = atendimentos.findByStatusNot(StatusAtendimento.ALTA);
        double esperaMedia = atendimentos.findAll().stream().filter(a -> a.triagemEm != null)
                .mapToLong(a -> Duration.between(a.chegada, a.triagemEm).toMinutes()).average().orElse(0);
        Map<String, Long> porRisco = new LinkedHashMap<>();
        for (Risco r : Risco.values()) {
            porRisco.put(r.name(), abertos.stream().filter(a -> a.risco == r).count());
        }
        long ocupados = abertos.stream().filter(a -> a.status == StatusAtendimento.INTERNADO).count();
        var faltando = estoque.findAllByOrderByNomeAsc().stream().filter(i -> i.quantidade < i.minimo).toList();
        return Mapa.de("atendimentosHoje", hoje.size(), "noHospital", abertos.size(),
                "esperaMediaMinutos", Math.round(esperaMedia), "leitosOcupados", ocupados,
                "leitosTotal", leitos.count(), "porRisco", porRisco, "estoqueFaltando", faltando);
    }
}
