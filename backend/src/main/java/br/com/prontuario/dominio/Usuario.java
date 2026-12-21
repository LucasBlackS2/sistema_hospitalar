package br.com.prontuario.dominio;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Login do sistema. O usuário master não aparece para os outros e vê tudo. */
@Entity
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false, unique = true)
    public String login;
    @Column(nullable = false)
    public String nome;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    public Perfil perfil;
    /** CRM, COREN ou CRF. Vai junto da assinatura em tudo o que a pessoa registra. */
    public String registro;
    public String telefone;
    @com.fasterxml.jackson.annotation.JsonIgnore @Column(nullable = false)
    public String senhaHash;
    /** Para pacientes e familiares: de qual paciente é o app. */
    public Long pacienteId;
    public LocalDateTime ultimoAcesso;

    public String assinatura() {
        return registro == null || registro.isBlank() ? nome : nome + " · " + registro;
    }
}
