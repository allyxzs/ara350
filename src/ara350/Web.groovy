package ara350

import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.URLDecoder

/**
 * Servidor web mínimo (ServerSocket cru), só em 127.0.0.1.
 * Rotas: /, /api/projecao, /api/jensen, /api/conjugada, /api/grafico.svg.
 * 400 para parâmetros inválidos, 404 rota desconhecida, 405 método != GET.
 */
class Web {

    static void servir(int porta) {
        ServerSocket servidor = new ServerSocket(porta, 50, InetAddress.getByName("127.0.0.1"))
        println("ARA 350 ouvindo em http://127.0.0.1:" + porta + "/ (Ctrl+C para parar)")
        System.out.flush()
        while (true) {
            Socket cliente = servidor.accept()
            try {
                atender(cliente)
            } catch (Exception e) {
                // conexão quebrada pelo cliente: segue ouvindo
            } finally {
                try { cliente.close() } catch (Exception ignored) {}
            }
        }
    }

    private static void atender(Socket cliente) {
        cliente.setSoTimeout(5000)
        BufferedReader entrada = new BufferedReader(
                new InputStreamReader(cliente.getInputStream(), "UTF-8"))
        String linha = entrada.readLine()
        if (linha == null) return
        // consome os cabeçalhos
        String cabecalho
        while ((cabecalho = entrada.readLine()) != null && !cabecalho.isEmpty()) {
            // ignora
        }
        String[] partes = linha.split(" ")
        if (partes.length < 2) {
            responder(cliente, 400, "application/json; charset=utf-8",
                    Json.objeto([erro: Json.texto("requisição malformada")]))
            return
        }
        String metodo = partes[0]
        String alvo = partes[1]
        if (metodo != "GET") {
            responder(cliente, 405, "application/json; charset=utf-8",
                    Json.objeto([erro: Json.texto("método não permitido: " + metodo)]))
            return
        }
        String caminho = alvo
        Map<String, String> params = [:]
        int q = alvo.indexOf('?')
        if (q >= 0) {
            caminho = alvo.substring(0, q)
            String consulta = alvo.substring(q + 1)
            for (String par : consulta.split("&")) {
                if (par.isEmpty()) continue
                int eq = par.indexOf('=')
                if (eq >= 0) {
                    params[URLDecoder.decode(par.substring(0, eq), "UTF-8")] =
                            URLDecoder.decode(par.substring(eq + 1), "UTF-8")
                } else {
                    params[URLDecoder.decode(par, "UTF-8")] = ""
                }
            }
        }
        switch (caminho) {
            case "/":
                responder(cliente, 200, "text/html; charset=utf-8", paginaInicial())
                break
            case "/api/projecao":
                apiProjecao(cliente, params)
                break
            case "/api/jensen":
                apiJensen(cliente, params)
                break
            case "/api/conjugada":
                apiConjugada(cliente, params)
                break
            case "/api/grafico.svg":
                responder(cliente, 200, "image/svg+xml; charset=utf-8", Svg.grafico())
                break
            default:
                responder(cliente, 404, "application/json; charset=utf-8",
                        Json.objeto([erro: Json.texto("rota não encontrada: " + caminho)]))
        }
    }

    private static void responder(Socket cliente, int codigo, String tipo, String corpo) {
        Map<Integer, String> textos = [200: "OK", 400: "Bad Request",
                                       404: "Not Found", 405: "Method Not Allowed"]
        byte[] bytes = corpo.getBytes("UTF-8")
        OutputStream saida = cliente.getOutputStream()
        String cabecalho = "HTTP/1.1 " + codigo + " " + textos[codigo] + "\r\n" +
                "Content-Type: " + tipo + "\r\n" +
                "Content-Length: " + bytes.length + "\r\n" +
                "Connection: close\r\n\r\n"
        saida.write(cabecalho.getBytes("UTF-8"))
        saida.write(bytes)
        saida.flush()
    }

    private static Double numeroParam(Map<String, String> params, String nome) {
        String v = params[nome]
        if (v == null) return null
        try {
            double d = Double.parseDouble(v)
            return (Double.isNaN(d) || Double.isInfinite(d)) ? null : d
        } catch (NumberFormatException e) {
            return null
        }
    }

    private static void erro400(Socket cliente, String mensagem) {
        responder(cliente, 400, "application/json; charset=utf-8",
                Json.objeto([erro: Json.texto(mensagem)]))
    }

    /**
     * /api/projecao?tipo=bola&x=3&y=4[&r=2]
     * /api/projecao?tipo=caixa&x=5&y=-2        (caixa [-1,2]x[0,3])
     * /api/projecao?tipo=semiespaco&x=2&y=2    (x+y<=1)
     * /api/projecao?tipo=simplexo&x=0.2&y=0.5&z=0.9
     */
    private static void apiProjecao(Socket cliente, Map<String, String> params) {
        String tipo = params["tipo"]
        Double x = numeroParam(params, "x")
        Double y = numeroParam(params, "y")
        if (tipo == null || x == null || y == null) {
            erro400(cliente, "parâmetros obrigatórios: tipo, x, y")
            return
        }
        double[] entrada
        double[] projecao
        switch (tipo) {
            case "bola":
                double r = params.containsKey("r") ? (numeroParam(params, "r") ?: -1.0d) : 2.0d
                if (r <= 0.0d) {
                    erro400(cliente, "r deve ser positivo")
                    return
                }
                entrada = [x, y] as double[]
                projecao = Geometria.projecaoBola(entrada, [0.0d, 0.0d] as double[], r)
                break
            case "caixa":
                entrada = [x, y] as double[]
                projecao = Geometria.projecaoCaixa(entrada,
                        [-1.0d, 0.0d] as double[], [2.0d, 3.0d] as double[])
                break
            case "semiespaco":
                entrada = [x, y] as double[]
                projecao = Geometria.projecaoSemiespaco(entrada,
                        [1.0d, 1.0d] as double[], 1.0d)
                break
            case "simplexo":
                Double z = numeroParam(params, "z")
                if (z == null) {
                    erro400(cliente, "simplexo exige também o parâmetro z")
                    return
                }
                entrada = [x, y, z] as double[]
                projecao = Geometria.projecaoSimplexo(entrada)
                break
            default:
                erro400(cliente, "tipo desconhecido: " + tipo)
                return
        }
        responder(cliente, 200, "application/json; charset=utf-8", Json.objeto([
                tipo    : Json.texto(tipo),
                entrada : Json.vetor(entrada),
                projecao: Json.vetor(projecao)
        ]))
    }

    /** /api/jensen[?valores=1,2,4,8] */
    private static void apiJensen(Socket cliente, Map<String, String> params) {
        List<Double> valores = [1.0d, 2.0d, 4.0d, 8.0d]
        if (params.containsKey("valores")) {
            valores = []
            for (String parte : params["valores"].split(",")) {
                try {
                    double v = Double.parseDouble(parte.trim())
                    if (v <= 0.0d || Double.isNaN(v) || Double.isInfinite(v)) {
                        erro400(cliente, "valores devem ser positivos")
                        return
                    }
                    valores.add(v)
                } catch (NumberFormatException e) {
                    erro400(cliente, "valor inválido: " + parte)
                    return
                }
            }
            if (valores.isEmpty()) {
                erro400(cliente, "valores vazio")
                return
            }
        }
        double[] valoresArray = new double[valores.size()]
        for (int i = 0; i < valores.size(); i++) valoresArray[i] = valores[i]
        responder(cliente, 200, "application/json; charset=utf-8", Json.objeto([
                valores        : Json.vetor(valoresArray),
                mediaAritmetica: Json.numero(Funcoes.mediaAritmetica(valores)),
                mediaGeometrica: Json.numero(Funcoes.mediaGeometrica(valores))
        ]))
    }

    /** /api/conjugada?y=2[&funcao=quadratica|exp|abs] */
    private static void apiConjugada(Socket cliente, Map<String, String> params) {
        Double y = numeroParam(params, "y")
        if (y == null) {
            erro400(cliente, "parâmetro obrigatório: y")
            return
        }
        String funcao = params["funcao"] ?: "exp"
        double valor
        switch (funcao) {
            case "quadratica":
                valor = Funcoes.conjugadaQuadratica(y)
                break
            case "exp":
                valor = Funcoes.conjugadaExp(y)
                break
            case "abs":
                valor = Funcoes.conjugadaAbs(y)
                break
            default:
                erro400(cliente, "funcao desconhecida: " + funcao)
                return
        }
        responder(cliente, 200, "application/json; charset=utf-8", Json.objeto([
                funcao   : Json.texto(funcao),
                y        : Json.numero(y),
                conjugada: Json.numero(valor)
        ]))
    }

    private static String paginaInicial() {
        return """<!DOCTYPE html>
<html lang="pt-BR">
<head><meta charset="utf-8"><title>ARA 350 — Análise Convexa em Groovy</title></head>
<body style="font-family:monospace;background:#0d1117;color:#e6edf3;padding:2em">
<h1>ARA 350 — Análise Convexa em Groovy</h1>
<p><em>"Entre dois pontos, o caminho inteiro."</em></p>
<img src="/api/grafico.svg" alt="Envoltório convexo e função convexa" width="760">
<ul>
<li><a style="color:#58a6ff" href="/api/projecao?tipo=bola&amp;x=3&amp;y=4">/api/projecao?tipo=bola&amp;x=3&amp;y=4</a></li>
<li><a style="color:#58a6ff" href="/api/projecao?tipo=simplexo&amp;x=0.2&amp;y=0.5&amp;z=0.9">/api/projecao?tipo=simplexo&amp;x=0.2&amp;y=0.5&amp;z=0.9</a></li>
<li><a style="color:#58a6ff" href="/api/jensen">/api/jensen</a></li>
<li><a style="color:#58a6ff" href="/api/conjugada?y=2">/api/conjugada?y=2</a></li>
<li><a style="color:#58a6ff" href="/api/grafico.svg">/api/grafico.svg</a></li>
</ul>
</body>
</html>
"""
    }
}
