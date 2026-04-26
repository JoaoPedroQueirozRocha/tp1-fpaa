package dsu;

public class DSUNaive extends AbstractDSU {

    public DSUNaive(int n) {
        super(n);
    }

    @Override
    public int find(int x) {
        while (getParent(x) != x) {
            x = getParent(x);
        }
        return x;
    }

    @Override
    public void unite(int x, int y) {
        int rootX = find(x);
        int rootY = find(y);
        if (rootX != rootY) {
            setParent(rootX, rootY);
        }
    }
}
