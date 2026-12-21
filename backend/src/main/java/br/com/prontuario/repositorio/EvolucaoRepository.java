package br.com.prontuario.repositorio;

import br.com.prontuario.dominio.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EvolucaoRepository extends JpaRepository<Evolucao, Long> {
    List<Evolucao> findByAtendimentoIdOrderByEmAsc(Long atendimentoId);
}
