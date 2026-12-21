package com.radarclassicos.anuncio;

import com.radarclassicos.anuncio.dto.AnuncioRequest;
import com.radarclassicos.anuncio.dto.AnuncioResponse;
import com.radarclassicos.risco.AnalisadorDeRisco;
import com.radarclassicos.risco.ResultadoAnalise;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Regras de negócio: salva anúncios e monta a resposta com a análise de risco.
 * As dependências chegam pelo construtor (injeção de dependência do Spring).
 */
@Service
public class AnuncioService {

    /** A partir de quantos anúncios do mesmo modelo usamos a mediana deles como preço de referência. */
    static final int MINIMO_PARA_MEDIANA = 3;

    private final AnuncioRepository repository;
    private final AnalisadorDeRisco analisador;
    private final BigDecimal referenciaOpala;
    private final BigDecimal referenciaChevette;

    public AnuncioService(AnuncioRepository repository,
                          AnalisadorDeRisco analisador,
                          @Value("${radar.preco-referencia.opala:28000}") BigDecimal referenciaOpala,
                          @Value("${radar.preco-referencia.chevette:17000}") BigDecimal referenciaChevette) {
        this.repository = repository;
        this.analisador = analisador;
        this.referenciaOpala = referenciaOpala;
        this.referenciaChevette = referenciaChevette;
    }

    @Transactional(readOnly = true)
    public List<AnuncioResponse> listar() {
        return repository.findAll().stream()
                .map(this::paraResposta)
                .sorted(Comparator.comparingInt(AnuncioResponse::score)
                        .thenComparing(AnuncioResponse::preco))
                .toList();
    }

    @Transactional(readOnly = true)
    public AnuncioResponse buscar(Long id) {
        return paraResposta(buscarEntidade(id));
    }

    @Transactional
    public AnuncioResponse criar(AnuncioRequest request) {
        Anuncio salvo = repository.save(request.novaEntidade());
        return paraResposta(salvo);
    }

    @Transactional
    public AnuncioResponse atualizar(Long id, AnuncioRequest request) {
        Anuncio anuncio = buscarEntidade(id);
        request.copiarPara(anuncio);
        return paraResposta(anuncio);
    }

    @Transactional
    public void excluir(Long id) {
        repository.delete(buscarEntidade(id));
    }

    /** Calcula o risco sem salvar nada. O Angular chama isso enquanto você digita. */
    @Transactional(readOnly = true)
    public ResultadoAnalise simular(AnuncioRequest request) {
        BigDecimal referencia = precoReferencia(request.modelo(), null);
        return analisador.avaliar(request.sinais(), referencia);
    }

    private AnuncioResponse paraResposta(Anuncio anuncio) {
        BigDecimal referencia = precoReferencia(anuncio.getModelo(), anuncio.getId());
        return AnuncioResponse.de(anuncio, analisador.avaliar(anuncio.sinais(), referencia));
    }

    /**
     * Preço de referência do modelo: a mediana dos outros anúncios cadastrados.
     * Usamos mediana e não média porque um golpe com preço absurdo não puxa a mediana.
     * Com poucos anúncios ainda, usa o valor do application.properties.
     */
    BigDecimal precoReferencia(Modelo modelo, Long ignorarId) {
        if (modelo == null) {
            return null;
        }
        List<BigDecimal> precos = repository.findByModelo(modelo).stream()
                .filter(a -> !Objects.equals(a.getId(), ignorarId))
                .map(Anuncio::getPreco)
                .sorted()
                .toList();

        if (precos.size() < MINIMO_PARA_MEDIANA) {
            return modelo == Modelo.OPALA ? referenciaOpala : referenciaChevette;
        }
        int meio = precos.size() / 2;
        if (precos.size() % 2 == 1) {
            return precos.get(meio);
        }
        return precos.get(meio - 1).add(precos.get(meio))
                .divide(BigDecimal.TWO, 2, RoundingMode.HALF_UP);
    }

    private Anuncio buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Anúncio " + id + " não encontrado"));
    }
}
