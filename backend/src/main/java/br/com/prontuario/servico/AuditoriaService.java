package br.com.prontuario.servico;

import br.com.prontuario.dominio.Auditoria;
import br.com.prontuario.dominio.Perfil;
import br.com.prontuario.repositorio.AuditoriaRepository;
import br.com.prontuario.seguranca.Contexto;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/** Guarda o que cada pessoa fez. Só o master lê. */
@Service
public class AuditoriaService {

    private final AuditoriaRepository auditoria;

    public AuditoriaService(AuditoriaRepository auditoria) {
        this.auditoria = auditoria;
    }

    public void registrar(String acao) {
        var u = Contexto.usuario();
        registrar(u.perfil == Perfil.MASTER ? "Master" : u.nome, acao);
    }

    public void registrar(String por, String acao) {
        Auditoria a = new Auditoria();
        a.por = por;
        a.acao = acao;
        a.em = LocalDateTime.now();
        auditoria.save(a);
    }
}
