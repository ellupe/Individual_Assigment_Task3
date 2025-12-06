public class MatrixUtils {

    public static double[][] randomMatrix(int n) {
        double[][] m = new double[n][n];
        java.util.Random rnd = new java.util.Random(42);
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                m[i][j] = rnd.nextDouble();
            }
        }
        return m;
    }

    public static double[][] multiplySequential(double[][] A, double[][] B) {
        int n = A.length;
        double[][] C = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < n; k++) {
                double aik = A[i][k];
                for (int j = 0; j < n; j++) {
                    C[i][j] += aik * B[k][j];
                }
            }
        }
        return C;
    }

    public static double computeChecksum(double[][] M) {
        double sum = 0.0;
        for (int i = 0; i < M.length; i++) {
            for (int j = 0; j < M[0].length; j++) {
                sum += M[i][j];
            }
        }
        return sum;
    }
}

