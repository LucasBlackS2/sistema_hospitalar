package br.com.prontuario.dominio;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Token de login. Fica no banco para poder sair e expirar. */
@Entity
public class Sessao {
    @Id
    public String token;
    @Column(nullable = false)
    public Long usuarioId;
    /** Quando o master entra "vendo como" outro setor. */
    @Enumerated(EnumType.STRING)
    public Perfil vendoComo;
    @Column(nullable = false)
    public LocalDateTime expiraEm;
}
