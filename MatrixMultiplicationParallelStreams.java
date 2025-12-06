import java.util.stream.IntStream;

public class MatrixMultiplicationParallelStreams {

    public static double[][] multiplyParallelStreams(double[][] A, double[][] B) {
        int n = A.length;
        double[][] C = new double[n][n];

        IntStream.range(0, n).parallel().forEach(i -> {
            int kMax = B.length;
            int nCols = B[0].length;
            for (int k = 0; k < kMax; k++) {
                double aik = A[i][k];
                for (int j = 0; j < nCols; j++) {
                    C[i][j] += aik * B[k][j];
                }
            }
        });

        return C;
    }

    public static void main(String[] args) {
        int[] sizes = {200, 400, 800, 1200, 2400};

        System.out.println("==== Parallel Streams version ====");
        System.out.println(" N | Cores |   Time (s) | Speedup | Eff(%) |    Checksum");
        System.out.println("----+-------+-----------+---------+--------+-------------");

        for (int n : sizes) {
            double[][] A = MatrixUtils.randomMatrix(n);
            double[][] B = MatrixUtils.randomMatrix(n);

            // Secuencial
            long t0 = System.nanoTime();
            double[][] Cseq = MatrixUtils.multiplySequential(A, B);
            long t1 = System.nanoTime();
            double timeSeq = (t1 - t0) / 1e9;

            // Parallel streams
            long p0 = System.nanoTime();
            double[][] Cpar = multiplyParallelStreams(A, B);
            long p1 = System.nanoTime();
            double timePar = (p1 - p0) / 1e9;

            double checksumPar = MatrixUtils.computeChecksum(Cpar);
            int numThreads = Runtime.getRuntime().availableProcessors();
            double speedup = timeSeq / timePar;
            double efficiency = (speedup / numThreads) * 100.0;

            System.out.printf("%3d | %5d | %9.6f | %7.2f | %6.2f | %11.5f%n",
                    n, numThreads, timePar, speedup, efficiency, checksumPar);
        }
    }
}
