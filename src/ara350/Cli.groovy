package ara350

/** Interface de linha de comando do ARA 350. */
class Cli {

    static final String VERSAO = "ARA 350 1.0.0"

    static String ajuda() {
        return """Uso: ara350 <comando> [argumentos]

Comandos:
  --version            mostra a versão
  demo                 demonstração completa e determinística
  envoltoria           envoltório convexo dos pontos do demo
  projecao [tipo]      projeções: bola | caixa | semiespaco | simplexo
  jensen               desigualdade de Jensen (AM >= GM e x²)
  conjugada [y]        conjugadas de x²/2, e^x e |x| no ponto y (padrão 2)
  otimizar             gradiente, proximal, KKT e dual de Lagrange
  serve [--port N]     servidor web local (padrão 3500, só 127.0.0.1)
  ajuda                esta ajuda
"""
    }

    /** Devolve o código de saída. */
    static int executar(String[] args) {
        if (args.length == 0) {
            System.err.print(ajuda())
            return 1
        }
        switch (args[0]) {
            case "--version":
            case "versao":
                println(VERSAO)
                return 0
            case "demo":
                print(Demo.executar())
                return 0
            case "ajuda":
            case "--help":
            case "-h":
                print(ajuda())
                return 0
            case "envoltoria":
                return envoltoria()
            case "projecao":
                return projecao(args.length > 1 ? args[1] : null)
            case "jensen":
                return jensen()
            case "conjugada":
                return conjugada(args.length > 1 ? args[1] : null)
            case "otimizar":
                return otimizar()
            case "serve":
                return serve(args)
            default:
                System.err.println("Comando desconhecido: " + args[0])
                System.err.print(ajuda())
                return 1
        }
    }

    private static int envoltoria() {
        List<double[]> pontos = Svg.PONTOS_DEMO
        List<double[]> casco = Geometria.envoltoria(pontos)
        println("Pontos: " + pontos.collect { double[] p -> Demo.curto(p) }.join(" "))
        println("Envoltório convexo (" + casco.size() + " vértices, anti-horário): " +
                casco.collect { double[] p -> Demo.curto(p) }.join(" "))
        println("Área: " + Formato.f6(Geometria.areaPoligono(casco)))
        println("Polígono do envoltório é convexo: " + Geometria.poligonoConvexo(casco))
        double[] carat = Geometria.caratheodory([2.0d, 2.0d] as double[], pontos)
        println("Carathéodory: (2, 2) = " + Formato.f6(carat[3]) + "*" + Demo.curto(pontos[(int) carat[0]]) +
                " + " + Formato.f6(carat[4]) + "*" + Demo.curto(pontos[(int) carat[1]]) +
                " + " + Formato.f6(carat[5]) + "*" + Demo.curto(pontos[(int) carat[2]]))
        return 0
    }

    private static int projecao(String tipo) {
        Map<String, Closure> todas = [
                bola      : {
                    println("bola r=2: P(3, 4) = " + Formato.ponto(
                            Geometria.projecaoBola([3.0d, 4.0d] as double[], [0.0d, 0.0d] as double[], 2.0d)))
                },
                caixa     : {
                    println("caixa [-1,2]x[0,3]: P(5, -2) = " + Formato.ponto(
                            Geometria.projecaoCaixa([5.0d, -2.0d] as double[],
                                    [-1.0d, 0.0d] as double[], [2.0d, 3.0d] as double[])))
                },
                semiespaco: {
                    println("semi-espaço x+y<=1: P(2, 2) = " + Formato.ponto(
                            Geometria.projecaoSemiespaco([2.0d, 2.0d] as double[],
                                    [1.0d, 1.0d] as double[], 1.0d)))
                },
                simplexo  : {
                    println("simplexo: P(0.2, 0.5, 0.9) = " + Formato.ponto(
                            Geometria.projecaoSimplexo([0.2d, 0.5d, 0.9d] as double[])))
                }
        ]
        if (tipo == null) {
            todas.each { String nome, Closure acao -> acao.call() }
            return 0
        }
        Closure acao = todas[tipo]
        if (acao == null) {
            System.err.println("Tipo de projeção desconhecido: " + tipo +
                    " (use bola, caixa, semiespaco ou simplexo)")
            return 1
        }
        acao.call()
        return 0
    }

    private static int jensen() {
        List<Double> valores = [1.0d, 2.0d, 4.0d, 8.0d]
        println("Valores: 1, 2, 4, 8")
        println("Média aritmética: " + Formato.f6(Funcoes.mediaAritmetica(valores)))
        println("Média geométrica: " + Formato.f6(Funcoes.mediaGeometrica(valores)) +
                " (Jensen aplicado a exp: AM >= GM)")
        double[] j = Funcoes.jensen({ double x -> x * x }, [1.0d, 2.0d, 3.0d])
        println("Jensen para x² em (1,2,3): (média)² = " + Formato.f6(j[0]) +
                " <= média dos quadrados = " + Formato.f6(j[1]))
        return 0
    }

    private static int conjugada(String yTexto) {
        double y = 2.0d
        if (yTexto != null) {
            try {
                y = Double.parseDouble(yTexto)
            } catch (NumberFormatException e) {
                System.err.println("y inválido: " + yTexto)
                return 1
            }
        }
        println("Conjugadas de Legendre-Fenchel em y = " + Formato.f6(y) + ":")
        println("  f(x)=x²/2  -> f*(y) = y²/2 = " + Formato.f6(Funcoes.conjugadaQuadratica(y)))
        double ce = Funcoes.conjugadaExp(y)
        println("  f(x)=e^x   -> f*(y) = y ln y - y = " +
                (Double.isInfinite(ce) ? "+infinito" : Formato.f6(ce)))
        double ca = Funcoes.conjugadaAbs(y)
        println("  f(x)=|x|   -> f*(y) = indicador de [-1,1] = " +
                (Double.isInfinite(ca) ? "+infinito" : Formato.f6(ca)))
        return 0
    }

    private static int otimizar() {
        double[] bem = Otimizacao.descidaGradienteQuadratica(2.0d, [1.0d, 1.0d] as double[])
        double[] mal = Otimizacao.descidaGradienteQuadratica(100.0d, [1.0d, 1.0d] as double[])
        println("Descida de gradiente em (1/2)(x² + kappa y²), passo 1/L, ||x||<1e-6:")
        println("  kappa=2 (bem condicionada): " + (int) bem[0] + " iterações")
        println("  kappa=100 (mal condicionada): " + (int) mal[0] + " iterações")
        double[] gp = Otimizacao.gradienteProjetadoCaixa([5.0d, -2.0d] as double[],
                [-1.0d, 0.0d] as double[], [2.0d, 3.0d] as double[])
        println("Gradiente projetado na caixa: (" + Formato.f6(gp[1]) + ", " + Formato.f6(gp[2]) +
                ") em " + (int) gp[0] + " iterações")
        double[] prox = Otimizacao.proximalAbs(3.0d, 0.5d)
        println("Proximal min (1/2)(x-3)² + 0.5|x|: x = " + Formato.f6(prox[1]) +
                " em " + (int) prox[0] + " iterações (solução S_0.5(3) = 2.5)")
        double[] kkt = Otimizacao.kktExemplo()
        println("KKT min (1/2)[(x-2)²+(y-2)²] s.a. x+y<=2: (" + Formato.f6(kkt[0]) + ", " +
                Formato.f6(kkt[1]) + "), lambda = " + Formato.f6(kkt[2]) +
                ", resíduo = " + Formato.f6(kkt[3]))
        double[] dual = Otimizacao.maximizaDual()
        println("Dual de Lagrange de min (1/2)x² s.a. x>=1: lambda* = " + Formato.f6(dual[0]) +
                ", g(lambda*) = " + Formato.f6(dual[1]) + ", gap = " + Formato.f6(0.5d - dual[1]))
        return 0
    }

    private static int serve(String[] args) {
        int porta = 3500
        int i = 1
        while (i < args.length) {
            if (args[i] == "--port" && i + 1 < args.length) {
                try {
                    porta = Integer.parseInt(args[i + 1])
                } catch (NumberFormatException e) {
                    System.err.println("Porta inválida: " + args[i + 1])
                    return 1
                }
                i += 2
            } else {
                System.err.println("Argumento desconhecido para serve: " + args[i])
                return 1
            }
        }
        if (porta < 1 || porta > 65535) {
            System.err.println("Porta fora do intervalo 1..65535: " + porta)
            return 1
        }
        Web.servir(porta)
        return 0
    }
}
