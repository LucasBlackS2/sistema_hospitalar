package br.com.prontuario.servico;

import br.com.prontuario.dominio.*;
import br.com.prontuario.repositorio.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Cria os dados de exemplo da apresentação quando o banco está vazio. Senha de todos: 1234. */
@Component
public class DadosExemplo implements CommandLineRunner {

    private final boolean ativo;
    private final UsuarioRepository usuarios;
    private final PacienteRepository pacientes;
    private final AtendimentoRepository atendimentos;
    private final EvolucaoRepository evolucoes;
    private final ItemReceitaRepository itens;
    private final ExameRepository exames;
    private final EstoqueItemRepository estoque;
    private final LeitoRepository leitos;
    private final PrescricaoInternacaoRepository prescricoes;
    private final DoseRepository doses;
    private final PasswordEncoder encoder;

    public DadosExemplo(@Value("${app.dados-exemplo:true}") boolean ativo, UsuarioRepository usuarios,
                        PacienteRepository pacientes, AtendimentoRepository atendimentos, EvolucaoRepository evolucoes,
                        ItemReceitaRepository itens, ExameRepository exames, EstoqueItemRepository estoque,
                        LeitoRepository leitos, PrescricaoInternacaoRepository prescricoes, DoseRepository doses,
                        PasswordEncoder encoder) {
        this.ativo = ativo;
        this.usuarios = usuarios;
        this.pacientes = pacientes;
        this.atendimentos = atendimentos;
        this.evolucoes = evolucoes;
        this.itens = itens;
        this.exames = exames;
        this.estoque = estoque;
        this.leitos = leitos;
        this.prescricoes = prescricoes;
        this.doses = doses;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!ativo || pacientes.count() > 0) {
            return;
        }
        LocalDateTime agora = LocalDateTime.now();

        Paciente maria = paciente("Maria da Silva", LocalDate.of(1954, 3, 12), "123.456.789-00", "898 0000 1234 5678",
                "(81) 98888-1111", "João da Silva · filho", "(81) 97777-2222", "dipirona, penicilina",
                "Hipertensão, diabetes tipo 2", "Vesícula, 2019", "Clonazepam 0,5 mg à noite");
        Paciente jose = paciente("José Ferreira", LocalDate.of(1961, 8, 2), "987.654.321-00", "898 0000 9876 5432",
                "(81) 96666-3333", "Rita Ferreira · esposa", "(81) 95555-4444", "", "", "", "");

        usuario("ana", "Ana Souza", Perfil.RECEPCAO, null, "(81) 90000-0001", null);
        usuario("carla", "Enf. Carla Lima", Perfil.ENFERMAGEM, "COREN-PE 123456", "(81) 90000-0002", null);
        usuario("paulo", "Dr. Paulo Mendes", Perfil.MEDICO, "CRM-PE 12345", "(81) 90000-0003", null);
        usuario("fernanda", "Dra. Fernanda Rocha", Perfil.MEDICO, "CRM-PE 67890", "(81) 90000-0004", null);
        usuario("ricardo", "Farm. Ricardo Alves", Perfil.FARMACIA, "CRF-PE 4321", "(81) 90000-0005", null);
        usuario("diretoria", "Diretoria", Perfil.GESTAO, null, "(81) 90000-0006", null);
        usuario("maria", "Maria da Silva", Perfil.PACIENTE, null, "(81) 98888-1111", maria.id);
        usuario("joao", "João da Silva", Perfil.FAMILIA, null, "(81) 97777-2222", maria.id);

        EstoqueItem losartana = item("Losartana 50 mg", "comprimido", 1240, 500, "L2311", LocalDate.of(2027, 8, 31));
        EstoqueItem metformina = item("Metformina 850 mg", "comprimido", 380, 400, "M0912", LocalDate.of(2027, 3, 31));
        item("Captopril 25 mg", "comprimido", 95, 300, "C4410", LocalDate.of(2027, 1, 31));
        EstoqueItem paracetamol = item("Paracetamol 750 mg", "comprimido", 860, 300, "P5512", LocalDate.of(2027, 11, 30));
        EstoqueItem ceftriaxona = item("Ceftriaxona 1 g", "frasco", 42, 30, "CF221", LocalDate.now().plusDays(45));
        item("Dipirona 500 mg", "comprimido", 2000, 500, "D7781", LocalDate.of(2027, 6, 30));
        item("Soro fisiológico 500 ml", "bolsa", 610, 200, "S0045", LocalDate.of(2027, 11, 30));
        item("Insulina NPH 100 UI", "frasco", 18, 30, "I7781", LocalDate.of(2027, 2, 28));

        Leito l1 = null;
        Leito l2 = null;
        String[][] lista = {{"Enfermaria 1", "Leito 1"}, {"Enfermaria 1", "Leito 2"}, {"Enfermaria 1", "Leito 3"},
                {"Enfermaria 2", "Leito 4"}, {"Enfermaria 2", "Leito 5"}, {"Observação", "Leito 6"}};
        for (String[] l : lista) {
            Leito leito = new Leito();
            leito.setor = l[0];
            leito.numero = l[1];
            leitos.save(leito);
            if (l1 == null) {
                l1 = leito;
            } else if (l2 == null) {
                l2 = leito;
            }
        }

        // Maria esteve aqui há 2 dias: quando voltar, a recepção vê o aviso de retorno em menos de 3 dias.
        Atendimento anterior = new Atendimento();
        anterior.pacienteId = maria.id;
        anterior.chegada = agora.minusDays(2).withHour(8).withMinute(0);
        anterior.saida = anterior.chegada.plusHours(3);
        anterior.status = StatusAtendimento.ALTA;
        anterior.pressao = "16 x 10";
        anterior.glicemia = "250";
        anterior.temperatura = "36,8";
        anterior.queixa = "Dor de cabeça forte e tontura";
        anterior.risco = Risco.AMARELO;
        anterior.triagemPor = "Enf. Carla Lima · COREN-PE 123456";
        anterior.triagemEm = anterior.chegada.plusMinutes(20);
        atendimentos.save(anterior);
        evolucao(anterior.id, "Crise hipertensiva. Medicada com captopril. Orientada a manter losartana e metformina.",
                "Dr. Paulo Mendes · CRM-PE 12345", anterior.chegada.plusHours(1));
        receita(anterior.id, "Losartana 50 mg", "08:00, 20:00", losartana.id, anterior.chegada.plusHours(1));
        receita(anterior.id, "Metformina 850 mg", "12:00, 22:00", metformina.id, anterior.chegada.plusHours(1));
        Exame glic = new Exame();
        glic.atendimentoId = anterior.id;
        glic.nome = "Glicemia de jejum";
        glic.pedidoPor = "Dr. Paulo Mendes · CRM-PE 12345";
        glic.pedidoEm = anterior.chegada.plusMinutes(50);
        glic.resultado = "182 mg/dL (alta)";
        glic.resultadoPor = "Laboratório";
        glic.resultadoEm = anterior.chegada.plusHours(2);
        exames.save(glic);

        // José está internado com pneumonia.
        Atendimento internado = new Atendimento();
        internado.pacienteId = jose.id;
        internado.chegada = agora.minusDays(1).minusHours(5);
        internado.status = StatusAtendimento.INTERNADO;
        internado.pressao = "13 x 8";
        internado.glicemia = "110";
        internado.temperatura = "38,9";
        internado.queixa = "Febre e falta de ar";
        internado.risco = Risco.LARANJA;
        internado.triagemPor = "Enf. Carla Lima · COREN-PE 123456";
        internado.triagemEm = internado.chegada.plusMinutes(12);
        internado.leitoId = l2.id;
        atendimentos.save(internado);
        evolucao(internado.id, "Pneumonia. Internado na enfermaria para antibiótico na veia.",
                "Dra. Fernanda Rocha · CRM-PE 67890", internado.chegada.plusHours(1));
        prescricao(internado.id, "Ceftriaxona 1 g", "na veia", "06:00, 18:00", ceftriaxona.id);
        prescricao(internado.id, "Paracetamol 750 mg", "oral", "08:00, 14:00, 20:00", paracetamol.id);

        // Doses da Maria em casa nos últimos dias: ela esquece mais a das 20:00.
        String[][] horarios = {{"Losartana 50 mg", "08:00"}, {"Metformina 850 mg", "12:00"},
                {"Losartana 50 mg", "20:00"}, {"Metformina 850 mg", "22:00"}};
        for (int d = -2; d <= 1; d++) {
            for (String[] h : horarios) {
                LocalDateTime quando = LocalDate.now().plusDays(d).atTime(LocalTime.parse(h[1]));
                if (quando.isBefore(anterior.saida)) {
                    continue;
                }
                Dose dose = new Dose();
                dose.pacienteId = maria.id;
                dose.remedio = h[0];
                dose.quantidade = "1 comprimido";
                dose.horario = quando;
                if (quando.isBefore(agora.minusMinutes(30))) {
                    boolean esqueceu = h[1].equals("20:00") && d == -1;
                    dose.tomou = !esqueceu;
                    dose.marcadoEm = quando.plusMinutes(esqueceu ? 40 : 6);
                }
                doses.save(dose);
            }
        }
    }

    private Paciente paciente(String nome, LocalDate nasc, String cpf, String sus, String tel, String familiar,
                              String telFam, String alergias, String cronicas, String cirurgias, String controlados) {
        Paciente p = new Paciente();
        p.nome = nome;
        p.nascimento = nasc;
        p.cpf = cpf;
        p.cartaoSus = sus;
        p.telefone = tel;
        p.familiar = familiar;
        p.telefoneFamiliar = telFam;
        p.alergias = alergias;
        p.doencasCronicas = cronicas;
        p.cirurgias = cirurgias;
        p.controlados = controlados;
        return pacientes.save(p);
    }

    private void usuario(String login, String nome, Perfil perfil, String registro, String tel, Long pacienteId) {
        Usuario u = new Usuario();
        u.login = login;
        u.nome = nome;
        u.perfil = perfil;
        u.registro = registro;
        u.telefone = tel;
        u.pacienteId = pacienteId;
        u.senhaHash = encoder.encode("1234");
        usuarios.save(u);
    }

    private EstoqueItem item(String nome, String unid, int qtd, int min, String lote, LocalDate validade) {
        EstoqueItem i = new EstoqueItem();
        i.nome = nome;
        i.unidade = unid;
        i.quantidade = qtd;
        i.minimo = min;
        i.lote = lote;
        i.validade = validade;
        return estoque.save(i);
    }

    private void evolucao(Long atendimentoId, String texto, String assinatura, LocalDateTime em) {
        Evolucao e = new Evolucao();
        e.atendimentoId = atendimentoId;
        e.texto = texto;
        e.assinatura = assinatura;
        e.em = em;
        evolucoes.save(e);
    }

    private void receita(Long atendimentoId, String remedio, String horarios, Long estoqueId, LocalDateTime em) {
        ItemReceita i = new ItemReceita();
        i.atendimentoId = atendimentoId;
        i.remedio = remedio;
        i.quantidade = "1 comprimido";
        i.horarios = horarios;
        i.dias = 30;
        i.estoqueItemId = estoqueId;
        i.assinatura = "Dr. Paulo Mendes · CRM-PE 12345";
        i.em = em;
        i.entregueEm = em.plusMinutes(30);
        i.entreguePor = "Farm. Ricardo Alves · CRF-PE 4321";
        itens.save(i);
    }

    private void prescricao(Long atendimentoId, String remedio, String via, String horarios, Long estoqueId) {
        PrescricaoInternacao p = new PrescricaoInternacao();
        p.atendimentoId = atendimentoId;
        p.remedio = remedio;
        p.via = via;
        p.horarios = horarios;
        p.estoqueItemId = estoqueId;
        p.assinatura = "Dra. Fernanda Rocha · CRM-PE 67890";
        p.em = LocalDateTime.now().minusDays(1);
        prescricoes.save(p);
    }
}
