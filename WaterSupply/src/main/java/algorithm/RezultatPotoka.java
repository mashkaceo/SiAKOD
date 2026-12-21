package algorithm;

public class RezultatPotoka {
    private final int maxFlow;
    private final OstatSet ostatSet;

    public RezultatPotoka(int maxFlow, OstatSet ostatSet) {
        this.maxFlow = maxFlow;
        this.ostatSet = ostatSet;
    }

    public int getMaxFlow() {
        return maxFlow;
    }

    public OstatSet getOstatSet() {
        return ostatSet;
    }
}