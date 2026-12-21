package br.com.prontuario.web;

import br.com.prontuario.dominio.Auditoria;
import br.com.prontuario.dominio.Perfil;
import br.com.prontuario.dominio.Usuario;
import br.com.prontuario.repositorio.AuditoriaRepository;
import br.com.prontuario.repositorio.UsuarioRepository;
import br.com.prontuario.seguranca.Contexto;
import br.com.prontuario.servico.AuditoriaService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

/** Só o master: usuários, zerar senha e o registro de tudo o que aconteceu. */
@RestController
@RequestMapping("/api/supervisao")
public class SupervisaoController {

    private final UsuarioRepository usuarios;
    private final AuditoriaRepository auditorias;
    private final PasswordEncoder encoder;
    private final AuditoriaService auditoria;

    public SupervisaoController(UsuarioRepository usuarios, AuditoriaRepository auditorias, PasswordEncoder encoder,
                                AuditoriaService auditoria) {
        this.usuarios = usuarios;
        this.auditorias = auditorias;
        this.encoder = encoder;
        this.auditoria = auditoria;
    }

    private void exigirMaster() {
        if (!Contexto.master()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Só o master pode ver isso");
        }
    }

    @GetMapping("/usuarios")
    public List<Usuario> usuarios() {
        exigirMaster();
        return usuarios.findByPerfilNot(Perfil.MASTER);
    }

    @PostMapping("/usuarios/{id}/zerar-senha")
    public Map<String, Object> zerar(@PathVariable Long id) {
        exigirMaster();
        Usuario u = usuarios.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        u.senhaHash = encoder.encode("1234");
        usuarios.save(u);
        auditoria.registrar("Zerou a senha de " + u.login);
        return Mapa.de("mensagem", "Senha de " + u.login + " agora é 1234");
    }

    @GetMapping("/auditoria")
    public List<Auditoria> registro() {
        exigirMaster();
        return auditorias.findTop100ByOrderByEmDesc();
    }
}
