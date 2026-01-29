public class WeakLearner {

    // dimension
    private int dimensionPredictor;
    // threshold value
    private int valuePredictor;
    // sign (0 or 1)
    private int signPredictor;
    // dimensional int k
    private final int k;

    // train the weak learner
    public WeakLearner(int[][] input, double[] weights, int[] labels) {

        // null checks
        if (input == null || weights == null || labels == null) {
            throw new IllegalArgumentException("arg null");
        }

        // validate inputs
        // no negative weights, labels must be 0 or 1, must have a input
        if (input.length == 0) {
            throw new IllegalArgumentException("must have at least one input");
        }

        // make sure lengths compatible
        if (weights.length != input.length || labels.length != input.length) {
            throw new IllegalArgumentException("lengths incompatible");
        }

        // check if any input lengths are 0
        for (int i = 0; i < input.length; i++) {
            if (input[i].length == 0) {
                throw new IllegalArgumentException("input length is 0");
            }
        }

        // make sure all weights positive
        for (int i = 0; i < weights.length; i++) {
            if (weights[i] < 0) {
                throw new IllegalArgumentException("weights must be positive");
            }
        }

        // make sure all labels are 0 or 1
        for (int i = 0; i < labels.length; i++) {
            if (labels[i] != 0 && labels[i] != 1) {
                throw new IllegalArgumentException("labels must be 0 or 1");
            }
        }

        // initialize k's value
        k = input[0].length;

        // initialize best score, dp, vp, and sp
        double bestScore = -1;
        int bestDp = 0;
        int bestVp = 0;
        int bestSp = 0;
        // length n to iterate through
        int n = input.length;

        // pick weak learner that gives highest total weight of correct predictions

        // search over all possible weak learners using for loops
        for (int dp = 0; dp < k; dp++) {
            for (int i = 0; i < n; i++) {

                int vp = input[i][dp];
                double score1 = 0;
                double score2 = 0;

                for (int j = 0; j < n; j++) {

                    int x = input[j][dp];

                    int pred1 = 1;
                    if (x <= vp) {
                        pred1 = 0;
                    }

                    // other option (0 or 1)
                    int pred2 = 1 - pred1;

                    if (pred1 == labels[j]) score1 += weights[j];
                    if (pred2 == labels[j]) score2 += weights[j];

                }

                // check if score 1 best, update if so
                if (score1 > bestScore) {
                    // update best
                    bestScore = score1;
                    bestDp = dp;
                    bestVp = vp;
                    bestSp = 0;
                }

                // check if score 2 best, update if so
                if (score2 > bestScore) {
                    // update best
                    bestScore = score2;
                    bestDp = dp;
                    bestVp = vp;
                    bestSp = 1;
                }
            }
        }

        // update predictors with best
        dimensionPredictor = bestDp;
        valuePredictor = bestVp;
        signPredictor = bestSp;
    }

    // return the prediction of the learner for a new sample
    public int predict(int[] sample) {

        // null check
        if (sample == null) {
            throw new IllegalArgumentException("sample argument null");
        }

        // make sure sample length compatible
        if (sample.length != k) {
            throw new IllegalArgumentException("sample length incompatible");
        }

        // apply stump to new sample

        // read coordinate
        int x = sample[dimensionPredictor];

        // compare against threshold and return prediction
        if (x <= valuePredictor) {
            // (0 or 1)
            return signPredictor;
        }
        else {
            // other option
            return (1 - signPredictor);
        }
    }

    // return the dimension the learner uses to separate the data
    public int dimensionPredictor() {
        return dimensionPredictor;
    }

    // return the value the learner uses to separate the data
    public int valuePredictor() {
        return valuePredictor;
    }

    // return the sign the learner uses to separate the data
    public int signPredictor() {
        return signPredictor;
    }

    // unit testing
    public static void main(String[] args) {

    }
}
