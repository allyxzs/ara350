package ara350

/**
 * Funções convexas de uma variável: teste da secante, derivada
 * segunda numérica, Jensen, conjugada de Legendre-Fenchel,
 * desigualdade de Fenchel-Young e normas duais.
 */
class Funcoes {

    /**
     * Teste da secante (definição): f(tx+(1-t)y) <= t f(x) + (1-t) f(y)
     * numa grade de pontos do intervalo [a,b] e pesos t.
     */
    static boolean convexaPelaSecante(Closure<Double> f, double a, double b) {
        int grade = 21
        double[] ts = [0.25d, 0.5d, 0.75d] as double[]
        for (int i = 0; i < grade; i++) {
            double x = a + (b - a) * i / (grade - 1)
            for (int j = 0; j < grade; j++) {
                double y = a + (b - a) * j / (grade - 1)
                for (double t : ts) {
                    double lhs = f.call(t * x + (1.0d - t) * y)
                    double rhs = t * f.call(x) + (1.0d - t) * f.call(y)
                    if (lhs > rhs + 1e-9) return false
                }
            }
        }
        return true
    }

    /** Derivada segunda numérica centrada: (f(x+h)-2f(x)+f(x-h))/h². */
    static double segundaDerivada(Closure<Double> f, double x, double h = 1e-3) {
        return (f.call(x + h) - 2.0d * f.call(x) + f.call(x - h)) / (h * h)
    }

    /** Média aritmética. */
    static double mediaAritmetica(List<Double> valores) {
        double s = 0.0d
        for (double v : valores) s += v
        return s / valores.size()
    }

    /** Média geométrica (valores positivos). */
    static double mediaGeometrica(List<Double> valores) {
        double s = 0.0d
        for (double v : valores) s += Math.log(v)
        return Math.exp(s / valores.size())
    }

    /**
     * Jensen para f convexa: f(média) <= média de f.
     * Devolve [f(média), média de f].
     */
    static double[] jensen(Closure<Double> f, List<Double> valores) {
        double media = mediaAritmetica(valores)
        double mediaF = 0.0d
        for (double v : valores) mediaF += f.call(v)
        mediaF /= valores.size()
        return [f.call(media), mediaF] as double[]
    }

    // ---------- conjugada de Legendre-Fenchel ----------

    /** f(x) = x²/2  =>  f*(y) = y²/2 (autoconjugada). */
    static double conjugadaQuadratica(double y) {
        return y * y / 2.0d
    }

    /**
     * f(x) = e^x  =>  f*(y) = y ln y - y para y > 0;
     * f*(0) = 0 (supremo não atingido) e f*(y) = +infinito para y < 0.
     */
    static double conjugadaExp(double y) {
        if (y < 0.0d) return Double.POSITIVE_INFINITY
        if (y == 0.0d) return 0.0d
        return y * Math.log(y) - y
    }

    /** f(x) = |x|  =>  f* é o indicador de [-1,1]: 0 dentro, +inf fora. */
    static double conjugadaAbs(double y) {
        return Math.abs(y) <= 1.0d ? 0.0d : Double.POSITIVE_INFINITY
    }

    /**
     * Folga de Fenchel-Young: f(x) + f*(y) - x*y >= 0,
     * com igualdade sse y é subgradiente de f em x.
     */
    static double folgaFenchelYoung(double fx, double fEstrelaY, double x, double y) {
        return fx + fEstrelaY - x * y
    }

    // ---------- normas e normas duais ----------

    static double norma1(double[] v) {
        double s = 0.0d
        for (double x : v) s += Math.abs(x)
        return s
    }

    static double norma2(double[] v) {
        return Geometria.norma(v)
    }

    static double normaInfinito(double[] v) {
        double m = 0.0d
        for (double x : v) m = Math.max(m, Math.abs(x))
        return m
    }

    /**
     * sup { <x,y> : ||x||_1 <= 1 } = ||y||_infinito
     * (a norma dual de l1 é l-infinito), atingido num vértice ±e_i.
     */
    static double supBolaL1(double[] y) {
        double melhor = Double.NEGATIVE_INFINITY
        for (int i = 0; i < y.length; i++) {
            melhor = Math.max(melhor, Math.abs(y[i]))
        }
        return melhor
    }

    /**
     * sup { <x,y> : ||x||_infinito <= 1 } = ||y||_1
     * (a norma dual de l-infinito é l1), atingido em x = sinal(y).
     */
    static double supBolaLInfinito(double[] y) {
        double s = 0.0d
        for (int i = 0; i < y.length; i++) {
            double sinal = y[i] >= 0 ? 1.0d : -1.0d
            s += sinal * y[i]
        }
        return s
    }
}
