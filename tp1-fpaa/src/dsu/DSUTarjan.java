package dsu;

public class DSUTarjan extends AbstractDSU {
    private final int[] rank;

    public DSUTarjan(int n) {
        super(n);
        this.rank = new int[n];
    }

    @Override
    public int find(int x) {
        if (getParent(x) != x) {
            setParent(x, find(getParent(x)));
        }
        return getParent(x);
    }

    @Override
    public void unite(int x, int y) {
        int rootX = find(x);
        int rootY = find(y);
        if (rootX == rootY) return;

        if (rank[rootX] < rank[rootY]) {
            setParent(rootX, rootY);
        } else if (rank[rootX] > rank[rootY]) {
            setParent(rootY, rootX);
        } else {
            setParent(rootY, rootX);
            rank[rootX]++;
        }
    }
}
