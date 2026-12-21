package com.radarclassicos.risco;

import java.math.BigDecimal;
import java.util.List;

/**
 * Resultado da análise: nota de 0 a 100, nível (cor) e os motivos que somaram pontos.
 */
public record ResultadoAnalise(
        int score,
        NivelRisco nivel,
        List<String> motivos,
        BigDecimal precoReferencia
) {
}
