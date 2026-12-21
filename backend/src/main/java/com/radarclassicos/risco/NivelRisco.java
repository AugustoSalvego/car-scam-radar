package com.radarclassicos.risco;

public enum NivelRisco {

    /** 0 a 29 pontos: pode ir atrás. */
    BAIXO,

    /** 30 a 59 pontos: vá com cuidado e confira tudo. */
    MEDIO,

    /** 60 pontos ou mais: pula para o próximo anúncio. */
    ALTO;

    public static NivelRisco deScore(int score) {
        if (score >= 60) {
            return ALTO;
        }
        if (score >= 30) {
            return MEDIO;
        }
        return BAIXO;
    }
}
