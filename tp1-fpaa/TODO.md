# O que falta fazer

## Codigo — PRONTO
Todos os arquivos foram criados e compilam sem erros:
- `src/dsu/` — DSU.java, AbstractDSU.java, DSUNaive.java, DSURank.java, DSUTarjan.java, DSUFactory.java
- `src/graph/` — Edge.java, GraphGenerator.java, Kruskal.java
- `src/benchmark/` — Metrics.java, BenchmarkRunner.java, CsvExporter.java
- `src/App.java` — Main com 4 cenarios (A, B, C, D)

Compilar: `javac -d bin -sourcepath src src/App.java`
Rodar: `java -server -Xms512m -Xmx512m -cp bin App`

Os 4 CSVs ja foram gerados em `results/` numa execucao de teste. Os pesos de MST batem entre as tres variantes (corretude OK).

## O que ainda falta

### 1. Script de graficos (scripts/plot.py)
Criar script Python com matplotlib que leia os CSVs de `results/` e gere 5 graficos:
- Tempo vs n (cenario A) — log-log, tres curvas
- Operacoes vs n (cenario A) — mostra transicao O(n) / O(log n) / O(alpha(n))
- Tempo vs m com n fixo (cenario B)
- Caso adversarial (cenario C)
- Speedup relativo Tarjan/Naive e Rank/Naive

### 2. Revisar cenario C (adversarial)
O cenario adversarial atual cria uma cadeia linear, mas como o Kruskal so faz union (sem finds extras depois), a degeneracao do Naive nao aparece tao forte. Considerar adicionar uma segunda fase de finds apos as unions para evidenciar melhor o worst-case, ou usar o cenario A esparso como evidencia principal (la o Naive ja mostra 6.9 segundos vs 37ms do Tarjan para n=50K).

### 3. Artigo no template SBC (Overleaf)
Copiar o template de: https://www.overleaf.com/read/whbqnhxmjwjd#176a5a
Secoes obrigatorias:
- Resumo
- Introducao (contextualizar conjuntos disjuntos, conectividade dinamica)
- Fundamentacao Teorica (explicar como Tarjan atinge O(alpha(n)), funcao de Ackermann inversa)
- Metodologia (descricao das implementacoes, cenarios de teste, ambiente de execucao)
- Escolhas de Modularizacao (usar como base o arquivo `MODULARIZACAO.md` na raiz do projeto)
- Discussao de Resultados (interpretar cada grafico, apontar onde cada variante se sobressai)
- Conclusao
- Documentar ambiente: versao do JDK, SO, processador, RAM, flags de execucao

### 4. Dados do ambiente para o relatorio
Coletar e anotar:
- `java -version`
- Processador (modelo, cores)
- Memoria RAM
- Sistema operacional e versao
- Flags JVM usadas na execucao

## Resultados ja obtidos (referencia rapida)
Cenario A, n=50.000, m=250.000:
- Naive: 6914ms, 4.29 bilhoes de ops
- Rank: 41ms, 2.53 milhoes de ops
- Tarjan: 37ms, 3.15 milhoes de ops
- MST identica em todas as variantes (corretude confirmada)
