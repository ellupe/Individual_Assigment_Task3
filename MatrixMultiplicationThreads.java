public class MatrixMultiplicationThreads {

    static class Worker extends Thread {
        private final double[][] A, B, C;
        private final int rowStart, rowEnd;

        Worker(double[][] A, double[][] B, double[][] C, int rowStart, int rowEnd) {
            this.A = A;
            this.B = B;
            this.C = C;
            this.rowStart = rowStart;
            this.rowEnd = rowEnd;
        }

        @Override
        public void run() {
            int nCols = B[0].length;
            int kMax = B.length;
            for (int i = rowStart; i < rowEnd; i++) {
                for (int k = 0; k < kMax; k++) {
                    double aik = A[i][k];
                    for (int j = 0; j < nCols; j++) {
                        C[i][j] += aik * B[k][j];
                    }
                }
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        int[] sizes = {200, 400, 800, 1200, 2400};      // N a probar
        int[] threadsList = {1, 2, 4, 8};   // hilos a probar

        System.out.println("==== Threads version ====");
        System.out.println(" N | Thr |   Time (s) | Speedup | Eff(%) |    Checksum");
        System.out.println("----+-----+-----------+---------+--------+-------------");

        for (int n : sizes) {
            for (int numThreads : threadsList) {

                double[][] A = MatrixUtils.randomMatrix(n);
                double[][] B = MatrixUtils.randomMatrix(n);

                // Secuencial (referencia para este N)
                long t0 = System.nanoTime();
                double[][] Cseq = MatrixUtils.multiplySequential(A, B);
                long t1 = System.nanoTime();
                double timeSeq = (t1 - t0) / 1e9;

                // Paralelo con hilos
                double[][] Cpar = new double[n][n];
                Worker[] workers = new Worker[numThreads];
                int base = n / numThreads;
                int extra = n % numThreads;
                int row = 0;

                long p0 = System.nanoTime();
                for (int t = 0; t < numThreads; t++) {
                    int start = row;
                    int end = start + base + (t < extra ? 1 : 0);
                    workers[t] = new Worker(A, B, Cpar, start, end);
                    workers[t].start();
                    row = end;
                }
                for (Worker w : workers) {
                    w.join();
                }
                long p1 = System.nanoTime();
                double timePar = (p1 - p0) / 1e9;

                double checksumPar = MatrixUtils.computeChecksum(Cpar);
                double speedup = timeSeq / timePar;
                double efficiency = (speedup / numThreads) * 100.0;

                System.out.printf("%3d | %3d | %9.6f | %7.2f | %6.2f | %11.5f%n",
                        n, numThreads, timePar, speedup, efficiency, checksumPar);
            }
        }
    }
}
