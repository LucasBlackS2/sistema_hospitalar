package br.com.prontuario.repositorio;

import br.com.prontuario.dominio.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AtendimentoRepository extends JpaRepository<Atendimento, Long> {
    List<Atendimento> findByStatusOrderByChegadaAsc(StatusAtendimento status);
    List<Atendimento> findByStatusNot(StatusAtendimento status);
    List<Atendimento> findByPacienteIdOrderByChegadaDesc(Long pacienteId);
    List<Atendimento> findByChegadaAfter(java.time.LocalDateTime inicio);
    java.util.Optional<Atendimento> findFirstByLeitoIdAndStatus(Long leitoId, StatusAtendimento status);
}
