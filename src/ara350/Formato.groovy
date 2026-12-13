package ara350

import java.util.Locale

/** Formatação determinística de números (Locale.ROOT, sem -0.000000). */
class Formato {

    static String f6(double v) {
        if (v == 0.0d) v = 0.0d
        String s = String.format(Locale.ROOT, "%.6f", v)
        return s == "-0.000000" ? "0.000000" : s
    }

    static String f2(double v) {
        if (v == 0.0d) v = 0.0d
        String s = String.format(Locale.ROOT, "%.2f", v)
        return s == "-0.00" ? "0.00" : s
    }

    static String ponto(double[] p) {
        List<String> partes = []
        for (double v : p) partes.add(f6(v))
        return "(" + partes.join(", ") + ")"
    }
}
