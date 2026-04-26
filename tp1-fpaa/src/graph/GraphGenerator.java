package graph;

import java.util.Random;

public class GraphGenerator {

    /**
     * Gera um grafo aleatorio conexo com n vertices e m arestas.
     * Garante conexidade gerando uma arvore geradora primeiro (n-1 arestas),
     * depois adicionando m-(n-1) arestas aleatorias.
     */
    public static Edge[] random(int n, int m, int maxWeight, long seed) {
        if (m < n - 1) {
            throw new IllegalArgumentException("m deve ser >= n-1 para garantir conexidade");
        }

        Random rng = new Random(seed);
        Edge[] edges = new Edge[m];

        // Permutacao aleatoria dos vertices para arvore geradora
        int[] perm = new int[n];
        for (int i = 0; i < n; i++) perm[i] = i;
        for (int i = n - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            int tmp = perm[i];
            perm[i] = perm[j];
            perm[j] = tmp;
        }

        // Arvore geradora: conecta perm[i] a perm[algum j < i]
        for (int i = 1; i < n; i++) {
            int u = perm[i];
            int v = perm[rng.nextInt(i)];
            int w = rng.nextInt(maxWeight) + 1;
            edges[i - 1] = new Edge(u, v, w);
        }

        // Arestas adicionais aleatorias
        for (int i = n - 1; i < m; i++) {
            int u = rng.nextInt(n);
            int v = rng.nextInt(n);
            while (v == u) {
                v = rng.nextInt(n);
            }
            int w = rng.nextInt(maxWeight) + 1;
            edges[i] = new Edge(u, v, w);
        }

        return edges;
    }

    /**
     * Gera um grafo adversarial que forca worst-case no DSU Naive.
    */
    public static Edge[] adversarial(int n) {
        Edge[] edges = new Edge[n - 1];
        for (int i = 0; i < n - 1; i++) {
            edges[i] = new Edge(i, i + 1, i + 1);
        }
        return edges;
    }

    /**
     * Gera um grafo denso (quase completo) com n vertices.
    */
    public static Edge[] dense(int n, int maxWeight, long seed) {
        Random rng = new Random(seed);
        int m = n * (n - 1) / 2;
        Edge[] edges = new Edge[m];
        int idx = 0;
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                edges[idx++] = new Edge(i, j, rng.nextInt(maxWeight) + 1);
            }
        }
        return edges;
    }
}
