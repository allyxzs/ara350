package ara350

/**
 * Testes do ARA 350 — harness próprio, sem framework externo.
 * Valores conferidos à mão; tolerância padrão 1e-9.
 */
class TestAra350 {

    static int total = 0
    static int falhas = 0

    static void check(String nome, boolean condicao) {
        total++
        if (!condicao) {
            falhas++
            println("FALHOU: " + nome)
        }
    }

    static void aprox(String nome, double obtido, double esperado, double tol = 1e-9) {
        check(nome + " (obtido=" + obtido + ", esperado=" + esperado + ")",
                Math.abs(obtido - esperado) <= tol)
    }

    static void vetorAprox(String nome, double[] obtido, double[] esperado, double tol = 1e-9) {
        boolean ok = obtido.length == esperado.length
        if (ok) {
            for (int i = 0; i < obtido.length; i++) {
                if (Math.abs(obtido[i] - esperado[i]) > tol) ok = false
            }
        }
        check(nome, ok)
    }

    static void main(String[] args) {
        // ---------- combinações e envoltório ----------
        vetorAprox("combinação convexa t=0.25",
                Geometria.combinacaoConvexa([0.0d, 0.0d] as double[], [4.0d, 8.0d] as double[], 0.25d),
                [1.0d, 2.0d] as double[])
        vetorAprox("combinação convexa t=0 é o primeiro ponto",
                Geometria.combinacaoConvexa([1.0d, 2.0d] as double[], [4.0d, 8.0d] as double[], 0.0d),
                [1.0d, 2.0d] as double[])

        List<double[]> pontos = Svg.PONTOS_DEMO
        List<double[]> casco = Geometria.envoltoria(pontos)
        check("envoltório tem 6 vértices", casco.size() == 6)
        aprox("área do envoltório = 18", Geometria.areaPoligono(casco), 18.0d)
        check("envoltório é polígono convexo", Geometria.poligonoConvexo(casco))
        check("ponto interior (2,2) dentro do envoltório",
                Geometria.pontoEmPoligonoConvexo([2.0d, 2.0d] as double[], casco))
        check("ponto (10,10) fora do envoltório",
                !Geometria.pontoEmPoligonoConvexo([10.0d, 10.0d] as double[], casco))
        check("vértice (5,2) no bordo conta como dentro",
                Geometria.pontoEmPoligonoConvexo([5.0d, 2.0d] as double[], casco))

        List<double[]> quadrado = [[0.0d, 0.0d] as double[], [1.0d, 0.0d] as double[], [1.0d, 1.0d] as double[], [0.0d, 1.0d] as double[]] as List<double[]>
        check("quadrado é convexo", Geometria.poligonoConvexo(quadrado))
        aprox("área do quadrado unitário", Geometria.areaPoligono(quadrado), 1.0d)
        List<double[]> seta = [[0.0d, 0.0d] as double[], [2.0d, 1.0d] as double[], [0.0d, 2.0d] as double[], [1.0d, 1.0d] as double[]] as List<double[]>
        check("seta (côncava) não é convexa", !Geometria.poligonoConvexo(seta))
        List<double[]> triangulo = [[0.0d, 0.0d] as double[], [4.0d, 0.0d] as double[], [0.0d, 3.0d] as double[]] as List<double[]>
        check("envoltório de triângulo tem 3 vértices",
                Geometria.envoltoria(triangulo).size() == 3)
        aprox("área do triângulo 4x3/2 = 6",
                Geometria.areaPoligono(Geometria.envoltoria(triangulo)), 6.0d)

        // ---------- Carathéodory ----------
        double[] carat = Geometria.caratheodory([2.0d, 2.0d] as double[], pontos)
        check("Carathéodory encontra decomposição", carat != null)
        aprox("coeficientes somam 1", carat[3] + carat[4] + carat[5], 1.0d)
        check("coeficientes não-negativos", carat[3] >= 0 && carat[4] >= 0 && carat[5] >= 0)
        double[] reconstruido = Geometria.soma(
                Geometria.escala(carat[3], pontos[(int) carat[0]]),
                Geometria.soma(Geometria.escala(carat[4], pontos[(int) carat[1]]),
                        Geometria.escala(carat[5], pontos[(int) carat[2]])))
        vetorAprox("reconstrução de (2,2)", reconstruido, [2.0d, 2.0d] as double[])
        aprox("coeficiente de (0,0) = 0.375", carat[3], 0.375d)
        aprox("coeficiente de (4,0) = 0.125", carat[4], 0.125d)
        aprox("coeficiente de (3,4) = 0.5", carat[5], 0.5d)
        check("ponto fora do envoltório não tem decomposição",
                Geometria.caratheodory([10.0d, 10.0d] as double[], pontos) == null)

        // ---------- funções convexas ----------
        check("x² é convexa (secante)",
                Funcoes.convexaPelaSecante({ double x -> x * x }, -2.0d, 2.0d))
        check("e^x é convexa (secante)",
                Funcoes.convexaPelaSecante({ double x -> Math.exp(x) }, -2.0d, 2.0d))
        check("|x| é convexa (secante)",
                Funcoes.convexaPelaSecante({ double x -> Math.abs(x) }, -2.0d, 2.0d))
        check("x³ não é convexa em [-1,1]",
                !Funcoes.convexaPelaSecante({ double x -> x * x * x }, -1.0d, 1.0d))
        check("sqrt não é convexa em [0,4]",
                !Funcoes.convexaPelaSecante({ double x -> Math.sqrt(x) }, 0.0d, 4.0d))
        aprox("segunda derivada de x² = 2",
                Funcoes.segundaDerivada({ double x -> x * x }, 0.7d), 2.0d, 1e-6)
        aprox("segunda derivada de e^x em 0 = 1",
                Funcoes.segundaDerivada({ double x -> Math.exp(x) }, 0.0d), 1.0d, 1e-6)
        check("segunda derivada de x³ em -0.5 é negativa",
                Funcoes.segundaDerivada({ double x -> x * x * x }, -0.5d) < 0.0d)

        // ---------- Jensen ----------
        List<Double> valores = [1.0d, 2.0d, 4.0d, 8.0d]
        aprox("média aritmética de 1,2,4,8 = 3.75", Funcoes.mediaAritmetica(valores), 3.75d)
        aprox("média geométrica de 1,2,4,8 = 64^(1/4)",
                Funcoes.mediaGeometrica(valores), Math.pow(64.0d, 0.25d))
        check("AM >= GM", Funcoes.mediaAritmetica(valores) >= Funcoes.mediaGeometrica(valores))
        double[] j = Funcoes.jensen({ double x -> x * x }, [1.0d, 2.0d, 3.0d])
        aprox("Jensen x²: (média)² = 4", j[0], 4.0d)
        aprox("Jensen x²: média dos quadrados = 14/3", j[1], 14.0d / 3.0d)
        check("Jensen: f(média) <= média de f", j[0] <= j[1])

        // ---------- conjugadas e Fenchel-Young ----------
        aprox("conjugada de x²/2 em 3 = 4.5", Funcoes.conjugadaQuadratica(3.0d), 4.5d)
        aprox("conjugada de x²/2 em 0 = 0", Funcoes.conjugadaQuadratica(0.0d), 0.0d)
        aprox("conjugada de e^x em 2 = 2 ln 2 - 2",
                Funcoes.conjugadaExp(2.0d), 2.0d * Math.log(2.0d) - 2.0d)
        aprox("conjugada de e^x em 1 = -1", Funcoes.conjugadaExp(1.0d), -1.0d)
        aprox("conjugada de e^x em 0 = 0", Funcoes.conjugadaExp(0.0d), 0.0d)
        check("conjugada de e^x em -1 = +infinito",
                Funcoes.conjugadaExp(-1.0d) == Double.POSITIVE_INFINITY)
        aprox("conjugada de |x| em 0.5 = 0", Funcoes.conjugadaAbs(0.5d), 0.0d)
        aprox("conjugada de |x| em 1 = 0", Funcoes.conjugadaAbs(1.0d), 0.0d)
        check("conjugada de |x| em 2 = +infinito",
                Funcoes.conjugadaAbs(2.0d) == Double.POSITIVE_INFINITY)
        aprox("Fenchel-Young igualdade (x²/2, x=y=2)",
                Funcoes.folgaFenchelYoung(2.0d, Funcoes.conjugadaQuadratica(2.0d), 2.0d, 2.0d), 0.0d)
        aprox("Fenchel-Young igualdade (e^x, x=ln2, y=2)",
                Funcoes.folgaFenchelYoung(2.0d, Funcoes.conjugadaExp(2.0d), Math.log(2.0d), 2.0d), 0.0d)
        check("Fenchel-Young folga positiva fora do subgradiente",
                Funcoes.folgaFenchelYoung(0.5d, Funcoes.conjugadaQuadratica(3.0d), 1.0d, 3.0d) > 0.0d)

        // ---------- projeções ----------
        vetorAprox("projeção na bola r=2 de (3,4)",
                Geometria.projecaoBola([3.0d, 4.0d] as double[], [0.0d, 0.0d] as double[], 2.0d),
                [1.2d, 1.6d] as double[])
        vetorAprox("ponto dentro da bola projeta nele mesmo",
                Geometria.projecaoBola([1.0d, 1.0d] as double[], [0.0d, 0.0d] as double[], 2.0d),
                [1.0d, 1.0d] as double[])
        vetorAprox("projeção na caixa de (5,-2)",
                Geometria.projecaoCaixa([5.0d, -2.0d] as double[],
                        [-1.0d, 0.0d] as double[], [2.0d, 3.0d] as double[]),
                [2.0d, 0.0d] as double[])
        vetorAprox("projeção no semi-espaço x+y<=1 de (2,2)",
                Geometria.projecaoSemiespaco([2.0d, 2.0d] as double[],
                        [1.0d, 1.0d] as double[], 1.0d),
                [0.5d, 0.5d] as double[])
        vetorAprox("ponto viável no semi-espaço projeta nele mesmo",
                Geometria.projecaoSemiespaco([0.0d, 0.0d] as double[],
                        [1.0d, 1.0d] as double[], 1.0d),
                [0.0d, 0.0d] as double[])
        double[] pSimplexo = Geometria.projecaoSimplexo([0.2d, 0.5d, 0.9d] as double[])
        vetorAprox("projeção no simplexo de (0.2,0.5,0.9)", pSimplexo,
                [0.0d, 0.3d, 0.7d] as double[])
        aprox("projeção no simplexo soma 1", pSimplexo[0] + pSimplexo[1] + pSimplexo[2], 1.0d)
        vetorAprox("projeção no simplexo de (2,0,0) é (1,0,0)",
                Geometria.projecaoSimplexo([2.0d, 0.0d, 0.0d] as double[]),
                [1.0d, 0.0d, 0.0d] as double[])
        vetorAprox("projeção no simplexo da origem é o centroide",
                Geometria.projecaoSimplexo([0.0d, 0.0d, 0.0d] as double[]),
                [1.0d / 3.0d, 1.0d / 3.0d, 1.0d / 3.0d] as double[])

        // caracterização variacional e não-expansividade
        double[] xBola = [3.0d, 4.0d] as double[]
        double[] pBola = Geometria.projecaoBola(xBola, [0.0d, 0.0d] as double[], 2.0d)
        List<double[]> amostraBola = [[0.0d, 0.0d] as double[], [2.0d, 0.0d] as double[], [0.0d, 2.0d] as double[],
                                      [-2.0d, 0.0d] as double[], [0.0d, -2.0d] as double[], [1.0d, 1.0d] as double[]] as List<double[]>
        check("caracterização variacional da projeção na bola",
                Geometria.caracterizacaoVariacional(xBola, pBola, amostraBola))
        double[] outro = Geometria.projecaoBola([-4.0d, 1.0d] as double[],
                [0.0d, 0.0d] as double[], 2.0d)
        check("projeção é não-expansiva",
                Geometria.norma(Geometria.diferenca(pBola, outro)) <=
                        Geometria.norma(Geometria.diferenca(xBola, [-4.0d, 1.0d] as double[])) + 1e-9)
        vetorAprox("projeção é idempotente",
                Geometria.projecaoBola(pBola, [0.0d, 0.0d] as double[], 2.0d), pBola)

        // ---------- suporte e separação ----------
        aprox("suporte da bola r=2 em (3,4) = 2*5 = 10",
                Geometria.suporteBola([3.0d, 4.0d] as double[], [0.0d, 0.0d] as double[], 2.0d), 10.0d)
        aprox("suporte da caixa em (1,-2) = 2",
                Geometria.suporteCaixa([1.0d, -2.0d] as double[],
                        [-1.0d, 0.0d] as double[], [2.0d, 3.0d] as double[]), 2.0d)
        List<double[]> conjA = [[-1.0d, -1.0d] as double[], [1.0d, -1.0d] as double[], [1.0d, 1.0d] as double[], [-1.0d, 1.0d] as double[]] as List<double[]>
        List<double[]> conjB = [[3.0d, -1.0d] as double[], [5.0d, -1.0d] as double[], [5.0d, 1.0d] as double[], [3.0d, 1.0d] as double[]] as List<double[]>
        double[] sep = Geometria.separacao(conjA, conjB)
        check("conjuntos disjuntos são separáveis", sep != null)
        aprox("normal separadora é (1,0): nx", sep[0], 1.0d)
        aprox("normal separadora é (1,0): ny", sep[1], 0.0d)
        aprox("hiperplano separador x = 2", sep[2], 2.0d)
        aprox("sup em A = 1", sep[3], 1.0d)
        aprox("inf em B = 3", sep[4], 3.0d)
        check("conjuntos sobrepostos não separam nessa direção",
                Geometria.separacao(conjA, conjA.collect { double[] p ->
                    [p[0] + 0.5d, p[1]] as double[]
                }) == null)

        // ---------- otimização ----------
        double[] bem = Otimizacao.descidaGradienteQuadratica(2.0d, [1.0d, 1.0d] as double[])
        check("gradiente kappa=2: 20 iterações", (int) bem[0] == 20)
        check("gradiente kappa=2 converge", Math.sqrt(bem[1] * bem[1] + bem[2] * bem[2]) < 1e-6)
        double[] mal = Otimizacao.descidaGradienteQuadratica(100.0d, [1.0d, 1.0d] as double[])
        check("gradiente kappa=100: 1375 iterações", (int) mal[0] == 1375)
        check("mal condicionada demora muito mais", mal[0] > 50.0d * bem[0])

        double[] gp = Otimizacao.gradienteProjetadoCaixa([5.0d, -2.0d] as double[],
                [-1.0d, 0.0d] as double[], [2.0d, 3.0d] as double[])
        aprox("gradiente projetado x = 2", gp[1], 2.0d, 1e-9)
        aprox("gradiente projetado y = 0", gp[2], 0.0d, 1e-9)

        aprox("soft-threshold S_0.5(1.2) = 0.7", Otimizacao.softThreshold(1.2d, 0.5d), 0.7d)
        aprox("soft-threshold S_0.5(0.3) = 0", Otimizacao.softThreshold(0.3d, 0.5d), 0.0d)
        aprox("soft-threshold S_0.5(-2) = -1.5", Otimizacao.softThreshold(-2.0d, 0.5d), -1.5d)
        double[] prox = Otimizacao.proximalAbs(3.0d, 0.5d)
        aprox("proximal converge para 2.5", prox[1], 2.5d, 1e-9)
        double[] proxZero = Otimizacao.proximalAbs(0.3d, 0.5d)
        aprox("proximal com alvo pequeno converge para 0", proxZero[1], 0.0d, 1e-9)

        double[] sub0 = Otimizacao.subdiferencialAbs(0.0d)
        check("subdiferencial de |x| em 0 é [-1,1]", sub0[0] == -1.0d && sub0[1] == 1.0d)
        check("0 pertence ao subdiferencial em 0 (mínimo)", sub0[0] <= 0.0d && 0.0d <= sub0[1])
        double[] subPos = Otimizacao.subdiferencialAbs(2.0d)
        check("subdiferencial de |x| em 2 é {1}", subPos[0] == 1.0d && subPos[1] == 1.0d)

        // ---------- KKT e dualidade ----------
        double[] kkt = Otimizacao.kktExemplo()
        aprox("KKT solução x = 1", kkt[0], 1.0d)
        aprox("KKT solução y = 1", kkt[1], 1.0d)
        aprox("KKT lambda = 1", kkt[2], 1.0d)
        aprox("KKT resíduo de estacionaridade = 0", kkt[3], 0.0d)
        aprox("KKT folga complementar = 0", kkt[4], 0.0d)
        check("KKT lambda >= 0 (dual viável)", kkt[2] >= 0.0d)

        aprox("dual g(1) = 1/2", Otimizacao.dualLagrange(1.0d), 0.5d)
        aprox("dual g(0) = 0", Otimizacao.dualLagrange(0.0d), 0.0d)
        double[] dual = Otimizacao.maximizaDual()
        aprox("lambda* do dual = 1", dual[0], 1.0d, 1e-7)
        aprox("g(lambda*) = 1/2 (gap zero)", dual[1], 0.5d, 1e-9)
        check("dualidade fraca: g(lambda) <= primal para todo lambda",
                [0.0d, 0.5d, 1.5d, 3.0d].every { double l -> Otimizacao.dualLagrange(l) <= 0.5d + 1e-12 })

        // ---------- normas duais ----------
        double[] y = [1.0d, -2.0d, 3.0d] as double[]
        aprox("||y||_1 = 6", Funcoes.norma1(y), 6.0d)
        aprox("||y||_inf = 3", Funcoes.normaInfinito(y), 3.0d)
        aprox("||(3,4)||_2 = 5", Funcoes.norma2([3.0d, 4.0d] as double[]), 5.0d)
        aprox("sup na bola l1 = ||y||_inf = 3", Funcoes.supBolaL1(y), 3.0d)
        aprox("sup na bola linf = ||y||_1 = 6", Funcoes.supBolaLInfinito(y), 6.0d)
        check("Cauchy-Schwarz: <x,y> <= ||x||_2 ||y||_2",
                Geometria.produtoInterno([1.0d, 2.0d] as double[], [3.0d, -1.0d] as double[]) <=
                        Funcoes.norma2([1.0d, 2.0d] as double[]) *
                                Funcoes.norma2([3.0d, -1.0d] as double[]) + 1e-9)

        // ---------- grafico.svg determinístico ----------
        String svg = Svg.grafico()
        check("grafico.svg termina com quebra de linha", svg.endsWith("\n"))
        check("grafico.svg é determinístico", svg == Svg.grafico())
        File arquivo = new File("assets/grafico.svg")
        check("assets/grafico.svg existe", arquivo.exists())
        if (arquivo.exists()) {
            check("assets/grafico.svg confere byte a byte com o gerador",
                    arquivo.getText("UTF-8") == svg)
        }

        println(total - falhas + "/" + total + " testes passaram")
        if (falhas > 0) System.exit(1)
    }
}
