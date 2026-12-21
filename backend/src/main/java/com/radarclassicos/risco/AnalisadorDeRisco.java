package com.radarclassicos.risco;

import com.radarclassicos.anuncio.Modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Regras que somam pontos de risco a um anúncio.
 *
 * Classe Java pura, sem nada do Spring: assim dá para testar com JUnit
 * sem subir a aplicação. Cada regra soma pontos e explica o motivo.
 */
public class AnalisadorDeRisco {

    static final int PONTOS_ANO_IMPOSSIVEL = 30;
    static final int PONTOS_PRECO_MUITO_ABAIXO = 35;
    static final int PONTOS_PRECO_ABAIXO = 20;
    static final int PONTOS_PEDE_SINAL = 30;
    static final int PONTOS_RECUSA_VISITA = 25;
    static final int PONTOS_CONTA_NOVA = 15;
    static final int PONTOS_FOTOS_SUSPEITAS = 15;
    static final int PONTOS_SITE_DESCONHECIDO = 10;
    static final int PONTOS_KM_IMPROVAVEL = 10;

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    /** Sites onde costumam aparecer anúncios de carro usado. */
    private static final List<String> SITES_CONHECIDOS = List.of(
            "facebook.com", "fb.com", "olx.com.br", "webmotors.com.br",
            "mercadolivre.com.br", "icarros.com.br", "usadosbr.com", "napista.com.br");

    public ResultadoAnalise avaliar(SinaisDoAnuncio anuncio, BigDecimal precoReferencia) {
        List<String> motivos = new ArrayList<>();
        int score = 0;

        score += avaliarAno(anuncio, motivos);
        score += avaliarPreco(anuncio, precoReferencia, motivos);

        if (anuncio.pedeSinal()) {
            score += PONTOS_PEDE_SINAL;
            motivos.add("Pede sinal ou Pix antes de você ver o carro");
        }
        if (anuncio.recusaVisita()) {
            score += PONTOS_RECUSA_VISITA;
            motivos.add("Não deixa ver o carro pessoalmente nem levar para vistoria");
        }
        if (anuncio.contaNova()) {
            score += PONTOS_CONTA_NOVA;
            motivos.add("Perfil do vendedor foi criado há pouco tempo");
        }
        if (anuncio.fotosSuspeitas()) {
            score += PONTOS_FOTOS_SUSPEITAS;
            motivos.add("Fotos sem placa, da internet ou repetidas em outros anúncios");
        }

        score += avaliarLink(anuncio.link(), motivos);
        score += avaliarQuilometragem(anuncio, motivos);

        int scoreFinal = Math.min(score, 100);
        return new ResultadoAnalise(scoreFinal, NivelRisco.deScore(scoreFinal), motivos, precoReferencia);
    }

    private int avaliarAno(SinaisDoAnuncio anuncio, List<String> motivos) {
        Modelo modelo = anuncio.modelo();
        Integer ano = anuncio.ano();
        if (modelo == null || ano == null || modelo.foiFabricadoEm(ano)) {
            return 0;
        }
        motivos.add("%s %d não existe: o modelo foi fabricado de %d a %d".formatted(
                modelo.getNome(), ano, modelo.getPrimeiroAno(), modelo.getUltimoAno()));
        return PONTOS_ANO_IMPOSSIVEL;
    }

    private int avaliarPreco(SinaisDoAnuncio anuncio, BigDecimal referencia, List<String> motivos) {
        BigDecimal preco = anuncio.preco();
        if (preco == null || referencia == null || referencia.signum() <= 0) {
            return 0;
        }
        BigDecimal proporcao = preco.divide(referencia, 4, RoundingMode.HALF_UP);
        int percentual = proporcao.multiply(BigDecimal.valueOf(100)).intValue();

        if (proporcao.compareTo(new BigDecimal("0.50")) <= 0) {
            motivos.add("Preço muito abaixo do mercado (%d%% da referência)".formatted(percentual));
            return PONTOS_PRECO_MUITO_ABAIXO;
        }
        if (proporcao.compareTo(new BigDecimal("0.70")) <= 0) {
            motivos.add("Preço abaixo do mercado (%d%% da referência)".formatted(percentual));
            return PONTOS_PRECO_ABAIXO;
        }
        return 0;
    }

    private int avaliarLink(String link, List<String> motivos) {
        if (link == null || link.isBlank()) {
            motivos.add("Anúncio sem link");
            return PONTOS_SITE_DESCONHECIDO;
        }
        String host = extrairHost(link);
        if (host == null) {
            motivos.add("Link inválido");
            return PONTOS_SITE_DESCONHECIDO;
        }
        boolean conhecido = SITES_CONHECIDOS.stream()
                .anyMatch(site -> host.equals(site) || host.endsWith("." + site));
        if (!conhecido) {
            motivos.add("Anúncio fora dos sites conhecidos (" + host + ")");
            return PONTOS_SITE_DESCONHECIDO;
        }
        return 0;
    }

    private int avaliarQuilometragem(SinaisDoAnuncio anuncio, List<String> motivos) {
        Integer km = anuncio.quilometragem();
        Integer ano = anuncio.ano();
        if (km == null || ano == null) {
            return 0;
        }
        int idade = Year.now().getValue() - ano;
        if (idade >= 20 && km < idade * 1_500) {
            motivos.add(String.format(PT_BR, "Quilometragem baixa demais para um carro de %d anos (%,d km)",
                    idade, km));
            return PONTOS_KM_IMPROVAVEL;
        }
        return 0;
    }

    private static String extrairHost(String link) {
        try {
            String host = URI.create(link.trim()).getHost();
            return host == null ? null : host.toLowerCase(Locale.ROOT);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
