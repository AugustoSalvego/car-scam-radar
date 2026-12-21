package com.radarclassicos.anuncio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste de integração: sobe a aplicação inteira (com banco H2 em memória)
 * e faz requisições HTTP de mentira com o MockMvc.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AnuncioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AnuncioRepository repository;

    @BeforeEach
    void limparBanco() {
        repository.deleteAll();
    }

    @Test
    @DisplayName("POST cadastra o anúncio e devolve a análise de risco")
    void cadastra() throws Exception {
        String json = """
                {
                  "link": "https://www.facebook.com/marketplace/item/123",
                  "modelo": "OPALA",
                  "ano": 1979,
                  "preco": 12000,
                  "cidade": "Londrina",
                  "quilometragem": 98000,
                  "pedeSinal": true
                }
                """;

        mockMvc.perform(post("/api/anuncios").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.score").value(65))
                .andExpect(jsonPath("$.nivel").value("ALTO"));

        mockMvc.perform(get("/api/anuncios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("Dados inválidos voltam 400 com a mensagem de cada campo")
    void validaCampos() throws Exception {
        String json = """
                { "link": "facebook", "modelo": "OPALA", "ano": 1979, "cidade": "" }
                """;

        mockMvc.perform(post("/api/anuncios").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.link").exists())
                .andExpect(jsonPath("$.erros.preco").value("Informe o preço"))
                .andExpect(jsonPath("$.erros.cidade").value("Informe a cidade"));
    }

    @Test
    @DisplayName("Simular calcula o risco sem salvar no banco")
    void simulaSemSalvar() throws Exception {
        String json = """
                {
                  "link": "https://www.olx.com.br/anuncio/1",
                  "modelo": "CHEVETTE",
                  "ano": 1987,
                  "preco": 16500,
                  "cidade": "Bandeirantes"
                }
                """;

        mockMvc.perform(post("/api/anuncios/simular").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.score").value(0))
                .andExpect(jsonPath("$.nivel").value("BAIXO"));

        mockMvc.perform(get("/api/anuncios"))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("Simular aceita formulário pela metade (é só uma prévia)")
    void simulaComDadosParciais() throws Exception {
        String json = """
                { "modelo": "OPALA", "preco": 10000 }
                """;

        mockMvc.perform(post("/api/anuncios/simular").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.score").value(45))
                .andExpect(jsonPath("$.nivel").value("MEDIO"));
    }

    @Test
    @DisplayName("Buscar um id que não existe devolve 404")
    void naoEncontrado() throws Exception {
        mockMvc.perform(get("/api/anuncios/999999"))
                .andExpect(status().isNotFound());
    }
}
