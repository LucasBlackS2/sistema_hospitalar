package br.com.prontuario.dominio;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Tudo o que acontece no sistema. Só o master vê. */
@Entity
public class Auditoria {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String por;
    @Column(length = 1000)
    public String acao;
    public LocalDateTime em;
}
