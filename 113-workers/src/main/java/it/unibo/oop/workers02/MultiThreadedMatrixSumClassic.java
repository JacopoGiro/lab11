package it.unibo.oop.workers02;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * multi-threaded implementation that sums the elements of a matrix.
 */
public final class MultiThreadedMatrixSumClassic implements SumMatrix {

    private final int nthread;

    /**
     * @param nthread number of threads that will perform the sum.
     */
    public MultiThreadedMatrixSumClassic(final int nthread) {
        this.nthread = nthread;
    }

    @Override
    public double sum(final double[][] matrix) {
        final int rows = matrix.length;
        if (rows == 0) {
            return 0.0;
        }

        final int base = rows / nthread; //righe per thread
        final int rem = rows % nthread; //quante ne avanzano

        final List<Worker> workers = new ArrayList<>(Math.min(nthread, rows));
        int start = 0;
        for (int i = 0; i < Math.min(nthread, rows); i++) {
            final int chunk;
            if (i == 0) {           //assegno i rimanenti al primo thread
                chunk = base;
            } else {
                chunk = base + rem;
            }
            workers.add(new Worker(matrix, start, chunk));
            start += chunk;
        }

        for (final Worker w : workers) {
            w.start();
        }

        double total = 0.0;
        for (final Worker w : workers) {
            try {
                w.join();
                total += w.getResult();
            } catch (final InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(e);
            }
        }
        return total;
    }

    /**
     * Worker that sums a block of rows.
     */
    private static final class Worker extends Thread {
        private final double[][] matrix;
        private final int startRow;
        private final int nrows;
        private double res;

        Worker(final double[][] matrix, final int startRow, final int nrows) {
            super();
            this.matrix = matrix;
            this.startRow = startRow;
            this.nrows = nrows;
            this.res = 0.0;
        }

        @Override
        public void run() {
            double local = 0.0;
            final int endRow = Math.min(matrix.length, startRow + nrows);
            for (int r = startRow; r < endRow; r++) {
                final double[] row = matrix[r];
                if (row == null) {
                    continue;
                }
                for (int c = 0; c < row.length; c++) {
                    local += row[c];
                }
            }
            this.res = local;
        }

        public double getResult() {
            return this.res;
        }
    }
}
