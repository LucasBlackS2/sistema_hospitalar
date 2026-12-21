package br.com.prontuario.dominio;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Dose para o paciente tomar em casa. Ele marca no app; a família vê. */
@Entity
public class Dose {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public Long pacienteId;
    public String remedio;
    public String quantidade;
    @Column(nullable = false)
    public LocalDateTime horario;
    /** null = ainda não marcou; true = tomou; false = não tomou. */
    public Boolean tomou;
    public LocalDateTime marcadoEm;
}
