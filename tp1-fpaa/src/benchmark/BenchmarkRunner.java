package benchmark;

import dsu.DSU;
import dsu.DSUFactory;
import graph.Edge;
import graph.GraphGenerator;
import graph.Kruskal;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;

public class BenchmarkRunner {
    private static final int WARMUP_ROUNDS = 5;
    private static final int MEASURE_ROUNDS = 15;
    private static final int DISCARD = 3;

    private static final String[] VARIANTS = {"naive", "rank", "tarjan"};

    public static class Result {
        public final String variant;
        public final int n;
        public final int m;
        public final double timeMs;
        public final long reads;
        public final long writes;
        public final long totalOps;
        public final long mstWeight;

        public Result(String variant, int n, int m, double timeMs,
                      long reads, long writes, long mstWeight) {
            this.variant = variant;
            this.n = n;
            this.m = m;
            this.timeMs = timeMs;
            this.reads = reads;
            this.writes = writes;
            this.totalOps = reads + writes;
            this.mstWeight = mstWeight;
        }

        public String toCsv() {
            return String.format("%s,%d,%d,%.4f,%d,%d,%d,%d",
                    variant, n, m, timeMs, reads, writes, totalOps, mstWeight);
        }
    }

    public List<Result> run(int n, int m, long seed) {
        return run(n, m, seed, VARIANTS);
    }

    public List<Result> run(int n, int m, long seed, String[] variants) {
        Edge[] baseEdges = GraphGenerator.random(n, m, 1_000_000, seed);
        List<Result> results = new ArrayList<>();

        for (String variant : variants) {
            Result result = runVariant(variant, n, baseEdges);
            results.add(result);
        }

        return results;
    }

    public List<Result> runAdversarial(int n) {
        return runAdversarial(n, VARIANTS);
    }

    public List<Result> runAdversarial(int n, String[] variants) {
        Edge[] baseEdges = GraphGenerator.adversarial(n);
        List<Result> results = new ArrayList<>();

        for (String variant : variants) {
            Result result = runVariant(variant, n, baseEdges);
            results.add(result);
        }

        return results;
    }

    private Result runVariant(String variant, int n, Edge[] baseEdges) {
        for (int i = 0; i < WARMUP_ROUNDS; i++) {
            DSU dsu = DSUFactory.create(variant, n);
            Kruskal.solve(baseEdges.clone(), n, dsu);
        }

        System.gc();
        try { Thread.sleep(100); } catch (InterruptedException ignored) {}

        long[] times = new long[MEASURE_ROUNDS];
        long lastReads = 0, lastWrites = 0, lastMst = 0;

        for (int i = 0; i < MEASURE_ROUNDS; i++) {
            DSU dsu = DSUFactory.create(variant, n);
            Edge[] edges = baseEdges.clone();

            long start = System.nanoTime();
            long mst = Kruskal.solve(edges, n, dsu);
            long end = System.nanoTime();

            times[i] = end - start;
            lastReads = dsu.getMetrics().getReads();
            lastWrites = dsu.getMetrics().getWrites();
            lastMst = mst;
        }

        Arrays.sort(times);
        long sum = 0;
        int count = MEASURE_ROUNDS - 2 * DISCARD;
        for (int i = DISCARD; i < MEASURE_ROUNDS - DISCARD; i++) {
            sum += times[i];
        }
        double avgMs = (sum / (double) count) / 1_000_000.0;

        return new Result(variant, n, baseEdges.length, avgMs,
                          lastReads, lastWrites, lastMst);
    }
}
