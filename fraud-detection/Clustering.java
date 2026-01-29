import edu.princeton.cs.algs4.CC;
import edu.princeton.cs.algs4.Edge;
import edu.princeton.cs.algs4.EdgeWeightedGraph;
import edu.princeton.cs.algs4.KruskalMST;
import edu.princeton.cs.algs4.MinPQ;
import edu.princeton.cs.algs4.Point2D;
import edu.princeton.cs.algs4.StdOut;
import edu.princeton.cs.algs4.StdRandom;

public class Clustering {
    // Connected components object to identify
    // which cluster each location is in
    private CC connect;
    // number of clusters for reducing dimensions
    private int clustercount;
    // number of locations
    private int m;

    // run the clustering algorithm and create the clusters
    public Clustering(Point2D[] locations, int k) {
        // Corner cases
        if (locations == null) {
            throw new IllegalArgumentException("Point(s) == null");
        }
        m = locations.length;
        if (!(k >= 1 && k <= m)) {
            throw new IllegalArgumentException("k not in range 1 to m");
        }
        EdgeWeightedGraph location = new EdgeWeightedGraph(m);
        EdgeWeightedGraph clusters = new EdgeWeightedGraph(m);
        double dist;
        // Link each point to all others (but not themselves)
        // and add to locations graph with distance as weights
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < m; j++) {
                dist = locations[i].distanceTo(locations[j]);
                if (dist != 0) {
                    Edge a = new Edge(i, j, dist);
                    location.addEdge(a);
                }
            }
        }
        // Find MST and make minPQ to consider only minimum distances m - k
        KruskalMST mst = new KruskalMST(location);
        MinPQ<Edge> pq = new MinPQ<>();
        // add all mst edges to MinPQ
        for (Edge temp : mst.edges()) {
            pq.insert(temp);
        }

        Edge temp;
        // Consider minimum m-k distances and add to clusters graph
        for (int i = 0; i < m - k; i++) {
            temp = pq.delMin();
            clusters.addEdge(temp);
        }
        // initalize connected components with final cluster graph
        connect = new CC(clusters);
        // save cluster count for reducing dim
        clustercount = k;
        // StdOut.println("clusters:    " + clusters.toString());
    }

    // return the cluster of the ith location
    public int clusterOf(int i) {
        if (!(i >= 0 && i <= m - 1)) {
            throw new IllegalArgumentException("i is not in range 0 to m-1");
        }
        // return int of cluster number for specific location i
        return connect.id(i);
    }

    // use the clusters to reduce the dimensions of an input
    public int[] reduceDimensions(int[] input) {
        if (input == null) {
            throw new IllegalArgumentException("input = null");
        }
        if (input.length != m) {
            throw new IllegalArgumentException("input length != m");
        }
        int[] reddim = new int[clustercount];
        // Identify which cluster each transaction belongs to
        // add to input[cluster] for each transaction
        for (int i = 0; i < input.length; i++) {
            int cluster = connect.id(i);
            reddim[cluster] = reddim[cluster] + input[i];
        }
        return reddim;
    }

    // unit testing (required)
    public static void main(String[] args) {
        int c = Integer.parseInt(args[0]);
        int p = Integer.parseInt(args[1]);
        Point2D[] centers = new Point2D[c];
        int count = 0;
        // Generate c center points and populate array
        for (int i = 0; i < c; i++) {
            double x = 10000;
            double y = 10000;
            double dist;
            // if first iteration take any value
            if (i == 0) {
                x = StdRandom.uniformDouble(0, 1000);
                y = StdRandom.uniformDouble(0, 1000);
            }
            else {
                // check new point for distance to all others
                // and only add if dist <= 4
                // use count to track how many points we need to check against
                for (int j = 0; j < count; j++) {
                    Point2D temp = new Point2D(x, y);
                    dist = centers[j].distanceTo(temp);
                    while (!(dist <= 4)) {
                        x = StdRandom.uniformDouble(0, 1000);
                        y = StdRandom.uniformDouble(0, 1000);
                        temp = new Point2D(x, y);
                        dist = centers[j].distanceTo(temp);
                    }
                }
            }
            Point2D temp = new Point2D(x, y);
            centers[i] = temp;
            count++;
        }

        Point2D[] locations = new Point2D[c * p];

        for (int j = 0; j < c; j++) {
            for (int i = 0; i < p; i++) {
                double dist = Double.POSITIVE_INFINITY;
                Point2D temp = new Point2D(0, 0);
                // Generate points in 2x2 square centered on center[j]
                // until dist to center[j] is <= 1
                while (!(dist <= 1)) {
                    double x = StdRandom.uniformDouble(centers[j].x() - 1,
                                                       centers[j].x() + 1);
                    double y = StdRandom.uniformDouble(centers[j].y() - 1,
                                                       centers[j].y() + 1);
                    temp = new Point2D(x, y);
                    dist = centers[j].distanceTo(temp);
                }
                // add point to locations array
                locations[j * p + i] = temp;
            }
        }
        // save cluster int and ensure each one is in the correct cluster.
        Clustering test = new Clustering(locations, c);
        for (int i = 0; i < c; i++) {
            int cluster = test.clusterOf(i);
            for (int j = c; j < p; j++) {
                if (!(test.clusterOf(j) == cluster)) {
                    StdOut.println("Error!");
                }
            }
        }

    }
}
