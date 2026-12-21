package br.com.prontuario.web;

import br.com.prontuario.dominio.Perfil;
import br.com.prontuario.dominio.Sessao;
import br.com.prontuario.dominio.Usuario;
import br.com.prontuario.repositorio.SessaoRepository;
import br.com.prontuario.repositorio.UsuarioRepository;
import br.com.prontuario.seguranca.Contexto;
import br.com.prontuario.servico.AuditoriaService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

/** Dados de quem está logado, sair, trocar senha e o "Ver como" do master. */
@RestController
@RequestMapping("/api/conta")
public class ContaController {

    public record TrocarSenha(String atual, String nova) {
    }

    public record VerComo(Perfil perfil) {
    }

    private final UsuarioRepository usuarios;
    private final SessaoRepository sessoes;
    private final PasswordEncoder encoder;
    private final AuditoriaService auditoria;

    public ContaController(UsuarioRepository usuarios, SessaoRepository sessoes, PasswordEncoder encoder,
                           AuditoriaService auditoria) {
        this.usuarios = usuarios;
        this.sessoes = sessoes;
        this.encoder = encoder;
        this.auditoria = auditoria;
    }

    static Map<String, Object> resumo(Usuario u, Perfil perfil) {
        return Mapa.de("id", u.id, "login", u.login, "nome", u.nome, "registro", u.registro,
                "perfil", u.perfil, "vendoComo", perfil, "master", u.perfil == Perfil.MASTER, "pacienteId", u.pacienteId);
    }

    @GetMapping("/eu")
    public Map<String, Object> eu() {
        return resumo(Contexto.usuario(), Contexto.perfil());
    }

    @PostMapping("/sair")
    public void sair(@RequestHeader("Authorization") String cab) {
        auditoria.registrar("Saiu do sistema");
        sessoes.deleteById(cab.substring(7).trim());
    }

    @PostMapping("/trocar-senha")
    public Map<String, Object> trocarSenha(@RequestBody TrocarSenha d) {
        Usuario u = Contexto.usuario();
        if (d.atual() == null || !encoder.matches(d.atual(), u.senhaHash)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Senha atual errada");
        }
        AuthController.exigirSenha(d.nova());
        u.senhaHash = encoder.encode(d.nova());
        usuarios.save(u);
        auditoria.registrar("Trocou a própria senha");
        return Mapa.de("mensagem", "Senha trocada");
    }

    /** Só o master: entra na tela de outro setor para dar suporte. */
    @PostMapping("/ver-como")
    public Map<String, Object> verComo(@RequestHeader("Authorization") String cab, @RequestBody VerComo d) {
        Usuario u = Contexto.usuario();
        if (u.perfil != Perfil.MASTER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Só o master pode fazer isso");
        }
        Sessao s = sessoes.findById(cab.substring(7).trim()).orElseThrow();
        s.vendoComo = d.perfil() == Perfil.MASTER ? null : d.perfil();
        sessoes.save(s);
        auditoria.registrar("Abriu a tela de " + (d.perfil() == null ? "MASTER" : d.perfil().name()) + " para dar suporte");
        return resumo(u, s.vendoComo != null ? s.vendoComo : Perfil.MASTER);
    }
}
