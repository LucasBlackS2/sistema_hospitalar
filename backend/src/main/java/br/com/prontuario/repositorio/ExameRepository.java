package br.com.prontuario.repositorio;

import br.com.prontuario.dominio.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExameRepository extends JpaRepository<Exame, Long> {
    List<Exame> findByAtendimentoIdOrderByIdAsc(Long atendimentoId);
    List<Exame> findByResultadoEmIsNullOrderByPedidoEmAsc();
    List<Exame> findTop20ByResultadoEmIsNotNullOrderByResultadoEmDesc();
}
