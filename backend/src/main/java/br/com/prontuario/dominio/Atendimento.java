package br.com.prontuario.dominio;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Uma passagem do paciente pelo hospital, da chegada à alta. */
@Entity
public class Atendimento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false)
    public Long pacienteId;
    @Column(nullable = false)
    public LocalDateTime chegada;
    public LocalDateTime saida;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    public StatusAtendimento status = StatusAtendimento.TRIAGEM;

    // Triagem
    public String pressao;
    public String glicemia;
    public String temperatura;
    @Column(length = 1000)
    public String queixa;
    @Enumerated(EnumType.STRING)
    public Risco risco;
    public String triagemPor;
    public LocalDateTime triagemEm;

    public Long leitoId;
}
