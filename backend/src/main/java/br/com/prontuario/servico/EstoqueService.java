package br.com.prontuario.servico;

import br.com.prontuario.dominio.EstoqueItem;
import br.com.prontuario.dominio.MovimentoEstoque;
import br.com.prontuario.repositorio.EstoqueItemRepository;
import br.com.prontuario.repositorio.MovimentoEstoqueRepository;
import br.com.prontuario.seguranca.Contexto;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class EstoqueService {

    private final EstoqueItemRepository itens;
    private final MovimentoEstoqueRepository movimentos;

    public EstoqueService(EstoqueItemRepository itens, MovimentoEstoqueRepository movimentos) {
        this.itens = itens;
        this.movimentos = movimentos;
    }

    /** Acha o item do estoque pelo começo do nome do remédio ("Losartana 50 mg" acha "Losartana"). */
    public Long acharPorRemedio(String remedio) {
        String r = Alergias.normal(remedio);
        return itens.findAll().stream()
                .filter(i -> r.startsWith(Alergias.normal(i.nome).split(" ")[0]))
                .map(i -> i.id).findFirst().orElse(null);
    }

    public void movimentar(Long itemId, int quantidade, String motivo) {
        if (itemId == null || quantidade == 0) {
            return;
        }
        EstoqueItem i = itens.findById(itemId).orElse(null);
        if (i == null) {
            return;
        }
        i.quantidade = Math.max(0, i.quantidade + quantidade);
        itens.save(i);
        MovimentoEstoque m = new MovimentoEstoque();
        m.estoqueItemId = i.id;
        m.item = i.nome;
        m.quantidade = quantidade;
        m.motivo = motivo;
        m.por = Contexto.assinatura();
        m.em = LocalDateTime.now();
        movimentos.save(m);
    }
}
