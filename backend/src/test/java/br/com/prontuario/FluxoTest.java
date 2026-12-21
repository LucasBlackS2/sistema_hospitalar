package br.com.prontuario;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Passa pelo caminho principal: login, triagem, bloqueio por alergia, receita, farmácia e app. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:teste;MODE=PostgreSQL")
class FluxoTest {

    @Autowired
    TestRestTemplate http;

    @SuppressWarnings("unchecked")
    private String login(String login) {
        var r = http.postForEntity("/api/auth/login", Map.of("login", login, "senha", "1234"), Map.class);
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.OK);
        return (String) r.getBody().get("token");
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private ResponseEntity<Map> chamar(String token, HttpMethod metodo, String url, Object corpo) {
        HttpHeaders h = new HttpHeaders();
        h.setBearerAuth(token);
        h.setContentType(MediaType.APPLICATION_JSON);
        return http.exchange(url, metodo, new HttpEntity<>(corpo, h), Map.class);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private ResponseEntity<List> lista(String token, String url) {
        HttpHeaders h = new HttpHeaders();
        h.setBearerAuth(token);
        return http.exchange(url, HttpMethod.GET, new HttpEntity<>(h), List.class);
    }

    @Test
    @SuppressWarnings("unchecked")
    void caminhoCompleto() {
        // Recepção abre atendimento da Maria, que voltou em menos de 3 dias
        String ana = login("ana");
        var busca = lista(ana, "/api/pacientes?q=Maria").getBody();
        Map<String, Object> achado = (Map<String, Object>) busca.get(0);
        assertThat(achado.get("voltouEmMenosDe3Dias")).isEqualTo(true);
        Number pacienteId = (Number) ((Map<String, Object>) achado.get("paciente")).get("id");
        var aberto = chamar(ana, HttpMethod.POST, "/api/pacientes/" + pacienteId + "/atendimentos", null);
        assertThat(aberto.getBody().get("retorno")).isNotNull();
        Number atId = (Number) ((Map<String, Object>) aberto.getBody().get("atendimento")).get("id");

        // Recepção não pode fazer triagem
        var proibido = chamar(ana, HttpMethod.POST, "/api/atendimentos/" + atId + "/triagem", Map.of());
        assertThat(proibido.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);

        String carla = login("carla");
        var tri = chamar(carla, HttpMethod.POST, "/api/atendimentos/" + atId + "/triagem", Map.of(
                "pressao", "17 x 10", "glicemia", "240", "temperatura", "37", "queixa", "Tontura de novo",
                "risco", "AMARELO", "alergias", "dipirona, penicilina"));
        assertThat(tri.getStatusCode()).isEqualTo(HttpStatus.OK);

        // Médico tenta dipirona: bloqueado
        String paulo = login("paulo");
        var bloq = chamar(paulo, HttpMethod.POST, "/api/atendimentos/" + atId + "/receita",
                Map.of("itens", List.of(Map.of("remedio", "Novalgina 1 g", "quantidade", "1", "horarios", "08:00", "dias", 3, "aplicarAgora", false))));
        assertThat(bloq.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);

        var at = chamar(paulo, HttpMethod.POST, "/api/atendimentos/" + atId + "/atestados", Map.of("dias", 2));
        assertThat(at.getBody().get("entradaEm")).isNotNull();

        var ok = chamar(paulo, HttpMethod.POST, "/api/atendimentos/" + atId + "/receita",
                Map.of("itens", List.of(Map.of("remedio", "Losartana 50 mg", "quantidade", "1 comprimido", "horarios", "08:00, 20:00", "dias", 7, "aplicarAgora", false))));
        assertThat(ok.getStatusCode()).isEqualTo(HttpStatus.OK);

        // Farmácia entrega e o estoque baixa
        String ricardo = login("ricardo");
        var antes = lista(ricardo, "/api/estoque/itens").getBody();
        var entregue = chamar(ricardo, HttpMethod.POST, "/api/farmacia/atendimentos/" + atId + "/entregar", null);
        assertThat(entregue.getStatusCode()).isEqualTo(HttpStatus.OK);
        var depois = lista(ricardo, "/api/estoque/itens").getBody();
        assertThat(depois).isNotEqualTo(antes);

        // App da Maria tem dose para marcar; a família vê o resumo
        String maria = login("maria");
        var doses = chamar(maria, HttpMethod.GET, "/api/app/doses", null);
        assertThat(doses.getStatusCode()).isEqualTo(HttpStatus.OK);
        String joao = login("joao");
        assertThat(chamar(joao, HttpMethod.GET, "/api/app/doses", null).getStatusCode()).isEqualTo(HttpStatus.OK);

        // Atestado confere pelo código, sem dados de saúde
        var codigo = (String) at.getBody().get("codigo");
        var publico = http.getForEntity("/api/publico/atestados/" + codigo, Map.class);
        assertThat(publico.getBody().get("valido")).isEqualTo(true);
    }
}
