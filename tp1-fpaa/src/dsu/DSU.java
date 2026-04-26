package dsu;

import benchmark.Metrics;

public interface DSU {
    int find(int x);
    void unite(int x, int y);
    int size();
    Metrics getMetrics();
    void resetMetrics();
}
