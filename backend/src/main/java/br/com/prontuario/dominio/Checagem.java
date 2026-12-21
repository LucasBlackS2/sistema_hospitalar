package br.com.prontuario.dominio;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** A enfermagem marcando se aplicou a dose daquele horário. */
@Entity
public class Checagem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public Long prescricaoId;
    public LocalDate dia;
    public String horario;
    public boolean aplicado;
    public String por;
    public LocalDateTime em;
}
