package br.com.prontuario.dominio;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Remédio do paciente internado, com os horários do dia. */
@Entity
public class PrescricaoInternacao {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public Long atendimentoId;
    public String remedio;
    public String via;
    public String horarios;
    public Long estoqueItemId;
    public String assinatura;
    public LocalDateTime em;
}
