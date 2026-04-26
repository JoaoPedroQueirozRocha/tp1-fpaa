package dsu;

import benchmark.Metrics;

public abstract class AbstractDSU implements DSU {
    protected final int[] parent;
    protected final Metrics metrics;

    protected AbstractDSU(int n) {
        this.parent = new int[n];
        this.metrics = new Metrics();
        for (int i = 0; i < n; i++) {
            parent[i] = i;
        }
    }

    protected int getParent(int i) {
        metrics.incrementReads();
        return parent[i];
    }

    protected void setParent(int i, int value) {
        metrics.incrementWrites();
        parent[i] = value;
    }

    @Override
    public int size() {
        return parent.length;
    }

    @Override
    public Metrics getMetrics() {
        return metrics;
    }

    @Override
    public void resetMetrics() {
        metrics.reset();
    }
}
