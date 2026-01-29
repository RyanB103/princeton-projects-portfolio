import edu.princeton.cs.algs4.IndexMinPQ;
import edu.princeton.cs.algs4.Picture;

import java.awt.Color;

public class SeamCarver {
    // Picture width
    private int width;
    // Picture Height
    private int height;
    // Colour of each pixel
    private Color[][] pixels;
    // Color of each pixel (transposed image)
    private Color[][] pixelstranspose;
    // Picture itself
    private Picture pic;
    // energy of pixel array
    private double[][] energy;


    // create a seam carver object based on the given picture
    public SeamCarver(Picture picture) {
        if (picture == null) {
            throw new IllegalArgumentException("picture is null");
        }
        pic = new Picture(picture);
        height = picture.height();
        width = picture.width();
        pixels = new Color[width][height];
        pixelstranspose = new Color[height][width];
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                pixels[i][j] = picture.get(i, j);
                pixelstranspose[j][i] = pixels[i][j];
            }
        }
    }

    // current picture
    public Picture picture() {
        return new Picture(pic);
    }

    // width of current picture
    public int width() {
        return width;
    }

    // height of current picture
    public int height() {
        return height;
    }

    // private helper method to find delta x squared
    private double energyxsquare(int x, int y, int pixeltype) {
        // pixel to check to the left
        int offset = 0;
        // pixel to check to the right
        int offset2 = 0;
        // if pixeltype = 0, x is not in first row or last row
        if (pixeltype == 0) {
            offset = 1;
            offset2 = -1;
        }
        // if pixeltype = 1, x is in first row
        else if (pixeltype == 1) {
            offset = width - 1;
            offset2 = 1;
        }
        // if pixeltype = 2, x is in last row
        else if (pixeltype == 2) {
            offset = -1;
            offset2 = -x;
        }
        // Formulas
        int rx = pixels[x + offset][y].getRed() - pixels[x + offset2][y].getRed();
        int gx = pixels[x + offset][y].getGreen() - pixels[x + offset2][y].getGreen();
        int bx = pixels[x + offset][y].getBlue() - pixels[x + offset2][y].getBlue();
        // return square
        double deltaxsquare = rx * rx + gx * gx + bx * bx;
        return deltaxsquare;
    }

    // private helper method to find delta y squared
    private double energyysquare(int x, int y, int pixeltype) {
        // pixel to check to the left
        int offset = 0;
        // pixel to check to the right
        int offset2 = 0;
        // if pixeltype = 0, y is not in first row or last row
        if (pixeltype == 0) {
            offset = 1;
            offset2 = -1;
        }
        // if pixeltype = 1, y is in first row
        else if (pixeltype == 1) {
            offset = height - 1;
            offset2 = 1;
        }
        // if pixeltype = 2, y is in last row
        else if (pixeltype == 2) {
            offset = -1;
            offset2 = -y;
        }
        // Formulas
        int rx = pixels[x][y + offset].getRed() - pixels[x][y + offset2].getRed();
        int gx = pixels[x][y + offset].getGreen() - pixels[x][y + offset2].getGreen();
        int bx = pixels[x][y + offset].getBlue() - pixels[x][y + offset2].getBlue();
        // Return square
        double deltaysquare = rx * rx + gx * gx + bx * bx;
        return deltaysquare;
    }

    // energy of pixel at column x and row y
    public double energy(int x, int y) {
        if (x > width - 1 || x < 0 || y > height - 1 || y < 0) {
            throw new IllegalArgumentException("argument(s) out of range");
        }

        // Initialize
        double deltaxsquare = 0;
        double deltaysquare = 0;
        // Check if x is first col, last col, or not in either, and call
        // helper method accordingly
        // Ensure width != 1 as out of bounds otherwise
        if (width != 1) {
            if (x == 0) {
                deltaxsquare = energyxsquare(x, y, 1);
            }
            if (x == width - 1) {
                deltaxsquare = energyxsquare(x, y, 2);
            }
            if (!(x == 0 || x == width - 1)) {
                deltaxsquare = energyxsquare(x, y, 0);
            }
        }
        // Check if y is first row, last row, or not in either, and call
        // helper method accordingly
        // Ensure height != 1 as out of bounds otherwise
        if (height != 1) {
            if (y == 0) {
                deltaysquare = energyysquare(x, y, 1);
            }

            if (y == height - 1) {
                deltaysquare = energyysquare(x, y, 2);
            }

            if (!(y == 0 || y == height - 1)) {
                deltaysquare = energyysquare(x, y, 0);
            }
        }

        // Return square root of delta squares
        return Math.sqrt(deltaxsquare + deltaysquare);
    }

    // sequence of indices for horizontal seam
    public int[] findHorizontalSeam() {
        int tempheight = height;
        height = width;
        width = tempheight;
        Color[][] temppixels = pixels;
        pixels = pixelstranspose;
        int[] seam = findVerticalSeam();
        pixels = temppixels;
        width = height;
        height = tempheight;
        return seam;

    }

    private class DijkstraSP {

        // Tracks edges linking vertexes
        private int[] edgeTo;
        // Cumulative dist from start to point x
        private double[] distTo;
        // PQ for mindist
        private IndexMinPQ<Double> pq;
        // end index of first x we path to on bottom row
        private int endidx;

        // DijkstraSP Algo from Lecture slides
        private DijkstraSP(double[][] energy) {
            // Initialize edgeto/distto/pq
            edgeTo = new int[width * height];
            distTo = new double[width * height];
            pq = new IndexMinPQ<Double>(width * height);
            // set dist to all vertex to infinity
            for (int v = 0; v < width * height; v++) {
                distTo[v] = Double.POSITIVE_INFINITY;
            }
            // initialize first row x to their energy values and insert
            // energy val into pq, set all edgeTo to -1 (no link)
            for (int x = 0; x < width; x++) {
                distTo[x] = energy[x][0];
                pq.insert(x, distTo[x]);
                edgeTo[x] = -1;
            }
            // Delete minimum dist, get key (index), transcribe index to x/y vals
            while (!pq.isEmpty()) {
                int indx = pq.delMin();
                int x = indx % width;

                int y = indx / width;
                // break if x is last row
                if (y == height - 1) {
                    endidx = indx;
                    break;
                }
                // if not at last y row check x below, depending on if x is in
                // first/last row (no left if first, no right if last)
                if (x > 0) {
                    relax(indx, x - 1, y + 1);
                }
                if (x < width - 1) {
                    relax(indx, x + 1, y + 1);
                }
                relax(indx, x, y + 1);
            }
        }

        // relax edges
        private void relax(int v, int x, int y) {
            // w = index in distTo
            int w = x + y * width;
            // If current dist > new dist, update to be new dist
            // save previous edge for backwards seam traversal
            if (distTo[w] > distTo[v] + energy[x][y]) {
                distTo[w] = distTo[v] + energy[x][y];
                edgeTo[w] = v;
                // Update pq with new min w or add if its new
                if (pq.contains(w)) {
                    pq.decreaseKey(w, distTo[w]);
                }
                else pq.insert(w, distTo[w]);
            }
        }
    }

    // sequence of indices for vertical seam
    public int[] findVerticalSeam() {
        // Initialize and fill energy array
        energy = new double[width][height];
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                energy[i][j] = energy(i, j);
            }
        }
        // Initialize shortest path, seamindex and spEndx value
        // (for backwards traversal)
        DijkstraSP path = new DijkstraSP(energy);
        int[] seamindex = new int[height];
        // set up previndx as the end of the shortest path from the first
        // x we hit on bottom row
        // copy edgeto so we can trace back through the path
        int previndx = path.endidx;
        int[] edgeto = path.edgeTo;
        // track shortest path back thru and add in reverse order to seam array
        for (int i = height - 1; i >= 0; i--) {
            seamindex[i] = previndx % width;
            previndx = edgeto[previndx];
        }
        return seamindex;
    }

    // remove horizontal seam from current picture
    public void removeHorizontalSeam(int[] seam) {
        if (height == 1) {
            throw new IllegalArgumentException("height = 1");
        }

        // check if seam is null
        if (seam == null) throw new IllegalArgumentException("null seam");

        // check if called with wrong length
        if (seam.length != width) {
            throw new IllegalArgumentException("wrong seam length");
        }

        // check if valid seam (outside height or differ more than 1)
        // outside bounds:
        for (int i = 0; i < seam.length; i++) {
            if (seam[i] < 0 || seam[i] >= height) {
                throw new IllegalArgumentException("seam outside bounds");
            }
        }
        // differ more than 1:
        for (int i = 0; i < seam.length - 1; i++) {
            double difference = Math.abs(seam[i] - seam[i + 1]);
            if (difference > 1) {
                throw new IllegalArgumentException("differ by more than 1");
            }
        }


        // create new seamremoved pixel array (and transpose)
        Color[][] newPixels = new Color[width][height - 1];
        Color[][] newPixelsTranspose = new Color[height - 1][width];

        // iterate through each picture
        // copy if not seam, skip if seam
        // iterate through each column
        for (int i = 0; i < width; i++) {

            int row = 0;

            // iterate through each row
            for (int j = 0; j < height; j++) {
                if (j != seam[i]) {
                    newPixels[i][row] = pixels[i][j];
                    row++;
                }
            }

        }

        // update pixels array and height value
        pixels = newPixels;
        pixelstranspose = newPixelsTranspose;
        height = height - 1;

        // update picture after seam removed and copy to transpose
        Picture updatedPic = new Picture(width, height);
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                updatedPic.set(i, j, pixels[i][j]);
                pixelstranspose[j][i] = pixels[i][j];
            }
        }
        pic = updatedPic;
    }

    // remove vertical seam from current picture
    public void removeVerticalSeam(int[] seam) {
        // check if seam is null
        if (seam == null) throw new IllegalArgumentException("null seam");

        // check if called with wrong length
        if (seam.length != height) {
            throw new IllegalArgumentException("wrong seam length");
        }

        // check if valid seam (outside width or differ more than 1)
        // outside bounds:
        for (int i = 0; i < seam.length; i++) {
            if (seam[i] < 0 || seam[i] >= width) {
                throw new IllegalArgumentException("seam outside bounds");
            }
        }
        // differ more than 1:
        for (int i = 0; i < seam.length - 1; i++) {
            double difference = Math.abs(seam[i] - seam[i + 1]);
            if (difference > 1) {
                throw new IllegalArgumentException("differ by more than 1");
            }
        }

        // check if width is 1
        if (width == 1) {
            throw new IllegalArgumentException("width or height equal to 1");
        }

        // create new seamremoved pixel array (and transpose)
        Color[][] newPixels = new Color[width - 1][height];
        Color[][] newPixelsTranspose = new Color[height][width - 1];

        // iterate through each picture
        // copy if not seam, skip if seam
        // iterate through each column
        for (int i = 0; i < height; i++) {

            int column = 0;

            // iterate through each row
            for (int j = 0; j < width; j++) {
                if (j != seam[i]) {
                    newPixels[column][i] = pixels[j][i];
                    column++;
                }
            }

        }

        // update pixels array and width value
        pixels = newPixels;
        pixelstranspose = newPixelsTranspose;
        width = width - 1;

        // update picture after seam removed and copy to transpose
        Picture updatedPic = new Picture(width, height);
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                updatedPic.set(i, j, pixels[i][j]);
                pixelstranspose[j][i] = pixels[i][j];
            }
        }
        pic = updatedPic;
    }

    //  unit testing
    public static void main(String[] args) {

    }

}
