package br.com.prontuario.repositorio;

import br.com.prontuario.dominio.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CodigoRecuperacaoRepository extends JpaRepository<CodigoRecuperacao, Long> {
    java.util.Optional<CodigoRecuperacao> findFirstByUsuarioIdAndUsadoFalseOrderByIdDesc(Long usuarioId);
}
