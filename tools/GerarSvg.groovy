package ara350

// Linguagem principal: Groovy.
/** Gera assets/grafico.svg (determinístico, quebra de linha final). */
class GerarSvg {
    static void main(String[] args) {
        File destino = new File("assets/grafico.svg")
        destino.parentFile.mkdirs()
        destino.setText(Svg.grafico(), "UTF-8")
        println("assets/grafico.svg gerado (" + destino.length() + " bytes).")
    }
}
