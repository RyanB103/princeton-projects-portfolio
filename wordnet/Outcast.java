import edu.princeton.cs.algs4.In;
import edu.princeton.cs.algs4.StdOut;

public class Outcast {

    private WordNet wordnet;

    // constructor takes a WordNet object
    public Outcast(WordNet wordnet) {
        // IllArgEx check
        if (wordnet == null) throw new IllegalArgumentException("wordnet null");
        this.wordnet = wordnet;
    }

    // given an array of WordNet nouns, return an outcast
    public String outcast(String[] nouns) {

        String outcast = null;
        int distanceMax = -1;

        // iterate through noun a in string[]
        for (String a : nouns) {
            // sum of distance a to rest
            int distanceSum = 0;

            // compute distance from a for all
            for (String b : nouns) {
                distanceSum += wordnet.distance(a, b);
            }

            // compare
            if (distanceSum > distanceMax) {
                distanceMax = distanceSum;
                outcast = a;
            }
        }
        return outcast;
    }

    // test client (see below)
    public static void main(String[] args) {
        WordNet wordnet = new WordNet(args[0], args[1]);
        Outcast outcast = new Outcast(wordnet);
        for (int t = 2; t < args.length; t++) {
            In in = new In(args[t]);
            String[] nouns = in.readAllStrings();
            StdOut.println(args[t] + ": " + outcast.outcast(nouns));
        }
    }

}
