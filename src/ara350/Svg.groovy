package ara350

/**
 * grafico.svg gerado à mão pelo código (determinístico, byte a byte):
 * à esquerda o envoltório convexo dos pontos do demo; à direita a
 * função convexa f(x)=x²/2 com uma secante (acima do gráfico) e uma
 * tangente (abaixo do gráfico) — as duas faces da convexidade.
 */
class Svg {

    static final List<double[]> PONTOS_DEMO = [
            [0.0d, 0.0d] as double[], [4.0d, 0.0d] as double[], [5.0d, 2.0d] as double[], [3.0d, 4.0d] as double[],
            [1.0d, 4.0d] as double[], [-1.0d, 2.0d] as double[], [2.0d, 2.0d] as double[], [2.0d, 1.0d] as double[]
    ] as List<double[]>

    // painel esquerdo: dados x em [-1.5, 5.5], y em [-0.5, 4.5]
    private static double ex(double x) { return 40.0d + (x + 1.5d) / 7.0d * 320.0d }
    private static double ey(double y) { return 380.0d - (y + 0.5d) / 5.0d * 340.0d }

    // painel direito: dados x em [-2.2, 2.2], y em [-0.3, 2.7]
    private static double dx(double x) { return 420.0d + (x + 2.2d) / 4.4d * 300.0d }
    private static double dy(double y) { return 380.0d - (y + 0.3d) / 3.0d * 340.0d }

    static String grafico() {
        StringBuilder s = new StringBuilder()
        s.append('<svg xmlns="http://www.w3.org/2000/svg" width="760" height="420" viewBox="0 0 760 420">\n')
        s.append('  <rect width="760" height="420" fill="#0d1117"/>\n')
        s.append('  <text x="200" y="28" fill="#e6edf3" font-family="monospace" font-size="16" text-anchor="middle">envoltório convexo</text>\n')
        s.append('  <text x="570" y="28" fill="#e6edf3" font-family="monospace" font-size="16" text-anchor="middle">f(x) = x²/2: secante e tangente</text>\n')

        // --- painel esquerdo: envoltório ---
        List<double[]> casco = Geometria.envoltoria(PONTOS_DEMO)
        List<String> vertices = []
        for (double[] p : casco) vertices.add(Formato.f2(ex(p[0])) + "," + Formato.f2(ey(p[1])))
        s.append('  <polygon points="' + vertices.join(" ") +
                '" fill="#1f6feb" fill-opacity="0.25" stroke="#58a6ff" stroke-width="2"/>\n')
        for (double[] p : PONTOS_DEMO) {
            boolean vertice = casco.any { double[] v -> v[0] == p[0] && v[1] == p[1] }
            String cor = vertice ? "#3fb950" : "#d29922"
            s.append('  <circle cx="' + Formato.f2(ex(p[0])) + '" cy="' + Formato.f2(ey(p[1])) +
                    '" r="5" fill="' + cor + '"/>\n')
        }
        s.append('  <text x="200" y="408" fill="#8b949e" font-family="monospace" font-size="13" text-anchor="middle">6 vértices, área 18; 2 pontos interiores</text>\n')

        // --- painel direito: função convexa ---
        // eixos
        s.append('  <line x1="' + Formato.f2(dx(-2.2d)) + '" y1="' + Formato.f2(dy(0.0d)) +
                '" x2="' + Formato.f2(dx(2.2d)) + '" y2="' + Formato.f2(dy(0.0d)) +
                '" stroke="#30363d" stroke-width="1"/>\n')
        s.append('  <line x1="' + Formato.f2(dx(0.0d)) + '" y1="' + Formato.f2(dy(-0.3d)) +
                '" x2="' + Formato.f2(dx(0.0d)) + '" y2="' + Formato.f2(dy(2.7d)) +
                '" stroke="#30363d" stroke-width="1"/>\n')
        // curva f(x) = x²/2
        List<String> curva = []
        for (int i = 0; i <= 44; i++) {
            double x = -2.2d + 4.4d * i / 44.0d
            curva.add(Formato.f2(dx(x)) + "," + Formato.f2(dy(x * x / 2.0d)))
        }
        s.append('  <polyline points="' + curva.join(" ") +
                '" fill="none" stroke="#58a6ff" stroke-width="2"/>\n')
        // secante entre (-1.5, 1.125) e (1.5, 1.125): acima do gráfico
        s.append('  <line x1="' + Formato.f2(dx(-1.5d)) + '" y1="' + Formato.f2(dy(1.125d)) +
                '" x2="' + Formato.f2(dx(1.5d)) + '" y2="' + Formato.f2(dy(1.125d)) +
                '" stroke="#d29922" stroke-width="2" stroke-dasharray="6 4"/>\n')
        // tangente em x=1: y = x - 1/2, abaixo do gráfico
        s.append('  <line x1="' + Formato.f2(dx(0.2d)) + '" y1="' + Formato.f2(dy(-0.3d)) +
                '" x2="' + Formato.f2(dx(2.2d)) + '" y2="' + Formato.f2(dy(1.7d)) +
                '" stroke="#3fb950" stroke-width="2"/>\n')
        s.append('  <circle cx="' + Formato.f2(dx(1.0d)) + '" cy="' + Formato.f2(dy(0.5d)) +
                '" r="5" fill="#3fb950"/>\n')
        s.append('  <text x="570" y="408" fill="#8b949e" font-family="monospace" font-size="13" text-anchor="middle">secante acima, tangente abaixo</text>\n')
        s.append('</svg>\n')
        return s.toString()
    }
}
