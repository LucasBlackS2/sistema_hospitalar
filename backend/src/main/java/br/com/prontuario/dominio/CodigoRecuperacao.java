package br.com.prontuario.dominio;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Código de 6 números para quem esqueceu a senha. Vale 15 minutos e uma vez só. */
@Entity
public class CodigoRecuperacao {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public Long usuarioId;
    public String codigo;
    public LocalDateTime expiraEm;
    public boolean usado;
}
