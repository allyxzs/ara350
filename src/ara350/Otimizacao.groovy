package ara350

/**
 * Otimização convexa: descida de gradiente com passo 1/L,
 * gradiente projetado, proximal (soft-thresholding), subgradiente,
 * condições KKT e dualidade de Lagrange.
 */
class Otimizacao {

    /**
     * Descida de gradiente em f(x) = (1/2)(x1² + kappa*x2²),
     * gradiente L-Lipschitz com L = kappa, passo 1/L.
     * Devolve [iteracoes, x1, x2] ao atingir ||x|| < tolerancia.
     */
    static double[] descidaGradienteQuadratica(double kappa, double[] x0,
                                               double tolerancia = 1e-6, int maxIter = 100000) {
        double x1 = x0[0]
        double x2 = x0[1]
        double passo = 1.0d / kappa
        int iter = 0
        while (Math.sqrt(x1 * x1 + x2 * x2) >= tolerancia && iter < maxIter) {
            x1 -= passo * x1
            x2 -= passo * kappa * x2
            iter++
        }
        return [iter, x1, x2] as double[]
    }

    /**
     * Gradiente projetado para min (1/2)||x-alvo||² sobre uma caixa:
     * x <- P_caixa(x - passo*(x-alvo)), passo em (0,2).
     * Devolve [iteracoes, x1, x2].
     */
    static double[] gradienteProjetadoCaixa(double[] alvo, double[] inferior, double[] superior,
                                            double passo = 0.5d, double tolerancia = 1e-12) {
        double[] x = [0.0d, 0.0d] as double[]
        int iter = 0
        while (iter < 10000) {
            double[] grad = Geometria.diferenca(x, alvo)
            double[] proximo = Geometria.projecaoCaixa(
                    Geometria.diferenca(x, Geometria.escala(passo, grad)), inferior, superior)
            double mudanca = Geometria.norma(Geometria.diferenca(proximo, x))
            x = proximo
            iter++
            if (mudanca < tolerancia) break
        }
        return [iter, x[0], x[1]] as double[]
    }

    /** Proximal de lambda*|.| : soft-thresholding S_lambda(x). */
    static double softThreshold(double x, double lambda) {
        if (x > lambda) return x - lambda
        if (x < -lambda) return x + lambda
        return 0.0d
    }

    /**
     * Método do ponto proximal (ISTA) para
     * min (1/2)(x-alvo)² + lambda*|x|, cuja solução é S_lambda(alvo).
     * Devolve [iteracoes, x].
     */
    static double[] proximalAbs(double alvo, double lambda, double passo = 0.5d,
                                double tolerancia = 1e-12) {
        double x = 0.0d
        int iter = 0
        while (iter < 10000) {
            double proximo = softThreshold(x - passo * (x - alvo), passo * lambda)
            double mudanca = Math.abs(proximo - x)
            x = proximo
            iter++
            if (mudanca < tolerancia) break
        }
        return [iter, x] as double[]
    }

    /** Subdiferencial de |x|: {sinal(x)} se x != 0; [-1,1] se x = 0. */
    static double[] subdiferencialAbs(double x) {
        if (x > 0.0d) return [1.0d, 1.0d] as double[]
        if (x < 0.0d) return [-1.0d, -1.0d] as double[]
        return [-1.0d, 1.0d] as double[]
    }

    /**
     * KKT do problema min (1/2)[(x-2)² + (y-2)²] s.a. x + y <= 2, x,y >= 0.
     * Solução (1,1) (projeção de (2,2) no semi-espaço), multiplicador
     * lambda = 1. Devolve [x, y, lambda, residuoEstacionaridade,
     * folgaComplementar].
     */
    static double[] kktExemplo() {
        double[] solucao = Geometria.projecaoSemiespaco(
                [2.0d, 2.0d] as double[], [1.0d, 1.0d] as double[], 2.0d)
        double lambda = 1.0d
        // gradiente f = (x-2, y-2); estacionaridade: grad + lambda*(1,1) = 0
        double rx = (solucao[0] - 2.0d) + lambda
        double ry = (solucao[1] - 2.0d) + lambda
        double residuo = Math.sqrt(rx * rx + ry * ry)
        double folga = lambda * (solucao[0] + solucao[1] - 2.0d)
        return [solucao[0], solucao[1], lambda, residuo, folga] as double[]
    }

    // ---------- dualidade de Lagrange ----------

    /** Função dual de min (1/2)x² s.a. 1-x <= 0: g(lambda) = lambda - lambda²/2. */
    static double dualLagrange(double lambda) {
        return lambda - lambda * lambda / 2.0d
    }

    /**
     * Maximiza g em [0,3] por seção áurea (determinístico).
     * Devolve [lambda*, g(lambda*)]; o primal ótimo vale 1/2 (x*=1),
     * logo o gap de dualidade é 1/2 - g(lambda*) ~ 0.
     */
    static double[] maximizaDual(int iteracoes = 200) {
        double a = 0.0d
        double b = 3.0d
        double invPhi = (Math.sqrt(5.0d) - 1.0d) / 2.0d
        double c = b - invPhi * (b - a)
        double d = a + invPhi * (b - a)
        for (int i = 0; i < iteracoes; i++) {
            if (dualLagrange(c) < dualLagrange(d)) {
                a = c
                c = d
                d = a + invPhi * (b - a)
            } else {
                b = d
                d = c
                c = b - invPhi * (b - a)
            }
        }
        double lambda = (a + b) / 2.0d
        return [lambda, dualLagrange(lambda)] as double[]
    }
}
