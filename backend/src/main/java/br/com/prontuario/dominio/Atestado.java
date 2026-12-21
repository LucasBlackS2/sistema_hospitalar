package br.com.prontuario.dominio;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** As datas são gravadas pelo servidor e nunca mudam. A 2ª via repete as mesmas datas. */
@Entity
public class Atestado {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public Long atendimentoId;
    @Column(nullable = false, unique = true, updatable = false)
    public String codigo;
    @Column(updatable = false)
    public int dias;
    @Column(updatable = false)
    public String cid;
    @Column(nullable = false, updatable = false)
    public LocalDateTime entradaEm;
    @Column(nullable = false, updatable = false)
    public LocalDateTime emitidoEm;
    @Column(updatable = false)
    public String assinatura;
    public int vias = 1;
}
