package br.com.prontuario.repositorio;

import br.com.prontuario.dominio.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    java.util.Optional<Usuario> findByLoginIgnoreCase(String login);
    boolean existsByPerfil(Perfil perfil);
    java.util.List<Usuario> findByPerfilNot(Perfil perfil);
}
