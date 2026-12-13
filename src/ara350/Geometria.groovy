package ara350

/**
 * Conjuntos convexos no plano e em R^n: combinações convexas,
 * envoltório convexo (monotone chain de Andrew), Carathéodory,
 * projeções euclidianas, função suporte e separação.
 * Pontos são double[]; tolerância padrão 1e-9.
 */
class Geometria {

    static final double TOL = 1e-9

    // ---------- álgebra vetorial básica ----------

    static double produtoInterno(double[] a, double[] b) {
        double s = 0.0d
        for (int i = 0; i < a.length; i++) s += a[i] * b[i]
        return s
    }

    static double norma(double[] a) {
        return Math.sqrt(produtoInterno(a, a))
    }

    static double[] soma(double[] a, double[] b) {
        double[] r = new double[a.length]
        for (int i = 0; i < a.length; i++) r[i] = a[i] + b[i]
        return r
    }

    static double[] diferenca(double[] a, double[] b) {
        double[] r = new double[a.length]
        for (int i = 0; i < a.length; i++) r[i] = a[i] - b[i]
        return r
    }

    static double[] escala(double t, double[] a) {
        double[] r = new double[a.length]
        for (int i = 0; i < a.length; i++) r[i] = t * a[i]
        return r
    }

    /** Combinação convexa (1-t)*a + t*b, com t em [0,1]. */
    static double[] combinacaoConvexa(double[] a, double[] b, double t) {
        return soma(escala(1.0d - t, a), escala(t, b))
    }

    // ---------- envoltório convexo 2D ----------

    private static double cruz(double[] o, double[] a, double[] b) {
        return (a[0] - o[0]) * (b[1] - o[1]) - (a[1] - o[1]) * (b[0] - o[0])
    }

    /**
     * Envoltório convexo por monotone chain: vértices em sentido
     * anti-horário, sem repetir o primeiro, sem pontos colineares
     * no bordo (cruz <= 0 descarta).
     */
    static List<double[]> envoltoria(List<double[]> pontos) {
        List<double[]> pts = new ArrayList<>(pontos)
        pts.sort { double[] a, double[] b ->
            a[0] != b[0] ? (a[0] < b[0] ? -1 : 1) : (a[1] < b[1] ? -1 : (a[1] > b[1] ? 1 : 0))
        }
        // remove duplicados
        List<double[]> unicos = []
        for (double[] p : pts) {
            if (unicos.isEmpty() || unicos[-1][0] != p[0] || unicos[-1][1] != p[1]) unicos.add(p)
        }
        if (unicos.size() <= 1) return unicos
        List<double[]> inferior = []
        for (double[] p : unicos) {
            while (inferior.size() >= 2 && cruz(inferior[-2], inferior[-1], p) <= 0.0d) {
                inferior.remove(inferior.size() - 1)
            }
            inferior.add(p)
        }
        List<double[]> superior = []
        for (int i = unicos.size() - 1; i >= 0; i--) {
            double[] p = unicos[i]
            while (superior.size() >= 2 && cruz(superior[-2], superior[-1], p) <= 0.0d) {
                superior.remove(superior.size() - 1)
            }
            superior.add(p)
        }
        inferior.remove(inferior.size() - 1)
        superior.remove(superior.size() - 1)
        inferior.addAll(superior)
        return inferior
    }

    /** Área (positiva) de um polígono simples pela fórmula do cadarço. */
    static double areaPoligono(List<double[]> poligono) {
        double s = 0.0d
        int n = poligono.size()
        for (int i = 0; i < n; i++) {
            double[] a = poligono[i]
            double[] b = poligono[(i + 1) % n]
            s += a[0] * b[1] - b[0] * a[1]
        }
        return Math.abs(s) / 2.0d
    }

    /** Verdadeiro se o polígono (vértices em ordem) é convexo. */
    static boolean poligonoConvexo(List<double[]> poligono) {
        int n = poligono.size()
        if (n < 3) return false
        int sinal = 0
        for (int i = 0; i < n; i++) {
            double c = cruz(poligono[i], poligono[(i + 1) % n], poligono[(i + 2) % n])
            if (Math.abs(c) > TOL) {
                int s = c > 0 ? 1 : -1
                if (sinal == 0) sinal = s
                else if (s != sinal) return false
            }
        }
        return true
    }

    /** Ponto dentro (ou no bordo) de polígono convexo anti-horário. */
    static boolean pontoEmPoligonoConvexo(double[] p, List<double[]> poligono) {
        int n = poligono.size()
        for (int i = 0; i < n; i++) {
            if (cruz(poligono[i], poligono[(i + 1) % n], p) < -TOL) return false
        }
        return true
    }

    /**
     * Carathéodory em R²: se p está no envoltório convexo dos pontos,
     * devolve [i, j, k, alfa, beta, gama] com p = alfa*P_i + beta*P_j
     * + gama*P_k, coeficientes >= 0 somando 1; senão null.
     */
    static double[] caratheodory(double[] p, List<double[]> pontos) {
        int n = pontos.size()
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                for (int k = j + 1; k < n; k++) {
                    double[] a = pontos[i]
                    double[] b = pontos[j]
                    double[] c = pontos[k]
                    double det = (b[1] - c[1]) * (a[0] - c[0]) + (c[0] - b[0]) * (a[1] - c[1])
                    if (Math.abs(det) < TOL) continue
                    double alfa = ((b[1] - c[1]) * (p[0] - c[0]) + (c[0] - b[0]) * (p[1] - c[1])) / det
                    double beta = ((c[1] - a[1]) * (p[0] - c[0]) + (a[0] - c[0]) * (p[1] - c[1])) / det
                    double gama = 1.0d - alfa - beta
                    if (alfa >= -TOL && beta >= -TOL && gama >= -TOL) {
                        return [i, j, k,
                                Math.max(0.0d, alfa), Math.max(0.0d, beta), Math.max(0.0d, gama)] as double[]
                    }
                }
            }
        }
        return null
    }

    // ---------- projeções euclidianas ----------

    /** Projeção sobre a bola fechada de centro c e raio r. */
    static double[] projecaoBola(double[] x, double[] centro, double raio) {
        double[] d = diferenca(x, centro)
        double n = norma(d)
        if (n <= raio) return x.clone() as double[]
        return soma(centro, escala(raio / n, d))
    }

    /** Projeção sobre a caixa [inferior, superior] coordenada a coordenada. */
    static double[] projecaoCaixa(double[] x, double[] inferior, double[] superior) {
        double[] r = new double[x.length]
        for (int i = 0; i < x.length; i++) {
            r[i] = Math.min(superior[i], Math.max(inferior[i], x[i]))
        }
        return r
    }

    /** Projeção sobre o semi-espaço {x : <a,x> <= b}. */
    static double[] projecaoSemiespaco(double[] x, double[] a, double b) {
        double excesso = produtoInterno(a, x) - b
        if (excesso <= 0.0d) return x.clone() as double[]
        return diferenca(x, escala(excesso / produtoInterno(a, a), a))
    }

    /**
     * Projeção exata sobre o simplexo de probabilidade
     * {x >= 0, soma x_i = 1} pelo algoritmo do limiar (theta).
     */
    static double[] projecaoSimplexo(double[] x) {
        int n = x.length
        double[] ordenado = x.clone() as double[]
        Arrays.sort(ordenado)
        // ordenado crescente; percorre do maior para o menor
        double somaAcum = 0.0d
        double theta = 0.0d
        for (int j = 1; j <= n; j++) {
            somaAcum += ordenado[n - j]
            double candidato = (somaAcum - 1.0d) / j
            if (ordenado[n - j] - candidato > 0.0d) theta = candidato
        }
        double[] r = new double[n]
        for (int i = 0; i < n; i++) r[i] = Math.max(0.0d, x[i] - theta)
        return r
    }

    /**
     * Caracterização variacional da projeção: p = P_C(x) sse p em C e
     * <x-p, y-p> <= 0 para todo y em C. Aqui verifica numa amostra.
     */
    static boolean caracterizacaoVariacional(double[] x, double[] p, List<double[]> amostra) {
        double[] d = diferenca(x, p)
        for (double[] y : amostra) {
            if (produtoInterno(d, diferenca(y, p)) > 1e-9) return false
        }
        return true
    }

    // ---------- função suporte e separação ----------

    /** Função suporte da bola: h(u) = <c,u> + r*||u||. */
    static double suporteBola(double[] u, double[] centro, double raio) {
        return produtoInterno(centro, u) + raio * norma(u)
    }

    /** Função suporte da caixa [inferior, superior]. */
    static double suporteCaixa(double[] u, double[] inferior, double[] superior) {
        double s = 0.0d
        for (int i = 0; i < u.length; i++) {
            s += u[i] >= 0 ? u[i] * superior[i] : u[i] * inferior[i]
        }
        return s
    }

    /**
     * Hiperplano separador entre dois conjuntos de pontos disjuntos:
     * direção = diferença dos centroides (normalizada); devolve
     * [nx, ny, c, supA, infB] com <n,a> <= supA < c < infB <= <n,b>,
     * ou null se nessa direção os conjuntos se sobrepõem.
     */
    static double[] separacao(List<double[]> conjuntoA, List<double[]> conjuntoB) {
        double[] ca = centroide(conjuntoA)
        double[] cb = centroide(conjuntoB)
        double[] d = diferenca(cb, ca)
        double n = norma(d)
        if (n < TOL) return null
        double[] normal = escala(1.0d / n, d)
        double supA = Double.NEGATIVE_INFINITY
        for (double[] a : conjuntoA) supA = Math.max(supA, produtoInterno(normal, a))
        double infB = Double.POSITIVE_INFINITY
        for (double[] b : conjuntoB) infB = Math.min(infB, produtoInterno(normal, b))
        if (supA >= infB) return null
        return [normal[0], normal[1], (supA + infB) / 2.0d, supA, infB] as double[]
    }

    static double[] centroide(List<double[]> pontos) {
        int dim = pontos[0].length
        double[] c = new double[dim]
        for (double[] p : pontos) {
            for (int i = 0; i < dim; i++) c[i] += p[i]
        }
        return escala(1.0d / pontos.size(), c)
    }
}
