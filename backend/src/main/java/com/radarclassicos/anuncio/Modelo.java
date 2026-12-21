package com.radarclassicos.anuncio;

/**
 * Modelos que o radar acompanha, com os anos em que foram fabricados no Brasil.
 * Um anúncio com ano fora desse intervalo é um sinal forte de erro ou golpe.
 */
public enum Modelo {

    OPALA("Opala", 1968, 1992),
    CHEVETTE("Chevette", 1973, 1993);

    private final String nome;
    private final int primeiroAno;
    private final int ultimoAno;

    Modelo(String nome, int primeiroAno, int ultimoAno) {
        this.nome = nome;
        this.primeiroAno = primeiroAno;
        this.ultimoAno = ultimoAno;
    }

    public String getNome() {
        return nome;
    }

    public int getPrimeiroAno() {
        return primeiroAno;
    }

    public int getUltimoAno() {
        return ultimoAno;
    }

    public boolean foiFabricadoEm(int ano) {
        return ano >= primeiroAno && ano <= ultimoAno;
    }
}
