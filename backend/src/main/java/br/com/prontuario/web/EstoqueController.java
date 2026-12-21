package br.com.prontuario.web;

import br.com.prontuario.dominio.EstoqueItem;
import br.com.prontuario.dominio.MovimentoEstoque;
import br.com.prontuario.dominio.Perfil;
import br.com.prontuario.repositorio.EstoqueItemRepository;
import br.com.prontuario.repositorio.MovimentoEstoqueRepository;
import br.com.prontuario.seguranca.Contexto;
import br.com.prontuario.servico.AuditoriaService;
import br.com.prontuario.servico.EstoqueService;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/estoque")
public class EstoqueController {

    public record Entrada(Long itemId, Integer quantidade, String lote, LocalDate validade) {
    }

    private final EstoqueItemRepository itens;
    private final MovimentoEstoqueRepository movimentos;
    private final EstoqueService estoque;
    private final AuditoriaService auditoria;

    public EstoqueController(EstoqueItemRepository itens, MovimentoEstoqueRepository movimentos,
                             EstoqueService estoque, AuditoriaService auditoria) {
        this.itens = itens;
        this.movimentos = movimentos;
        this.estoque = estoque;
        this.auditoria = auditoria;
    }

    @GetMapping("/itens")
    public List<EstoqueItem> itens() {
        Contexto.exigir(Perfil.FARMACIA, Perfil.GESTAO, Perfil.MEDICO);
        return itens.findAllByOrderByNomeAsc();
    }

    @GetMapping("/movimentos")
    public List<MovimentoEstoque> movimentos() {
        Contexto.exigir(Perfil.FARMACIA, Perfil.GESTAO);
        return movimentos.findTop30ByOrderByEmDesc();
    }

    @PostMapping("/entrada")
    @Transactional
    public EstoqueItem entrada(@RequestBody Entrada e) {
        Contexto.exigir(Perfil.FARMACIA);
        if (e.itemId() == null || e.quantidade() == null || e.quantidade() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Escolha o item e a quantidade");
        }
        EstoqueItem i = itens.findById(e.itemId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (e.lote() != null && !e.lote().isBlank()) {
            i.lote = e.lote().trim();
        }
        if (e.validade() != null) {
            i.validade = e.validade();
        }
        itens.save(i);
        estoque.movimentar(i.id, e.quantidade(), "Entrada de estoque");
        auditoria.registrar("Deu entrada de " + e.quantidade() + " em " + i.nome);
        return itens.findById(i.id).orElseThrow();
    }
}
