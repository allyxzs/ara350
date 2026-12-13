package ara350

import java.util.Locale

/** JSON montado à mão, determinístico. */
class Json {

    static String numero(double v) {
        if (Double.isInfinite(v)) return v > 0 ? '"infinito"' : '"-infinito"'
        if (Double.isNaN(v)) return '"NaN"'
        if (v == 0.0d) v = 0.0d
        String s = String.format(Locale.ROOT, "%.6f", v)
        return s == "-0.000000" ? "0.000000" : s
    }

    static String vetor(double[] v) {
        List<String> partes = []
        for (double x : v) partes.add(numero(x))
        return "[" + partes.join(", ") + "]"
    }

    static String objeto(Map<String, String> campos) {
        List<String> partes = []
        campos.each { String chave, String valor ->
            partes.add('"' + chave + '": ' + valor)
        }
        return "{" + partes.join(", ") + "}"
    }

    static String texto(String s) {
        return '"' + s.replace("\\", "\\\\").replace('"', '\\"') + '"'
    }
}
