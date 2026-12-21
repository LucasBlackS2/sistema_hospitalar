package br.com.prontuario.repositorio;

import br.com.prontuario.dominio.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AtestadoRepository extends JpaRepository<Atestado, Long> {
    List<Atestado> findByAtendimentoIdOrderByIdAsc(Long atendimentoId);
    java.util.Optional<Atestado> findByCodigoIgnoreCase(String codigo);
}
