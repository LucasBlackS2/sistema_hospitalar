package br.com.prontuario.web;

import br.com.prontuario.dominio.*;
import br.com.prontuario.repositorio.CodigoRecuperacaoRepository;
import br.com.prontuario.repositorio.SessaoRepository;
import br.com.prontuario.repositorio.UsuarioRepository;
import br.com.prontuario.servico.AuditoriaService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/** Primeiro acesso (cria o master), login e recuperação de senha. Não precisa estar logado. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    public record PrimeiroAcesso(String login, String nome, String senha, String telefone) {
    }

    public record Login(String login, String senha) {
    }

    public record Esqueci(String login, String telefone) {
    }

    public record Redefinir(String login, String codigo, String novaSenha) {
    }

    private static final SecureRandom ALEATORIO = new SecureRandom();

    private final UsuarioRepository usuarios;
    private final SessaoRepository sessoes;
    private final CodigoRecuperacaoRepository codigos;
    private final PasswordEncoder encoder;
    private final AuditoriaService auditoria;

    public AuthController(UsuarioRepository usuarios, SessaoRepository sessoes, CodigoRecuperacaoRepository codigos,
                          PasswordEncoder encoder, AuditoriaService auditoria) {
        this.usuarios = usuarios;
        this.sessoes = sessoes;
        this.codigos = codigos;
        this.encoder = encoder;
        this.auditoria = auditoria;
    }

    @GetMapping("/estado")
    public Map<String, Object> estado() {
        return Mapa.de("precisaCriarMaster", !usuarios.existsByPerfil(Perfil.MASTER));
    }

    @PostMapping("/primeiro-acesso")
    @Transactional
    public Map<String, Object> primeiroAcesso(@RequestBody PrimeiroAcesso d) {
        if (usuarios.existsByPerfil(Perfil.MASTER)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O acesso master já foi criado");
        }
        exigirSenha(d.senha());
        if (vazio(d.login()) || vazio(d.telefone())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe login e telefone");
        }
        if (usuarios.findByLoginIgnoreCase(d.login().trim()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Este login já existe");
        }
        Usuario u = new Usuario();
        u.login = d.login().trim().toLowerCase();
        u.nome = vazio(d.nome()) ? "Suporte" : d.nome().trim();
        u.perfil = Perfil.MASTER;
        u.telefone = d.telefone().trim();
        u.senhaHash = encoder.encode(d.senha());
        usuarios.save(u);
        auditoria.registrar("Sistema", "Acesso master criado");
        return Mapa.de("mensagem", "Acesso master criado. Agora entre com ele.");
    }

    @PostMapping("/login")
    @Transactional
    public Map<String, Object> login(@RequestBody Login d) {
        Usuario u = vazio(d.login()) ? null : usuarios.findByLoginIgnoreCase(d.login().trim()).orElse(null);
        if (u == null || d.senha() == null || !encoder.matches(d.senha(), u.senhaHash)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login ou senha errados");
        }
        Sessao s = new Sessao();
        s.token = UUID.randomUUID() + "-" + UUID.randomUUID();
        s.usuarioId = u.id;
        s.expiraEm = LocalDateTime.now().plusHours(12);
        sessoes.save(s);
        u.ultimoAcesso = LocalDateTime.now();
        usuarios.save(u);
        auditoria.registrar(u.perfil == Perfil.MASTER ? "Master" : u.nome, "Entrou no sistema");
        return Mapa.de("token", s.token, "usuario", ContaController.resumo(u, u.perfil));
    }

    /** Gera um código de 6 números. Num sistema real ele vai por SMS; aqui volta na resposta para a demonstração. */
    @PostMapping("/esqueci")
    @Transactional
    public Map<String, Object> esqueci(@RequestBody Esqueci d) {
        Usuario u = vazio(d.login()) ? null : usuarios.findByLoginIgnoreCase(d.login().trim()).orElse(null);
        if (u == null || u.telefone == null || !numeros(u.telefone).equals(numeros(d.telefone()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Login ou telefone não conferem. Peça ajuda ao suporte.");
        }
        CodigoRecuperacao c = new CodigoRecuperacao();
        c.usuarioId = u.id;
        c.codigo = String.valueOf(100000 + ALEATORIO.nextInt(900000));
        c.expiraEm = LocalDateTime.now().plusMinutes(15);
        codigos.save(c);
        return Mapa.de("mensagem", "Código enviado para o telefone cadastrado.", "codigoDemonstracao", c.codigo);
    }

    @PostMapping("/redefinir")
    @Transactional
    public Map<String, Object> redefinir(@RequestBody Redefinir d) {
        exigirSenha(d.novaSenha());
        Usuario u = vazio(d.login()) ? null : usuarios.findByLoginIgnoreCase(d.login().trim()).orElse(null);
        CodigoRecuperacao c = u == null ? null : codigos.findFirstByUsuarioIdAndUsadoFalseOrderByIdDesc(u.id).orElse(null);
        if (c == null || c.expiraEm.isBefore(LocalDateTime.now()) || !c.codigo.equals(d.codigo() == null ? "" : d.codigo().trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Código errado ou vencido");
        }
        c.usado = true;
        codigos.save(c);
        u.senhaHash = encoder.encode(d.novaSenha());
        usuarios.save(u);
        auditoria.registrar(u.nome, "Recuperou a senha pelo código");
        return Mapa.de("mensagem", "Senha trocada. Entre com a nova senha.");
    }

    static void exigirSenha(String senha) {
        if (senha == null || senha.length() < 4) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A senha precisa ter pelo menos 4 caracteres");
        }
    }

    private static boolean vazio(String s) {
        return s == null || s.isBlank();
    }

    private static String numeros(String s) {
        return s == null ? "" : s.replaceAll("\\D", "");
    }
}
