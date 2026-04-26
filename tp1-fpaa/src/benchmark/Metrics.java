package benchmark;

public class Metrics {
    private long reads;
    private long writes;

    public void incrementReads() { reads++; }
    public void incrementWrites() { writes++; }
    public long getReads() { return reads; }
    public long getWrites() { return writes; }
    public long getTotal() { return reads + writes; }

    public void reset() {
        reads = 0;
        writes = 0;
    }
}
