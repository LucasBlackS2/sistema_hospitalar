package br.com.prontuario.repositorio;

import br.com.prontuario.dominio.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChecagemRepository extends JpaRepository<Checagem, Long> {
    List<Checagem> findByPrescricaoIdInAndDia(java.util.Collection<Long> ids, java.time.LocalDate dia);
    boolean existsByPrescricaoIdAndDiaAndHorario(Long prescricaoId, java.time.LocalDate dia, String horario);
}
