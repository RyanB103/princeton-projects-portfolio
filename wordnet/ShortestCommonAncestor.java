import edu.princeton.cs.algs4.BreadthFirstDirectedPaths;
import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.In;
import edu.princeton.cs.algs4.Queue;
import edu.princeton.cs.algs4.StdIn;
import edu.princeton.cs.algs4.StdOut;

public class ShortestCommonAncestor {

    // private Digraph graph
    private Digraph graph;

    // constructor takes a rooted DAG as argument
    public ShortestCommonAncestor(Digraph G) {

        // IllArgEx check
        if (G == null) throw new IllegalArgumentException("");

        graph = new Digraph(G);
    }

    // length of shortest ancestral path between v and w
    public int length(int v, int w) {

        // out of bounds vertices check
        if (v < 0 || v >= graph.V() || w < 0 || w >= graph.V()) {
            throw new IllegalArgumentException("vertex out of bounds");
        }

        // use Queue because its iterable
        Queue<Integer> q1 = new Queue<>();
        Queue<Integer> q2 = new Queue<>();

        q1.enqueue(v);
        q2.enqueue(w);

        // use lengthSubset
        return lengthSubset(q1, q2);

    }


    // a shortest common ancestor of vertices v and w
    public int ancestor(int v, int w) {

        // out of bounds vertices check
        if (v < 0 || v >= graph.V() || w < 0 || w >= graph.V()) {
            throw new IllegalArgumentException("vertex out of bounds");
        }

        // use Queue because its iterable
        Queue<Integer> q1 = new Queue<>();
        Queue<Integer> q2 = new Queue<>();

        q1.enqueue(v);
        q2.enqueue(w);

        // use ancestorSubset
        return ancestorSubset(q1, q2);
    }

    // length of shortest ancestral path of vertex subsets A and B
    public int lengthSubset(Iterable<Integer> subsetA, Iterable<Integer> subsetB) {

        // check if iterable arg contains null or zero vertices
        if (subsetA == null || subsetB == null) {
            throw new IllegalArgumentException("subset null");
        }
        for (Integer a : subsetA) {
            if (a == null) {
                throw new IllegalArgumentException("vertix null within subsetA");
            }
            if (a < 0 || a >= graph.V()) {
                throw new IllegalArgumentException("vertix out of bounds in subsetA");

            }
        }
        for (Integer b : subsetB) {
            if (b == null) {
                throw new IllegalArgumentException("vertix null within subsetB");
            }
            if (b < 0 || b >= graph.V()) {
                throw new IllegalArgumentException("vertix out of bounds in subsetB");
            }
        }

        BreadthFirstDirectedPaths vBFS = new BreadthFirstDirectedPaths(graph, subsetA);
        BreadthFirstDirectedPaths wBFS = new BreadthFirstDirectedPaths(graph, subsetB);

        // max distance possible
        int minDist = Integer.MAX_VALUE;

        // loop over every vertex and check if both can reach
        // comparing total distances to minDist
        for (int i = 0; i < graph.V(); i++) {
            if (vBFS.hasPathTo(i) && wBFS.hasPathTo(i)) {
                int total = vBFS.distTo(i) + wBFS.distTo(i);
                if (total < minDist) {
                    minDist = total;
                }
            }
        }
        // mindist never found, return -1
        if (minDist == Integer.MAX_VALUE) return -1;
        else return minDist;
    }

    // a shortest common ancestor of vertex subsets A and B
    public int ancestorSubset(Iterable<Integer> subsetA, Iterable<Integer> subsetB) {

        // check if iterable arg contains null or zero vertices
        if (subsetA == null || subsetB == null) {
            throw new IllegalArgumentException("subset null");
        }
        for (Integer a : subsetA) {
            if (a == null) {
                throw new IllegalArgumentException("vertix null within subsetA");
            }
            if (a < 0 || a >= graph.V()) {
                throw new IllegalArgumentException("vertix out of bounds in subsetA");
            }
        }
        for (Integer b : subsetB) {
            if (b == null) {
                throw new IllegalArgumentException("vertix null within subsetB");
            }
            if (b < 0 || b >= graph.V()) {
                throw new IllegalArgumentException("vertix out of bounds in subsetB");
            }
        }

        BreadthFirstDirectedPaths vBFS = new BreadthFirstDirectedPaths(graph, subsetA);
        BreadthFirstDirectedPaths wBFS = new BreadthFirstDirectedPaths(graph, subsetB);

        // max distance possible
        int minDist = Integer.MAX_VALUE;
        // sets ancestor to -1 because it's an impossible location of an ancestor
        int ancestor = -1;

        // loop over every vertex and check if both can reach
        // comparing total distances to minDist
        // update ancestor if so
        for (int i = 0; i < graph.V(); i++) {
            if (vBFS.hasPathTo(i) && wBFS.hasPathTo(i)) {
                int total = vBFS.distTo(i) + wBFS.distTo(i);
                if (total < minDist) {
                    minDist = total;
                    ancestor = i;
                }
            }
        }
        return ancestor;
    }

    // unit testing (required)
    public static void main(String[] args) {

        // from checklist

        In in = new In(args[0]);
        Digraph G = new Digraph(in);
        ShortestCommonAncestor sca = new ShortestCommonAncestor(G);
        while (!StdIn.isEmpty()) {
            int v = StdIn.readInt();
            int w = StdIn.readInt();
            int length = sca.length(v, w);
            int ancestor = sca.ancestor(v, w);
            StdOut.printf("length = %d, ancestor = %d\n", length, ancestor);
        }
        //
        Queue<Integer> a = new Queue<>();
        a.enqueue(1);
        a.enqueue(2);
        Queue<Integer> b = new Queue<>();
        b.enqueue(3);
        b.enqueue(4);
        StdOut.println(sca.lengthSubset(a, b));

    }

}
