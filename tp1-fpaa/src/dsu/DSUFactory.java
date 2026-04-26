package dsu;

public class DSUFactory {
    public static DSU create(String type, int n) {
        return switch (type.toLowerCase()) {
            case "naive" -> new DSUNaive(n);
            case "rank" -> new DSURank(n);
            case "tarjan" -> new DSUTarjan(n);
            default -> throw new IllegalArgumentException("Tipo desconhecido: " + type);
        };
    }
}
