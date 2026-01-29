import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.In;
import edu.princeton.cs.algs4.Queue;
import edu.princeton.cs.algs4.RedBlackBST;

public class WordNet {
    // synset bst to get all synsets for given index
    private RedBlackBST<Integer, Queue<String>> synsetst;
    // noun bst to make it easier to search directly for noun
    private RedBlackBST<String, Integer> synsetnoun;
    // ShortestCommonAncestor object for sca and distance
    private ShortestCommonAncestor scaobj;

    // constructor takes the name of the two input files
    public WordNet(String synsets, String hypernyms) {
        if (synsets == null || hypernyms == null) {
            throw new IllegalArgumentException("Argument(s) is null");
        }
        // initialize variables
        synsetst = new RedBlackBST<>();
        synsetnoun = new RedBlackBST<>();
        In syn = new In(synsets);
        String synsetline;
        String[] synsetsplit;
        String[] synsetsplitterms;
        int synindex;
        // use first read of synset file to determine size of Digraph for hypernyms
        int maxid = 0;
        // read each line, split via coma first, then split different synsets
        while (!syn.isEmpty()) {
            Queue<String> synsetq = new Queue<>();
            synsetline = syn.readLine();
            synsetsplit = synsetline.split(",");
            synsetsplitterms = synsetsplit[1].split(" ");
            synindex = Integer.parseInt(synsetsplit[0]);
            // update maxid if > previous
            if (synindex > maxid) {
                maxid = synindex;
            }
            // enqueue each different synset and map to index
            // and add all different synsets to nouns bst
            for (int i = 0; i < synsetsplitterms.length; i++) {
                synsetq.enqueue(synsetsplitterms[i]);
                synsetnoun.put(synsetsplitterms[i], synindex);
            }
            synsetst.put(synindex, synsetq);
        }
        String hyperline;
        int hypindex;
        In hyperread = new In(hypernyms);
        // number of id is same for synset/hypernyms so take maxid from synsets loop
        Digraph hyper = new Digraph(maxid + 1);
        // Split id and each hypernym.
        while (!hyperread.isEmpty()) {
            hyperline = hyperread.readLine();
            String[] hypersplit = hyperline.split(",");
            hypindex = Integer.parseInt(hypersplit[0]);
            // add each hypernym to digraph
            for (int i = 1; i < hypersplit.length; i++) {
                hyper.addEdge(hypindex, Integer.parseInt(hypersplit[i]));
            }
        }
        // initialize shortestcommonancestor
        scaobj = new ShortestCommonAncestor(hyper);
    }

    // the set of all WordNet nouns
    public Iterable<String> nouns() {
        return synsetnoun.keys();
    }

    // is the word a WordNet noun?
    public boolean isNoun(String word) {
        return synsetnoun.contains(word);
    }

    // a synset (second field of synsets.txt) that is a shortest common ancestor
    // of noun1 and noun2 (defined below)
    public String sca(String noun1, String noun2) {
        if (!isNoun(noun1) || !isNoun(noun2)) {
            throw new IllegalArgumentException("Argument(s) are not nouns");
        }
        // make queues and add each noun index
        Queue<String> synsetq;
        Queue<Integer> v = new Queue<>();
        v.enqueue(synsetnoun.get(noun1));
        Queue<Integer> w = new Queue<>();
        w.enqueue(synsetnoun.get(noun2));
        // get ancestor subset and get the queue of Strings for that index
        synsetq = synsetst.get(scaobj.ancestorSubset(v, w));
        return synsetq.toString();
    }

    // distance between noun1 and noun2 (defined below)
    public int distance(String noun1, String noun2) {
        if (!isNoun(noun1) || !isNoun(noun2)) {
            throw new IllegalArgumentException("Argument(s) are not nouns");
        }
        // make queues and add each noun index
        Queue<Integer> v = new Queue<>();
        v.enqueue(synsetnoun.get(noun1));
        Queue<Integer> w = new Queue<>();
        w.enqueue(synsetnoun.get(noun2));
        // return length
        return scaobj.lengthSubset(v, w);

    }

    // unit testing
    public static void main(String[] args) {

    }

}
