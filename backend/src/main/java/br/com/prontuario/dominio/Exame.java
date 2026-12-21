package br.com.prontuario.dominio;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
public class Exame {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public Long atendimentoId;
    @Column(nullable = false)
    public String nome;
    public String pedidoPor;
    public LocalDateTime pedidoEm;
    @Column(length = 2000)
    public String resultado;
    public String resultadoPor;
    public LocalDateTime resultadoEm;
}
