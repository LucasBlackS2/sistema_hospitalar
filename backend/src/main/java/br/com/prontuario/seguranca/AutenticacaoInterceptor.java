package br.com.prontuario.seguranca;

import br.com.prontuario.dominio.Sessao;
import br.com.prontuario.dominio.Usuario;
import br.com.prontuario.repositorio.SessaoRepository;
import br.com.prontuario.repositorio.UsuarioRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.LocalDateTime;

/** Lê o "Authorization: Bearer <token>" e descobre quem é o usuário. */
@Component
public class AutenticacaoInterceptor implements HandlerInterceptor {

    private final SessaoRepository sessoes;
    private final UsuarioRepository usuarios;

    public AutenticacaoInterceptor(SessaoRepository sessoes, UsuarioRepository usuarios) {
        this.sessoes = sessoes;
        this.usuarios = usuarios;
    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            return true;
        }
        String cab = req.getHeader("Authorization");
        if (cab == null || !cab.startsWith("Bearer ")) {
            resp.setStatus(401);
            return false;
        }
        Sessao s = sessoes.findById(cab.substring(7).trim()).orElse(null);
        if (s == null || s.expiraEm.isBefore(LocalDateTime.now())) {
            resp.setStatus(401);
            return false;
        }
        Usuario u = usuarios.findById(s.usuarioId).orElse(null);
        if (u == null) {
            resp.setStatus(401);
            return false;
        }
        Contexto.definir(u, s.vendoComo != null ? s.vendoComo : u.perfil);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest req, HttpServletResponse resp, Object handler, Exception ex) {
        Contexto.limpar();
    }
}
