package graph;

import dsu.DSU;
import java.util.Arrays;

public class Kruskal {

    /**
     * Executa o algoritmo de Kruskal para encontrar a MST.
     * Retorna o peso total da arvore geradora minima.
     */
    public static long solve(Edge[] edges, int n, DSU dsu) {
        Arrays.sort(edges);

        long mstWeight = 0;
        int edgesUsed = 0;

        for (Edge e : edges) {
            if (dsu.find(e.u()) != dsu.find(e.v())) {
                dsu.unite(e.u(), e.v());
                mstWeight += e.weight();
                if (++edgesUsed == n - 1) break;
            }
        }

        return mstWeight;
    }
}
