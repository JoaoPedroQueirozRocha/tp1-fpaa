import benchmark.BenchmarkRunner;
import benchmark.CsvExporter;
import java.util.ArrayList;
import java.util.List;

public class App {

    private static final long SEED = 42L;
    private static final String RESULTS_DIR = "results/";

    public static void main(String[] args) throws Exception {
        System.out.println("=== TP1 FPAA - Union-Find Benchmark ===\n");

        BenchmarkRunner runner = new BenchmarkRunner();

        cenarioA(runner);
        cenarioB(runner);
        cenarioC(runner);
        cenarioD(runner);

        System.out.println("\n=== Benchmarks concluidos! Resultados em " + RESULTS_DIR + " ===");
    }

    /**
     * Cenario A: Grafo esparso (m = 5n), escalando n.
     * Naive limitado a n <= 50.000 para nao travar.
     */
    private static void cenarioA(BenchmarkRunner runner) throws Exception {
        System.out.println("--- Cenario A: Esparso (m=5n), escalando n ---");

        int[] sizes = {100, 500, 1_000, 5_000, 10_000, 50_000, 100_000, 500_000, 1_000_000};
        int naiveLimit = 50_000;

        List<BenchmarkRunner.Result> allResults = new ArrayList<>();

        for (int n : sizes) {
            int m = 5 * n;
            System.out.printf("  n=%,d  m=%,d", n, m);

            String[] variants = n <= naiveLimit
                    ? new String[]{"naive", "rank", "tarjan"}
                    : new String[]{"rank", "tarjan"};

            List<BenchmarkRunner.Result> results = runner.run(n, m, SEED, variants);
            allResults.addAll(results);

            for (BenchmarkRunner.Result r : results) {
                System.out.printf("  [%s: %.2fms, ops=%,d, mst=%d]", r.variant, r.timeMs, r.totalOps, r.mstWeight);
            }
            System.out.println();
        }

        CsvExporter.export(RESULTS_DIR + "cenario_a.csv", allResults);
    }

    /**
     * Cenario B: n fixo = 10.000, variando m.
     */
    private static void cenarioB(BenchmarkRunner runner) throws Exception {
        System.out.println("\n--- Cenario B: n=10.000 fixo, variando m ---");

        int n = 10_000;
        int[] mValues = {n, 5 * n, 10 * n, 50 * n, (int)(n * Math.log(n) / Math.log(2))};

        List<BenchmarkRunner.Result> allResults = new ArrayList<>();

        for (int m : mValues) {
            System.out.printf("  n=%,d  m=%,d", n, m);

            List<BenchmarkRunner.Result> results = runner.run(n, m, SEED);
            allResults.addAll(results);

            for (BenchmarkRunner.Result r : results) {
                System.out.printf("  [%s: %.2fms, ops=%,d]", r.variant, r.timeMs, r.totalOps);
            }
            System.out.println();
        }

        CsvExporter.export(RESULTS_DIR + "cenario_b.csv", allResults);
    }

    /**
     * Cenario C: Adversarial (cadeia linear). Worst-case do Naive.
     * Naive limitado a n <= 20.000.
     */
    private static void cenarioC(BenchmarkRunner runner) throws Exception {
        System.out.println("\n--- Cenario C: Adversarial (worst-case Naive) ---");

        int[] sizes = {100, 500, 1_000, 5_000, 10_000, 20_000, 50_000, 100_000};
        int naiveLimit = 20_000;

        List<BenchmarkRunner.Result> allResults = new ArrayList<>();

        for (int n : sizes) {
            System.out.printf("  n=%,d (adversarial)", n);

            String[] variants = n <= naiveLimit
                    ? new String[]{"naive", "rank", "tarjan"}
                    : new String[]{"rank", "tarjan"};

            List<BenchmarkRunner.Result> results = runner.runAdversarial(n, variants);
            allResults.addAll(results);

            for (BenchmarkRunner.Result r : results) {
                System.out.printf("  [%s: %.2fms, ops=%,d]", r.variant, r.timeMs, r.totalOps);
            }
            System.out.println();
        }

        CsvExporter.export(RESULTS_DIR + "cenario_c.csv", allResults);
    }

    /**
     * Cenario D: Realista (m = n*log(n)), escalando n.
     */
    private static void cenarioD(BenchmarkRunner runner) throws Exception {
        System.out.println("\n--- Cenario D: Realista (m=n*log(n)), escalando n ---");

        int[] sizes = {100, 500, 1_000, 5_000, 10_000, 50_000, 100_000, 500_000, 1_000_000};
        int naiveLimit = 50_000;

        List<BenchmarkRunner.Result> allResults = new ArrayList<>();

        for (int n : sizes) {
            int m = (int)(n * Math.log(n) / Math.log(2));
            if (m < n - 1) m = n - 1;
            System.out.printf("  n=%,d  m=%,d", n, m);

            String[] variants = n <= naiveLimit
                    ? new String[]{"naive", "rank", "tarjan"}
                    : new String[]{"rank", "tarjan"};

            List<BenchmarkRunner.Result> results = runner.run(n, m, SEED, variants);
            allResults.addAll(results);

            for (BenchmarkRunner.Result r : results) {
                System.out.printf("  [%s: %.2fms, ops=%,d]", r.variant, r.timeMs, r.totalOps);
            }
            System.out.println();
        }

        CsvExporter.export(RESULTS_DIR + "cenario_d.csv", allResults);
    }
}
