<p align="center">
  <img src="assets/logo.svg" alt="Logo do ARA 350" width="180">
</p>

<h1 align="center">ARA 350 — Análise Convexa em Groovy</h1>

<p align="center"><em>"Entre dois pontos, o caminho inteiro."</em></p>

<p align="center">
  <img src="assets/print.png" alt="Terminal executando o demo do ARA 350" width="820">
</p>

<p align="center">
  <img src="assets/demo.gif" alt="Animação do demo do ARA 350" width="820">
</p>

Agente de **análise convexa** da família ARA, de **allyxzs**, escrito
em **Groovy** (4.0.24) sobre o JDK 17, com **zero dependências
externas** — só a linguagem, o JDK e um harness de testes próprio.

Um conjunto é convexo quando, entre dois pontos quaisquer dele, o
segmento inteiro também está dentro. Uma função é convexa quando o
gráfico fica abaixo de qualquer secante — e acima de qualquer
tangente. Dessa única ideia nascem projeções bem-comportadas,
hiperplanos separadores, dualidade sem gap e os algoritmos de
otimização que movem o aprendizado de máquina.

## O que ele calcula

- **Conjuntos convexos**: combinações convexas, **envoltório convexo**
  2D pelo algoritmo monotone chain (8 pontos → 6 vértices, área 18),
  teste de convexidade de polígonos, ponto no envoltório e o teorema
  de **Carathéodory** em R² — `(2,2) = 0.375·(0,0) + 0.125·(4,0) +
  0.5·(3,4)`: três pontos bastam.
- **Funções convexas**: teste da secante (`x²`, `e^x` e `|x|` passam;
  `x³` e `√x` não), derivada segunda numérica, epígrafo e
  **Jensen** — média aritmética 3.75 ≥ geométrica 2.828427 para
  (1,2,4,8).
- **Conjugada de Legendre-Fenchel**: `x²/2` é autoconjugada,
  `e^x` vira `y ln y − y` (vale −0.613706 em y=2) e `|x|` vira o
  indicador de [−1,1]; a desigualdade de **Fenchel-Young** com
  folga zero exatamente no subgradiente.
- **Projeções euclidianas**: sobre bola (`P(3,4) = (1.2, 1.6)`),
  caixa, semi-espaço e **simplexo** de probabilidade pelo algoritmo
  exato do limiar (`P(0.2,0.5,0.9) = (0, 0.3, 0.7)`), com a
  caracterização variacional `⟨x−Px, y−Px⟩ ≤ 0` verificada.
- **Separação e suporte**: hiperplano separador entre dois conjuntos
  disjuntos (normal `(1,0)`, reta `x = 2`) e função suporte da bola
  e da caixa.
- **Otimização convexa**: descida de gradiente com passo `1/L`
  (κ=2 converge em 20 iterações; κ=100, mal condicionada, em 1375),
  gradiente projetado, proximal de `|x|` (**soft-thresholding**),
  subdiferencial e condições **KKT** num quadrático com restrição
  (solução `(1,1)`, λ=1).
- **Dualidade**: dual de Lagrange de `min x²/2 s.a. x ≥ 1` com
  **gap zero** verificado numericamente e normas duais
  (ℓ₁ ↔ ℓ∞, ℓ₂ autodual).

Tudo é **determinístico**: os valores do demo são conferidos nos
testes contra os valores conhecidos, com tolerância de `1e-9`.

<p align="center">
  <img src="assets/grafico.svg" alt="Envoltório convexo e função convexa com secante e tangente" width="760">
</p>

## Demonstração

```
$ ./bin/ara350 demo
ARA 350 — Análise Convexa em Groovy
"Entre dois pontos, o caminho inteiro."

== Conjuntos convexos ==
  envoltório de 8 pontos: 6 vértices, área 18.000000
  vértices: (-1,2) (0,0) (4,0) (5,2) (3,4) (1,4)
  Carathéodory: (2, 2) = 0.375000*(0,0) + 0.125000*(4,0) + 0.500000*(3,4)
  separação: normal (1.000000, 0.000000), hiperplano x = 2.000000

== Funções convexas e Jensen ==
  x² convexa (teste da secante): true; x³ em [-1,1]: false
  Jensen AM>=GM (1,2,4,8): média 3.750000 >= geométrica 2.828427
  conjugada de x²/2 em y=3: 4.500000; de e^x em y=2: -0.613706
  Fenchel-Young (x=2, y=2): folga 0.000000 (igualdade)

== Projeções euclidianas ==
  bola r=2: P(3, 4) = (1.200000, 1.600000)
  caixa [-1,2]x[0,3]: P(5, -2) = (2.000000, 0.000000)
  semi-espaço x+y<=1: P(2, 2) = (0.500000, 0.500000)
  simplexo: P(0.2, 0.5, 0.9) = (0.000000, 0.300000, 0.700000)

== Otimização e dualidade ==
  gradiente (passo 1/L): kappa=2 em 20 iterações; kappa=100 em 1375 iterações
  proximal de |x|: S_0.5(1.2) = 0.700000, S_0.5(0.3) = 0.000000
  KKT: solução (1.000000, 1.000000), lambda = 1.000000
  dual de Lagrange: lambda* = 1.000000, gap de dualidade = 0.000000
  normas duais y=(1,-2,3): sup l1 = 3.000000; sup linf = 6.000000
```

## Comandos

```
./bin/ara350 --version        # ARA 350 1.0.0
./bin/ara350 demo             # demonstração completa
./bin/ara350 envoltoria       # envoltório convexo e Carathéodory
./bin/ara350 projecao         # bola | caixa | semiespaco | simplexo
./bin/ara350 jensen           # Jensen: AM >= GM e x²
./bin/ara350 conjugada 2      # conjugadas em y=2
./bin/ara350 otimizar         # gradiente, proximal, KKT e dual
./bin/ara350 serve            # web local em http://127.0.0.1:3500/
./bin/ara350 ajuda            # ajuda completa
```

## Interface web

`./bin/ara350 serve [--port 3500]` sobe um servidor mínimo
(ServerSocket cru) ouvindo **só em 127.0.0.1**:

- `/` — página inicial com o gráfico;
- `/api/projecao?tipo=bola&x=3&y=4` — projeção na bola de raio 2
  (também `tipo=caixa`, `tipo=semiespaco` e
  `tipo=simplexo&x=0.2&y=0.5&z=0.9`);
- `/api/jensen` — médias de (1,2,4,8), ou `?valores=1,2,4,8`;
- `/api/conjugada?y=2` — conjugada de `e^x` (ou
  `&funcao=quadratica` / `&funcao=abs`);
- `/api/grafico.svg` — o gráfico acima.

Parâmetros inválidos respondem **400**, rotas desconhecidas **404**
e métodos diferentes de GET **405**. O JSON é montado à mão.

## Como rodar

Requer **Groovy 4.0.x** e **JDK 17+**. O lançador procura
`GROOVY_HOME`/`JAVA_HOME` no ambiente, ou `~/groovy` e `~/jdk-17`, e
compila com `groovyc` na primeira execução:

```
./bin/ara350 demo
make test      # compila e roda os testes
make grafico   # regenera assets/grafico.svg
make clean
```

## Estrutura

```
bin/ara350                  lançador (compila na 1ª execução)
src/ara350/Geometria.groovy envoltório, Carathéodory, projeções, separação
src/ara350/Funcoes.groovy   secante, Jensen, conjugadas, normas duais
src/ara350/Otimizacao.groovy gradiente, proximal, KKT, dual de Lagrange
src/ara350/Demo.groovy      demonstração determinística
src/ara350/Cli.groovy       comandos da linha de comando
src/ara350/Web.groovy       servidor local e API JSON
src/ara350/Svg.groovy       grafico.svg gerado à mão pelo código
src/ara350/Json.groovy      JSON determinístico
src/ara350/Formato.groovy   formatação de números (Locale.ROOT)
src/ara350/Main.groovy      ponto de entrada
tests/TestAra350.groovy     harness próprio de testes
tools/GerarSvg.groovy       regenera assets/grafico.svg
tools/make_gifs.py          gera assets/demo.gif e assets/print.png
assets/                     logo.svg, grafico.svg, demo.gif, print.png
```

## Licença

MIT — veja [LICENSE](LICENSE). Projeto de **allyxzs**, família ARA.
