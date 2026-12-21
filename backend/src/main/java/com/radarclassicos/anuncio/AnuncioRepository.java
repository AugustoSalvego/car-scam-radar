package com.radarclassicos.anuncio;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * O Spring Data cria a implementação sozinho: save, findAll, findById, delete...
 * Métodos como findByModelo viram SQL a partir do nome.
 */
public interface AnuncioRepository extends JpaRepository<Anuncio, Long> {

    List<Anuncio> findByModelo(Modelo modelo);
}
