package com.radarclassicos.anuncio.dto;

import com.radarclassicos.anuncio.Anuncio;
import com.radarclassicos.anuncio.Modelo;
import com.radarclassicos.risco.SinaisDoAnuncio;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * DTO de entrada: o JSON que o Angular manda ao cadastrar ou simular um anúncio.
 * As anotações validam os dados antes de chegarem no service.
 */
public record AnuncioRequest(

        @NotBlank(message = "Cole o link do anúncio")
        @Size(max = 500, message = "Link muito longo")
        @Pattern(regexp = "^https?://.+", message = "O link precisa começar com http:// ou https://")
        String link,

        @NotNull(message = "Escolha o modelo")
        Modelo modelo,

        @NotNull(message = "Informe o ano")
        @Min(value = 1950, message = "Ano muito antigo")
        @Max(value = 2030, message = "Ano inválido")
        Integer ano,

        @NotNull(message = "Informe o preço")
        @PositiveOrZero(message = "O preço não pode ser negativo")
        @DecimalMax(value = "9999999", message = "Preço alto demais")
        BigDecimal preco,

        @NotBlank(message = "Informe a cidade")
        @Size(max = 80, message = "Nome da cidade muito longo")
        String cidade,

        @PositiveOrZero(message = "A quilometragem não pode ser negativa")
        Integer quilometragem,

        Boolean pedeSinal,
        Boolean recusaVisita,
        Boolean contaNova,
        Boolean fotosSuspeitas
) {

    public SinaisDoAnuncio sinais() {
        return new SinaisDoAnuncio(modelo, ano, preco, quilometragem, link,
                sim(pedeSinal), sim(recusaVisita), sim(contaNova), sim(fotosSuspeitas));
    }

    public Anuncio novaEntidade() {
        Anuncio anuncio = new Anuncio(link.trim(), modelo, ano, preco, cidade.trim());
        copiarPara(anuncio);
        return anuncio;
    }

    public void copiarPara(Anuncio anuncio) {
        anuncio.setLink(link.trim());
        anuncio.setModelo(modelo);
        anuncio.setAno(ano);
        anuncio.setPreco(preco);
        anuncio.setCidade(cidade.trim());
        anuncio.setQuilometragem(quilometragem);
        anuncio.setPedeSinal(sim(pedeSinal));
        anuncio.setRecusaVisita(sim(recusaVisita));
        anuncio.setContaNova(sim(contaNova));
        anuncio.setFotosSuspeitas(sim(fotosSuspeitas));
    }

    private static boolean sim(Boolean valor) {
        return Boolean.TRUE.equals(valor);
    }
}
