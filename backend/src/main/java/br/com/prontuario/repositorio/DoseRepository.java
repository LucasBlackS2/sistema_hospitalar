package br.com.prontuario.repositorio;

import br.com.prontuario.dominio.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DoseRepository extends JpaRepository<Dose, Long> {
    List<Dose> findByPacienteIdAndHorarioBetweenOrderByHorarioAsc(Long pacienteId, java.time.LocalDateTime de, java.time.LocalDateTime ate);
}
