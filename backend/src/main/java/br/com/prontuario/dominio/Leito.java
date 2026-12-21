package br.com.prontuario.dominio;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
public class Leito {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String setor;
    public String numero;
}
