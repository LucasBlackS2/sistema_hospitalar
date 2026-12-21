package br.com.prontuario.dominio;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Um remédio da receita: para tomar em casa ou para aplicar agora no hospital. */
@Entity
public class ItemReceita {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public Long atendimentoId;
    @Column(nullable = false)
    public String remedio;
    public String quantidade;
    /** "08:00, 20:00". */
    public String horarios;
    public Integer dias;
    public boolean aplicarAgora;
    public Long estoqueItemId;
    public String assinatura;
    public LocalDateTime em;
    public LocalDateTime aplicadoEm;
    public String aplicadoPor;
    public LocalDateTime entregueEm;
    public String entreguePor;
}
