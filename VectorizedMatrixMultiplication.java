import jdk.incubator.vector.DoubleVector;
import jdk.incubator.vector.VectorOperators;
import jdk.incubator.vector.VectorSpecies;

public class VectorizedMatrixMultiplication {

    private static final VectorSpecies<Double> SPECIES = DoubleVector.SPECIES_PREFERRED;

    public static double[][] multiplyVectorized(double[][] A, double[][] B) {
        int n = A.length;
        double[][] C = new double[n][n];

        // Transponer B para mejor localidad
        double[][] BT = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                BT[j][i] = B[i][j];
            }
        }

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                double sum = 0.0;
                int k = 0;
                int upper = SPECIES.loopBound(n);
                for (; k < upper; k += SPECIES.length()) {
                    var m = SPECIES.indexInRange(k, n);
                    DoubleVector va = DoubleVector.fromArray(SPECIES, A[i], k, m);
                    DoubleVector vb = DoubleVector.fromArray(SPECIES, BT[j], k, m);
                    sum += va.mul(vb).reduceLanes(VectorOperators.ADD);
                }
                for (; k < n; k++) {
                    sum += A[i][k] * BT[j][k];
                }
                C[i][j] = sum;
            }
        }
        return C;
    }

    public static void main(String[] args) {
        int[] sizes = {200, 400, 800, 1200, 2400};

        System.out.println("==== Vectorized version (Vector API) ====");
        System.out.println(" N | Mode       |   Time (s) | Speedup | Eff(%) |    Checksum");
        System.out.println("----+-----------+-----------+---------+--------+-------------");

        for (int n : sizes) {
            double[][] A = MatrixUtils.randomMatrix(n);
            double[][] B = MatrixUtils.randomMatrix(n);

            // Secuencial
            long t0 = System.nanoTime();
            double[][] Cseq = MatrixUtils.multiplySequential(A, B);
            long t1 = System.nanoTime();
            double timeSeq = (t1 - t0) / 1e9;
            double checksumSeq = MatrixUtils.computeChecksum(Cseq);

            // Vectorizada
            long v0 = System.nanoTime();
            double[][] Cvec = multiplyVectorized(A, B);
            long v1 = System.nanoTime();
            double timeVec = (v1 - v0) / 1e9;
            double checksumVec = MatrixUtils.computeChecksum(Cvec);

            double speedupVec = timeSeq / timeVec;
            // Eficiencia respecto a 1 hilo: igual al speedup en %
            double efficiencyVec = speedupVec * 100.0;

            System.out.printf("%3d | %-9s | %9.6f | %7.2f | %6.2f | %11.5f%n",
                    n, "Sequential", timeSeq, 1.0, 100.0, checksumSeq);
            System.out.printf("%3d | %-9s | %9.6f | %7.2f | %6.2f | %11.5f%n",
                    n, "Vectorized", timeVec, speedupVec, efficiencyVec, checksumVec);
        }
    }
}
