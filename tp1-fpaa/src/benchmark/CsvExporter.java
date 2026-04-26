package benchmark;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class CsvExporter {
    private static final String HEADER = "variante,n,m,tempo_ms,reads,writes,total_ops,mst_peso";

    public static void export(String filePath, List<BenchmarkRunner.Result> results) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            pw.println(HEADER);
            for (BenchmarkRunner.Result r : results) {
                pw.println(r.toCsv());
            }
        }
        System.out.println("  -> Exportado: " + filePath);
    }

    public static void append(String filePath, List<BenchmarkRunner.Result> results) throws IOException {
        java.io.File file = new java.io.File(filePath);
        boolean isNew = !file.exists() || file.length() == 0;

        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath, true))) {
            if (isNew) {
                pw.println(HEADER);
            }
            for (BenchmarkRunner.Result r : results) {
                pw.println(r.toCsv());
            }
        }
    }
}
