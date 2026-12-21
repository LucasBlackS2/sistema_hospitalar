package br.com.prontuario.dominio;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
public class MovimentoEstoque {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public Long estoqueItemId;
    public String item;
    /** Positivo = entrada, negativo = saída. */
    public int quantidade;
    public String motivo;
    public String por;
    public LocalDateTime em;
}
