package br.com.prontuario.web;

import br.com.prontuario.dominio.Atestado;
import br.com.prontuario.repositorio.AtestadoRepository;
import br.com.prontuario.servico.ProntuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/** Qualquer empresa confere se um atestado é verdadeiro pelo código. Não mostra nada de saúde. */
@RestController
@RequestMapping("/api/publico")
public class PublicoController {

    private final AtestadoRepository atestados;
    private final ProntuarioService prontuario;

    public PublicoController(AtestadoRepository atestados, ProntuarioService prontuario) {
        this.atestados = atestados;
        this.prontuario = prontuario;
    }

    @GetMapping("/atestados/{codigo}")
    public Map<String, Object> conferir(@PathVariable String codigo) {
        Atestado x = atestados.findByCodigoIgnoreCase(codigo.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Atestado não encontrado"));
        var a = prontuario.atendimento(x.atendimentoId);
        String nome = prontuario.paciente(a.pacienteId).nome;
        String iniciais = Arrays.stream(nome.split("\\s+")).filter(s -> !s.isEmpty())
                .map(s -> s.substring(0, 1).toUpperCase() + ".").collect(Collectors.joining(" "));
        return Mapa.de("valido", true, "codigo", x.codigo, "paciente", iniciais, "entradaEm", x.entradaEm,
                "emitidoEm", x.emitidoEm, "dias", x.dias, "medico", x.assinatura);
    }
}
