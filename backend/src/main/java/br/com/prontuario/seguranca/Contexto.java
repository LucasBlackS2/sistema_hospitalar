package br.com.prontuario.seguranca;

import br.com.prontuario.dominio.Perfil;
import br.com.prontuario.dominio.Usuario;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;

/** Quem está fazendo a requisição agora. Preenchido pelo AutenticacaoInterceptor. */
public final class Contexto {

    private static final ThreadLocal<Usuario> USUARIO = new ThreadLocal<>();
    private static final ThreadLocal<Perfil> PERFIL = new ThreadLocal<>();

    private Contexto() {
    }

    static void definir(Usuario u, Perfil perfil) {
        USUARIO.set(u);
        PERFIL.set(perfil);
    }

    static void limpar() {
        USUARIO.remove();
        PERFIL.remove();
    }

    public static Usuario usuario() {
        Usuario u = USUARIO.get();
        if (u == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Faça login");
        }
        return u;
    }

    /** O setor da tela: o do usuário, ou o que o master escolheu em "Ver como". */
    public static Perfil perfil() {
        usuario();
        return PERFIL.get();
    }

    public static boolean master() {
        return usuario().perfil == Perfil.MASTER;
    }

    /** Barra quem não é de um dos setores. O master passa sempre. */
    public static Usuario exigir(Perfil... perfis) {
        Usuario u = usuario();
        if (u.perfil == Perfil.MASTER || Arrays.asList(perfis).contains(u.perfil)) {
            return u;
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Seu setor não tem acesso a isso");
    }

    /** Assinatura que vai em tudo o que é registrado. O master assina como suporte. */
    public static String assinatura() {
        Usuario u = usuario();
        return u.perfil == Perfil.MASTER ? "Suporte master" : u.assinatura();
    }
}
