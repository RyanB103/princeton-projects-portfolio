import edu.princeton.cs.algs4.Point2D;
import edu.princeton.cs.algs4.StdOut;

import java.util.LinkedList;

public class BoostingAlgorithm {
    // linked list of weak learners
    private LinkedList<WeakLearner> learners;
    // weights
    private double[] weights;
    // reduced inputs
    private int[][] reducedInput;
    // labels
    private int[] labels2;
    // clustering
    private Clustering clusters;
    // int n for labels length
    private int n;


    // create the clusters and initialize your data structures
    public BoostingAlgorithm(int[][] input, int[] labels, Point2D[] locations, int k) {
        // Corner cases
        if (input == null || labels == null || locations == null) {
            throw new IllegalArgumentException("arg null");
        }
        if (input.length == 0) {
            throw new IllegalArgumentException("input length can't be 0");
        }
        if (labels.length != input.length || input[0].length != locations.length) {
            throw new IllegalArgumentException("locations incompatible");
        }
        int m = locations.length;
        if (k < 1 || k > m) {
            throw new IllegalArgumentException("k can't be < 1 or > m");
        }
        for (int i = 0; i < labels.length; i++) {
            if (labels[i] != 0 && labels[i] != 1) {
                throw new IllegalArgumentException("labels must be 0 or 1");
            }
        }

        // create new clustering obj
        clusters = new Clustering(locations, k);
        n = labels.length;
        labels2 = new int[n];
        reducedInput = new int[n][k];
        // reduce transaction summaries and save labels for prediction
        for (int i = 0; i < n; i++) {
            labels2[i] = labels[i];
            reducedInput[i] = clusters.reduceDimensions(input[i]);
        }

        // initialize weights
        weights = new double[n];
        for (int i = 0; i < n; i++) {
            weights[i] = (double) 1 / n;
        }
        // initialize a linked list of weak learners
        learners = new LinkedList<WeakLearner>();
    }

    // return the current weight of the ith point
    public double weightOf(int i) {
        return weights[i];
    }

    // apply one step of the boosting algorithm
    public void iterate() {

        // create a new weak learner with current weights
        WeakLearner learner1 = new WeakLearner(reducedInput, weights, labels2);
        // add to linked list
        learners.add(learner1);

        // update weights based on prediction correctness vs labels
        for (int i = 0; i < n; i++) {
            int pred = learner1.predict(reducedInput[i]);
            if (pred != labels2[i]) {
                // double if wrong prediction
                weights[i] = 2 * weights[i];
            }
        }

        // normalize weights
        double sum = 0;
        for (int i = 0; i < n; i++) {
            sum += weights[i];
        }
        // case for dividing by sum = 0 (1/0 = infinity)
        if (sum == 0) {
            // make weights evenly distributed
            for (int j = 0; j < n; j++) {
                weights[j] = (double) 1 / n;
            }
        }
        else {
            // else divide by sum
            for (int i = 0; i < n; i++) {
                weights[i] = weights[i] / sum;
            }
        }

    }

    // return the prediction of the learner for a new sample
    public int predict(int[] sample) {

        // null check
        if (sample == null) {
            throw new IllegalArgumentException("sample null");
        }

        // reduce sample to dimension k
        int[] reducedSample = clusters.reduceDimensions(sample);

        // keep track of how many predictions for 1 or 0
        int ones = 0;
        int zeros = 0;

        // iterate through predicting and updating prediction
        // for 1 or 0, keeping track of each occurance
        // to later return majority
        for (int i = 0; i < learners.size(); i++) {
            WeakLearner learner2 = learners.get(i);
            int pred = learner2.predict(reducedSample);
            if (pred == 1) ones++;
            else zeros++;
        }
        // return majority prediction
        if (ones > zeros) return 1;
        else return 0;
    }

    // unit testing
    public static void main(String[] args) {

        // read in the terms from a file
        DataSet training = new DataSet(args[0]);
        DataSet testing = new DataSet(args[1]);
        int k = Integer.parseInt(args[2]);
        int bigT = Integer.parseInt(args[3]);

        int[][] trainingInput = training.getInput();
        int[][] testingInput = testing.getInput();
        int[] trainingLabels = training.getLabels();
        int[] testingLabels = testing.getLabels();
        Point2D[] trainingLocations = training.getLocations();

        // train the model
        BoostingAlgorithm model = new BoostingAlgorithm(
                trainingInput, trainingLabels, trainingLocations, k
        );
        for (int t = 0; t < bigT; t++)
            model.iterate();

        // calculate the training data set accuracy
        double trainingAccuracy = 0;
        for (int i = 0; i < training.getN(); i++)
            if (model.predict(trainingInput[i]) == trainingLabels[i])
                trainingAccuracy += 1;
        trainingAccuracy /= training.getN();

        // calculate the test data set accuracy
        double testingAccuracy = 0;
        for (int i = 0; i < testing.getN(); i++)
            if (model.predict(testingInput[i]) == testingLabels[i])
                testingAccuracy += 1;
        testingAccuracy /= testing.getN();

        StdOut.println("Training accuracy of model: " + trainingAccuracy);
        StdOut.println("Test accuracy of model: " + testingAccuracy);
    }
}
