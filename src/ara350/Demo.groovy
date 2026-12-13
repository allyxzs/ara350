package ara350

/** Demo determinístico do ARA 350 (valores conferidos nos testes). */
class Demo {

    static String curto(double[] p) {
        List<String> partes = []
        for (double v : p) {
            partes.add(v == Math.rint(v) ? Integer.toString((int) v) : Formato.f2(v))
        }
        return "(" + partes.join(",") + ")"
    }

    static String executar() {
        StringBuilder s = new StringBuilder()
        s.append("ARA 350 — Análise Convexa em Groovy\n")
        s.append('"Entre dois pontos, o caminho inteiro."\n')
        s.append("\n")

        // --- conjuntos ---
        List<double[]> pontos = Svg.PONTOS_DEMO
        List<double[]> casco = Geometria.envoltoria(pontos)
        double[] carat = Geometria.caratheodory([2.0d, 2.0d] as double[], pontos)
        List<double[]> conjA = [[-1.0d, -1.0d] as double[], [1.0d, -1.0d] as double[], [1.0d, 1.0d] as double[], [-1.0d, 1.0d] as double[]] as List<double[]>
        List<double[]> conjB = [[3.0d, -1.0d] as double[], [5.0d, -1.0d] as double[], [5.0d, 1.0d] as double[], [3.0d, 1.0d] as double[]] as List<double[]>
        double[] sep = Geometria.separacao(conjA, conjB)

        s.append("== Conjuntos convexos ==\n")
        s.append("  envoltório de 8 pontos: " + casco.size() + " vértices, área " +
                Formato.f6(Geometria.areaPoligono(casco)) + "\n")
        List<String> verts = []
        for (double[] v : casco) verts.add(curto(v))
        s.append("  vértices: " + verts.join(" ") + "\n")
        s.append("  Carathéodory: (2, 2) = " + Formato.f6(carat[3]) + "*" + curto(pontos[(int) carat[0]]) +
                " + " + Formato.f6(carat[4]) + "*" + curto(pontos[(int) carat[1]]) +
                " + " + Formato.f6(carat[5]) + "*" + curto(pontos[(int) carat[2]]) + "\n")
        s.append("  separação: normal (" + Formato.f6(sep[0]) + ", " + Formato.f6(sep[1]) +
                "), hiperplano x = " + Formato.f6(sep[2]) + "\n")
        s.append("\n")

        // --- funções ---
        boolean quad = Funcoes.convexaPelaSecante({ double x -> x * x }, -2.0d, 2.0d)
        boolean cubo = Funcoes.convexaPelaSecante({ double x -> x * x * x }, -1.0d, 1.0d)
        List<Double> valores = [1.0d, 2.0d, 4.0d, 8.0d]
        double folga = Funcoes.folgaFenchelYoung(2.0d, Funcoes.conjugadaQuadratica(2.0d), 2.0d, 2.0d)

        s.append("== Funções convexas e Jensen ==\n")
        s.append("  x² convexa (teste da secante): " + quad + "; x³ em [-1,1]: " + cubo + "\n")
        s.append("  Jensen AM>=GM (1,2,4,8): média " + Formato.f6(Funcoes.mediaAritmetica(valores)) +
                " >= geométrica " + Formato.f6(Funcoes.mediaGeometrica(valores)) + "\n")
        s.append("  conjugada de x²/2 em y=3: " + Formato.f6(Funcoes.conjugadaQuadratica(3.0d)) +
                "; de e^x em y=2: " + Formato.f6(Funcoes.conjugadaExp(2.0d)) + "\n")
        s.append("  Fenchel-Young (x=2, y=2): folga " + Formato.f6(folga) + " (igualdade)\n")
        s.append("\n")

        // --- projeções ---
        double[] pBola = Geometria.projecaoBola([3.0d, 4.0d] as double[], [0.0d, 0.0d] as double[], 2.0d)
        double[] pCaixa = Geometria.projecaoCaixa([5.0d, -2.0d] as double[],
                [-1.0d, 0.0d] as double[], [2.0d, 3.0d] as double[])
        double[] pSemi = Geometria.projecaoSemiespaco([2.0d, 2.0d] as double[],
                [1.0d, 1.0d] as double[], 1.0d)
        double[] pSimplexo = Geometria.projecaoSimplexo([0.2d, 0.5d, 0.9d] as double[])

        s.append("== Projeções euclidianas ==\n")
        s.append("  bola r=2: P(3, 4) = " + Formato.ponto(pBola) + "\n")
        s.append("  caixa [-1,2]x[0,3]: P(5, -2) = " + Formato.ponto(pCaixa) + "\n")
        s.append("  semi-espaço x+y<=1: P(2, 2) = " + Formato.ponto(pSemi) + "\n")
        s.append("  simplexo: P(0.2, 0.5, 0.9) = " + Formato.ponto(pSimplexo) + "\n")
        s.append("\n")

        // --- otimização e dualidade ---
        double[] bem = Otimizacao.descidaGradienteQuadratica(2.0d, [1.0d, 1.0d] as double[])
        double[] mal = Otimizacao.descidaGradienteQuadratica(100.0d, [1.0d, 1.0d] as double[])
        double[] kkt = Otimizacao.kktExemplo()
        double[] dual = Otimizacao.maximizaDual()
        double[] y = [1.0d, -2.0d, 3.0d] as double[]

        s.append("== Otimização e dualidade ==\n")
        s.append("  gradiente (passo 1/L): kappa=2 em " + (int) bem[0] +
                " iterações; kappa=100 em " + (int) mal[0] + " iterações\n")
        s.append("  proximal de |x|: S_0.5(1.2) = " + Formato.f6(Otimizacao.softThreshold(1.2d, 0.5d)) +
                ", S_0.5(0.3) = " + Formato.f6(Otimizacao.softThreshold(0.3d, 0.5d)) + "\n")
        s.append("  KKT: solução (" + Formato.f6(kkt[0]) + ", " + Formato.f6(kkt[1]) +
                "), lambda = " + Formato.f6(kkt[2]) + "\n")
        s.append("  dual de Lagrange: lambda* = " + Formato.f6(dual[0]) +
                ", gap de dualidade = " + Formato.f6(0.5d - dual[1]) + "\n")
        s.append("  normas duais y=(1,-2,3): sup l1 = " + Formato.f6(Funcoes.supBolaL1(y)) +
                "; sup linf = " + Formato.f6(Funcoes.supBolaLInfinito(y)) + "\n")
        return s.toString()
    }
}
