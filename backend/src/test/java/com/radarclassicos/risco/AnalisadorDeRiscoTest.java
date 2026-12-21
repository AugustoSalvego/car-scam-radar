package com.radarclassicos.risco;

import com.radarclassicos.anuncio.Modelo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Teste unitário: só a regra de negócio, sem Spring e sem banco. Roda em milissegundos.
 */
class AnalisadorDeRiscoTest {

    private static final BigDecimal REFERENCIA = new BigDecimal("28000");
    private static final String LINK_FACEBOOK = "https://www.facebook.com/marketplace/item/123";

    private final AnalisadorDeRisco analisador = new AnalisadorDeRisco();

    @Test
    @DisplayName("Anúncio normal fica com risco baixo")
    void anuncioNormal() {
        var sinais = new SinaisDoAnuncio(Modelo.OPALA, 1980, new BigDecimal("27000"), 110_000,
                LINK_FACEBOOK, false, false, false, false);

        ResultadoAnalise resultado = analisador.avaliar(sinais, REFERENCIA);

        assertEquals(0, resultado.score());
        assertEquals(NivelRisco.BAIXO, resultado.nivel());
        assertTrue(resultado.motivos().isEmpty());
    }

    @Test
    @DisplayName("Preço pela metade e pedido de sinal deixam o risco alto")
    void golpeClassico() {
        var sinais = new SinaisDoAnuncio(Modelo.OPALA, 1980, new BigDecimal("12000"), 110_000,
                LINK_FACEBOOK, true, false, false, false);

        ResultadoAnalise resultado = analisador.avaliar(sinais, REFERENCIA);

        assertEquals(AnalisadorDeRisco.PONTOS_PRECO_MUITO_ABAIXO + AnalisadorDeRisco.PONTOS_PEDE_SINAL,
                resultado.score());
        assertEquals(NivelRisco.ALTO, resultado.nivel());
        assertEquals(2, resultado.motivos().size());
    }

    @Test
    @DisplayName("Ano fora da fabricação do modelo é sinal de alerta")
    void anoQueNaoExiste() {
        var sinais = new SinaisDoAnuncio(Modelo.CHEVETTE, 1996, new BigDecimal("16000"), 120_000,
                LINK_FACEBOOK, false, false, false, false);

        ResultadoAnalise resultado = analisador.avaliar(sinais, new BigDecimal("17000"));

        assertEquals(AnalisadorDeRisco.PONTOS_ANO_IMPOSSIVEL, resultado.score());
        assertEquals(NivelRisco.MEDIO, resultado.nivel());
        assertTrue(resultado.motivos().getFirst().contains("1973 a 1993"));
    }

    @Test
    @DisplayName("Link fora dos sites conhecidos soma pontos")
    void siteDesconhecido() {
        var sinais = new SinaisDoAnuncio(Modelo.OPALA, 1985, new BigDecimal("27000"), 150_000,
                "https://opala-barato.xyz/oferta", false, false, false, false);

        ResultadoAnalise resultado = analisador.avaliar(sinais, REFERENCIA);

        assertEquals(AnalisadorDeRisco.PONTOS_SITE_DESCONHECIDO, resultado.score());
    }

    @Test
    @DisplayName("Quilometragem baixa demais para a idade soma pontos")
    void quilometragemImprovavel() {
        var sinais = new SinaisDoAnuncio(Modelo.OPALA, 1980, new BigDecimal("27000"), 12_000,
                LINK_FACEBOOK, false, false, false, false);

        ResultadoAnalise resultado = analisador.avaliar(sinais, REFERENCIA);

        assertEquals(AnalisadorDeRisco.PONTOS_KM_IMPROVAVEL, resultado.score());
    }

    @Test
    @DisplayName("A nota nunca passa de 100")
    void notaLimitadaA100() {
        var sinais = new SinaisDoAnuncio(Modelo.OPALA, 1960, new BigDecimal("5000"), 1_000,
                "https://golpe.xyz", true, true, true, true);

        ResultadoAnalise resultado = analisador.avaliar(sinais, REFERENCIA);

        assertEquals(100, resultado.score());
        assertEquals(NivelRisco.ALTO, resultado.nivel());
    }
}
