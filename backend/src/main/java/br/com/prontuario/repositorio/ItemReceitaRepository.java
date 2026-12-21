package br.com.prontuario.repositorio;

import br.com.prontuario.dominio.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemReceitaRepository extends JpaRepository<ItemReceita, Long> {
    List<ItemReceita> findByAtendimentoIdOrderByIdAsc(Long atendimentoId);
    List<ItemReceita> findByEntregueEmIsNullAndAtendimentoIdIn(java.util.Collection<Long> ids);
}
