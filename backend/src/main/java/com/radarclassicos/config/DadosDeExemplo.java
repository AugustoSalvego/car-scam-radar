package com.radarclassicos.config;

import com.radarclassicos.anuncio.Anuncio;
import com.radarclassicos.anuncio.AnuncioRepository;
import com.radarclassicos.anuncio.Modelo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

/**
 * Na primeira vez que a aplicação sobe (banco vazio), cadastra alguns anúncios
 * fictícios para a tela não começar em branco. Os links são de exemplo.
 * Para desligar: radar.dados-exemplo=false no application.properties.
 */
@Configuration
public class DadosDeExemplo {

    @Bean
    CommandLineRunner carregarExemplos(AnuncioRepository repository,
                                       @Value("${radar.dados-exemplo:true}") boolean ativo) {
        return args -> {
            if (!ativo || repository.count() > 0) {
                return;
            }
            repository.saveAll(List.of(
                    exemplo("https://www.facebook.com/marketplace/item/100000000000001",
                            Modelo.OPALA, 1979, "27500", "Londrina", 98_000, false, false, false, false),
                    exemplo("https://www.facebook.com/marketplace/item/100000000000002",
                            Modelo.OPALA, 1986, "29900", "Maringá", 143_000, false, false, true, false),
                    exemplo("https://www.facebook.com/marketplace/item/100000000000003",
                            Modelo.OPALA, 1974, "12000", "Curitiba", 15_000, true, false, true, false),
                    exemplo("https://www.olx.com.br/autos-e-pecas/carros-vans-e-utilitarios/exemplo-opala-4",
                            Modelo.OPALA, 1988, "24000", "Cornélio Procópio", 167_000, false, false, true, true),
                    exemplo("https://www.facebook.com/marketplace/item/100000000000005",
                            Modelo.CHEVETTE, 1987, "16500", "Bandeirantes", 121_000, false, false, false, false),
                    exemplo("https://www.facebook.com/marketplace/item/100000000000006",
                            Modelo.CHEVETTE, 1992, "18900", "Jacarezinho", 88_000, false, false, false, false),
                    exemplo("https://chevette-barato-oferta.net/anuncio/7",
                            Modelo.CHEVETTE, 1995, "6500", "Santo Antônio da Platina", null, true, false, true, false),
                    exemplo("https://www.facebook.com/marketplace/item/100000000000008",
                            Modelo.CHEVETTE, 1983, "11000", "Londrina", 135_000, false, true, false, false)
            ));
        };
    }

    private static Anuncio exemplo(String link, Modelo modelo, int ano, String preco, String cidade,
                                   Integer km, boolean pedeSinal, boolean recusaVisita,
                                   boolean contaNova, boolean fotosSuspeitas) {
        Anuncio anuncio = new Anuncio(link, modelo, ano, new BigDecimal(preco), cidade);
        anuncio.setQuilometragem(km);
        anuncio.setPedeSinal(pedeSinal);
        anuncio.setRecusaVisita(recusaVisita);
        anuncio.setContaNova(contaNova);
        anuncio.setFotosSuspeitas(fotosSuspeitas);
        return anuncio;
    }
}
