package com.radarclassicos.anuncio.dto;

import com.radarclassicos.anuncio.Anuncio;
import com.radarclassicos.anuncio.Modelo;
import com.radarclassicos.risco.NivelRisco;
import com.radarclassicos.risco.ResultadoAnalise;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO de saída: o anúncio já com a análise de risco calculada.
 * Assim a entidade do banco nunca é exposta direto na API.
 */
public record AnuncioResponse(
        Long id,
        String link,
        Modelo modelo,
        Integer ano,
        BigDecimal preco,
        String cidade,
        Integer quilometragem,
        boolean pedeSinal,
        boolean recusaVisita,
        boolean contaNova,
        boolean fotosSuspeitas,
        LocalDateTime criadoEm,
        int score,
        NivelRisco nivel,
        List<String> motivos,
        BigDecimal precoReferencia
) {

    public static AnuncioResponse de(Anuncio anuncio, ResultadoAnalise analise) {
        return new AnuncioResponse(
                anuncio.getId(),
                anuncio.getLink(),
                anuncio.getModelo(),
                anuncio.getAno(),
                anuncio.getPreco(),
                anuncio.getCidade(),
                anuncio.getQuilometragem(),
                anuncio.isPedeSinal(),
                anuncio.isRecusaVisita(),
                anuncio.isContaNova(),
                anuncio.isFotosSuspeitas(),
                anuncio.getCriadoEm(),
                analise.score(),
                analise.nivel(),
                analise.motivos(),
                analise.precoReferencia());
    }
}
