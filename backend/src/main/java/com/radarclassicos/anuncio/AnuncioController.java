package com.radarclassicos.anuncio;

import com.radarclassicos.anuncio.dto.AnuncioRequest;
import com.radarclassicos.anuncio.dto.AnuncioResponse;
import com.radarclassicos.risco.ResultadoAnalise;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints REST. O controller só recebe a requisição e repassa para o service.
 *
 * GET    /api/anuncios          lista todos com a análise de risco
 * GET    /api/anuncios/{id}     um anúncio
 * POST   /api/anuncios          cadastra
 * PUT    /api/anuncios/{id}     atualiza
 * DELETE /api/anuncios/{id}     remove
 * POST   /api/anuncios/simular  calcula o risco sem salvar
 */
@RestController
@RequestMapping("/api/anuncios")
public class AnuncioController {

    private final AnuncioService service;

    public AnuncioController(AnuncioService service) {
        this.service = service;
    }

    @GetMapping
    public List<AnuncioResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public AnuncioResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AnuncioResponse criar(@Valid @RequestBody AnuncioRequest request) {
        return service.criar(request);
    }

    @PutMapping("/{id}")
    public AnuncioResponse atualizar(@PathVariable Long id, @Valid @RequestBody AnuncioRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }

    /** Sem @Valid de propósito: é uma prévia, funciona mesmo com o formulário pela metade. */
    @PostMapping("/simular")
    public ResultadoAnalise simular(@RequestBody AnuncioRequest request) {
        return service.simular(request);
    }
}
