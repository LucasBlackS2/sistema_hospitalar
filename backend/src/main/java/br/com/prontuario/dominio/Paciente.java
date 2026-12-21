package br.com.prontuario.dominio;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
public class Paciente {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false)
    public String nome;
    public LocalDate nascimento;
    public String cpf;
    public String cartaoSus;
    public String telefone;
    public String familiar;
    public String telefoneFamiliar;
    /** Separadas por vírgula, em minúsculas: "dipirona, penicilina". */
    @Column(length = 1000)
    public String alergias = "";
    public String doencasCronicas;
    public String cirurgias;
    public String controlados;
}
