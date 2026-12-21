package br.com.prontuario.dominio;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Anotação no prontuário, sempre assinada com nome, registro, data e hora. */
@Entity
public class Evolucao {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public Long atendimentoId;
    @Column(length = 4000, nullable = false)
    public String texto;
    public String assinatura;
    public LocalDateTime em;
}
