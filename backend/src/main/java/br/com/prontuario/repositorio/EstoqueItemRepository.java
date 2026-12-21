package br.com.prontuario.repositorio;

import br.com.prontuario.dominio.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EstoqueItemRepository extends JpaRepository<EstoqueItem, Long> {
    List<EstoqueItem> findAllByOrderByNomeAsc();
}
