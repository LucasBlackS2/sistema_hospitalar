package br.com.prontuario.web;

import br.com.prontuario.dominio.*;
import br.com.prontuario.repositorio.*;
import br.com.prontuario.seguranca.Contexto;
import br.com.prontuario.servico.Alergias;
import br.com.prontuario.servico.AuditoriaService;
import br.com.prontuario.servico.EstoqueService;
import br.com.prontuario.servico.ProntuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** Triagem e consultório: tudo o que acontece dentro de um atendimento. */
@RestController
@RequestMapping("/api/atendimentos")
public class AtendimentoController {

    public record Triagem(String pressao, String glicemia, String temperatura, String queixa, Risco risco,
                          String alergias, String doencasCronicas, String cirurgias, String controlados) {
    }

    public record Texto(String texto) {
    }

    public record ItemNovo(String remedio, String quantidade, String horarios, Integer dias, boolean aplicarAgora) {
    }

    public record Receita(List<ItemNovo> itens) {
    }

    public record NovoExame(String nome) {
    }

    public record NovoAtestado(Integer dias, String cid) {
    }

    private static final SecureRandom ALEATORIO = new SecureRandom();

    private final AtendimentoRepository atendimentos;
    private final PacienteRepository pacientes;
    private final EvolucaoRepository evolucoes;
    private final ItemReceitaRepository itens;
    private final ExameRepository exames;
    private final AtestadoRepository atestados;
    private final LeitoRepository leitos;
    private final ProntuarioService prontuario;
    private final EstoqueService estoque;
    private final AuditoriaService auditoria;

    public AtendimentoController(AtendimentoRepository atendimentos, PacienteRepository pacientes,
                                 EvolucaoRepository evolucoes, ItemReceitaRepository itens, ExameRepository exames,
                                 AtestadoRepository atestados, LeitoRepository leitos, ProntuarioService prontuario,
                                 EstoqueService estoque, AuditoriaService auditoria) {
        this.atendimentos = atendimentos;
        this.pacientes = pacientes;
        this.evolucoes = evolucoes;
        this.itens = itens;
        this.exames = exames;
        this.atestados = atestados;
        this.leitos = leitos;
        this.prontuario = prontuario;
        this.estoque = estoque;
        this.auditoria = auditoria;
    }

    /** Filas: TRIAGEM pela ordem de chegada; MEDICO pela cor de risco e depois pela chegada. */
    @GetMapping
    public List<Map<String, Object>> fila(@RequestParam StatusAtendimento status) {
        Contexto.exigir(Perfil.RECEPCAO, Perfil.ENFERMAGEM, Perfil.MEDICO, Perfil.FARMACIA);
        var lista = atendimentos.findByStatusOrderByChegadaAsc(status);
        if (status == StatusAtendimento.MEDICO) {
            lista = lista.stream().sorted(Comparator
                    .comparing((Atendimento a) -> a.risco == null ? 99 : a.risco.ordinal())
                    .thenComparing(a -> a.chegada)).toList();
        }
        return lista.stream().map(prontuario::resumo).toList();
    }

    @GetMapping("/{id}")
    public Map<String, Object> ver(@PathVariable Long id) {
        Contexto.exigir(Perfil.ENFERMAGEM, Perfil.MEDICO, Perfil.FARMACIA);
        return prontuario.detalhe(prontuario.atendimento(id));
    }

    @PostMapping("/{id}/triagem")
    @Transactional
    public Map<String, Object> triagem(@PathVariable Long id, @RequestBody Triagem t) {
        Contexto.exigir(Perfil.ENFERMAGEM);
        Atendimento a = prontuario.atendimento(id);
        if (a.status != StatusAtendimento.TRIAGEM) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Este paciente já passou pela triagem");
        }
        if (blank(t.pressao()) || blank(t.queixa()) || t.risco() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Preencha pressão, queixa e a cor de risco");
        }
        Paciente p = prontuario.paciente(a.pacienteId);
        p.alergias = t.alergias() == null ? "" : t.alergias().toLowerCase();
        p.doencasCronicas = t.doencasCronicas();
        p.cirurgias = t.cirurgias();
        p.controlados = t.controlados();
        pacientes.save(p);
        a.pressao = t.pressao();
        a.glicemia = t.glicemia();
        a.temperatura = t.temperatura();
        a.queixa = t.queixa();
        a.risco = t.risco();
        a.triagemPor = Contexto.assinatura();
        a.triagemEm = LocalDateTime.now();
        a.status = StatusAtendimento.MEDICO;
        atendimentos.save(a);
        auditoria.registrar("Fez a triagem de " + p.nome + " (" + t.risco() + ")");
        return prontuario.resumo(a);
    }

    @PostMapping("/{id}/evolucoes")
    @Transactional
    public Evolucao evolucao(@PathVariable Long id, @RequestBody Texto t) {
        Contexto.exigir(Perfil.MEDICO, Perfil.ENFERMAGEM);
        Atendimento a = prontuario.atendimento(id);
        if (blank(t.texto())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Escreva a anotação");
        }
        Evolucao e = new Evolucao();
        e.atendimentoId = a.id;
        e.texto = t.texto().trim();
        e.assinatura = Contexto.assinatura();
        e.em = LocalDateTime.now();
        auditoria.registrar("Anotou no prontuário do atendimento " + a.id);
        return evolucoes.save(e);
    }

    /** Assina a receita. Se algum remédio bater com uma alergia, nada é salvo. */
    @PostMapping("/{id}/receita")
    @Transactional
    public Map<String, Object> receita(@PathVariable Long id, @RequestBody Receita r) {
        Contexto.exigir(Perfil.MEDICO);
        Atendimento a = prontuario.atendimento(id);
        Paciente p = prontuario.paciente(a.pacienteId);
        if (r.itens() == null || r.itens().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A receita está vazia");
        }
        for (ItemNovo i : r.itens()) {
            if (blank(i.remedio())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tem um remédio sem nome");
            }
            String alergia = Alergias.conflito(p.alergias, i.remedio());
            if (alergia != null) {
                throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                        "Paciente alérgico a " + alergia + ". Troque o remédio " + i.remedio() + ".");
            }
        }
        LocalDateTime agora = LocalDateTime.now();
        for (ItemNovo i : r.itens()) {
            ItemReceita item = new ItemReceita();
            item.atendimentoId = a.id;
            item.remedio = i.remedio().trim();
            item.quantidade = i.quantidade();
            item.horarios = i.aplicarAgora() ? null : i.horarios();
            item.dias = i.aplicarAgora() ? null : (i.dias() == null || i.dias() < 1 ? 1 : i.dias());
            item.aplicarAgora = i.aplicarAgora();
            item.estoqueItemId = estoque.acharPorRemedio(item.remedio);
            item.assinatura = Contexto.assinatura();
            item.em = agora;
            itens.save(item);
        }
        if (a.status == StatusAtendimento.MEDICO) {
            a.status = StatusAtendimento.FARMACIA;
            atendimentos.save(a);
        }
        auditoria.registrar("Assinou receita de " + p.nome);
        return prontuario.detalhe(a);
    }

    @PostMapping("/{id}/exames")
    @Transactional
    public Exame exame(@PathVariable Long id, @RequestBody NovoExame d) {
        Contexto.exigir(Perfil.MEDICO);
        Atendimento a = prontuario.atendimento(id);
        if (blank(d.nome())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o exame");
        }
        Exame e = new Exame();
        e.atendimentoId = a.id;
        e.nome = d.nome().trim();
        e.pedidoPor = Contexto.assinatura();
        e.pedidoEm = LocalDateTime.now();
        auditoria.registrar("Pediu " + e.nome + " no atendimento " + a.id);
        return exames.save(e);
    }

    /** A data de entrada e a de emissão vêm do servidor. Nada do que a tela mandar muda essas datas. */
    @PostMapping("/{id}/atestados")
    @Transactional
    public Atestado atestado(@PathVariable Long id, @RequestBody NovoAtestado d) {
        Contexto.exigir(Perfil.MEDICO);
        Atendimento a = prontuario.atendimento(id);
        int dias = d.dias() == null ? 1 : d.dias();
        if (dias < 1 || dias > 60) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dias de afastamento entre 1 e 60");
        }
        Atestado x = new Atestado();
        x.atendimentoId = a.id;
        x.codigo = "AT-" + Long.toString(Math.abs(ALEATORIO.nextLong()), 36).toUpperCase().substring(0, 8);
        x.dias = dias;
        x.cid = blank(d.cid()) ? null : d.cid().trim();
        x.entradaEm = a.chegada;
        x.emitidoEm = LocalDateTime.now();
        x.assinatura = Contexto.assinatura();
        auditoria.registrar("Emitiu atestado " + x.codigo);
        return atestados.save(x);
    }

    @PostMapping("/atestados/{atestadoId}/segunda-via")
    @Transactional
    public Atestado segundaVia(@PathVariable Long atestadoId) {
        Contexto.exigir(Perfil.MEDICO, Perfil.RECEPCAO);
        Atestado x = atestados.findById(atestadoId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        x.vias = x.vias + 1;
        auditoria.registrar("Imprimiu a " + x.vias + "ª via do atestado " + x.codigo);
        return atestados.save(x);
    }

    @PostMapping("/{id}/internar")
    @Transactional
    public Map<String, Object> internar(@PathVariable Long id) {
        Contexto.exigir(Perfil.MEDICO);
        Atendimento a = prontuario.atendimento(id);
        Leito livre = leitos.findAllByOrderByIdAsc().stream()
                .filter(l -> atendimentos.findFirstByLeitoIdAndStatus(l.id, StatusAtendimento.INTERNADO).isEmpty())
                .findFirst().orElse(null);
        if (livre == null) {
            a.status = StatusAtendimento.AGUARDANDO_LEITO;
        } else {
            a.status = StatusAtendimento.INTERNADO;
            a.leitoId = livre.id;
        }
        atendimentos.save(a);
        Evolucao e = new Evolucao();
        e.atendimentoId = a.id;
        e.texto = livre == null ? "Internação pedida. Aguardando leito." : "Internado no " + livre.setor + ", " + livre.numero + ".";
        e.assinatura = Contexto.assinatura();
        e.em = LocalDateTime.now();
        evolucoes.save(e);
        auditoria.registrar("Internou o atendimento " + a.id);
        return prontuario.resumo(a);
    }

    @PostMapping("/{id}/alta")
    @Transactional
    public Map<String, Object> alta(@PathVariable Long id) {
        Contexto.exigir(Perfil.MEDICO);
        Atendimento a = prontuario.atendimento(id);
        a.status = StatusAtendimento.ALTA;
        a.saida = LocalDateTime.now();
        a.leitoId = null;
        atendimentos.save(a);
        auditoria.registrar("Deu alta no atendimento " + a.id);
        return prontuario.detalhe(a);
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }
}
