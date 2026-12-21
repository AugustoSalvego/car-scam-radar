package com.radarclassicos.risco;

import com.radarclassicos.anuncio.Modelo;

import java.math.BigDecimal;

/**
 * Tudo o que a análise de risco olha em um anúncio.
 * É um record: classe imutável que o Java escreve por nós (construtor, getters, equals...).
 */
public record SinaisDoAnuncio(
        Modelo modelo,
        Integer ano,
        BigDecimal preco,
        Integer quilometragem,
        String link,
        boolean pedeSinal,
        boolean recusaVisita,
        boolean contaNova,
        boolean fotosSuspeitas
) {
}
