package com.github.lipinskipawel.neuristic;

import java.util.Arrays;
import java.util.stream.IntStream;

public final class NDMatrix {

    private final double[] cModel;
    private final double[] fModel;
    private final int[] shape;

    public NDMatrix(final int rows, final int columns) {
        this(new double[rows][columns]);
    }

    NDMatrix(final double[] cModel, final double[] fModel, final int[] shape) {
        this.shape = shape;
        this.cModel = cModel;
        this.fModel = fModel;
    }

    public NDMatrix(final double[][] array) {
        this.shape = new int[]{array.length, array[0].length};
        this.cModel = Arrays.stream(array)
                .flatMapToDouble(Arrays::stream)
                .toArray();
        this.fModel = new double[array[0].length * array.length];
        var counter = 0;
        for (int row = 0; row < array[0].length; row++) {
            for (final double[] doubles : array) {
                this.fModel[counter] = doubles[row];
                counter++;
            }
        }
    }

    public static NDMatrix fromCModel(final double[] cModel, int numberOfRows) {
        final var result = new double[numberOfRows][];
        final var columns = cModel.length / numberOfRows;
        for (int i = 0; i < numberOfRows; i++) {
            result[i] = Arrays.copyOfRange(cModel, i * columns, i * columns + columns);
        }
        return new NDMatrix(result);
    }

    public double[][] rawData() {
        return IntStream.range(0, shape[0])
                .mapToObj(this::takeRow)
                .toArray(double[][]::new);
    }

    private double[] takeRow(final int which) {
        final var lengthOfOneRow = shape[1];
        final var starting = lengthOfOneRow * which;
        return Arrays.copyOfRange(cModel, starting, starting + lengthOfOneRow);
    }

    public NDMatrix multiply(final NDMatrix another) throws ArithmeticException {
        if (shapesAreCoolForElementWiseOperation(another)) {
            return elementWiseMultiply(another);
        }
        if (shape[1] != another.shape[0]) {
            return throwExceptionNotTheSameSize(another, "multiply");
        }

        final var rows = shape[0];
        final var columns = another.shape[1];
        final var inner = shape[1];
        final var resultCModel = new double[rows * columns];
        final var resultFModel = new double[rows * columns];
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                double sum = 0;
                for (int k = 0; k < inner; k++) {
                    sum += cModel[row * inner + k] * another.fModel[column * inner + k];
                }
                resultCModel[row * columns + column] = sum;
                resultFModel[column * rows + row] = sum;
            }
        }
        return new NDMatrix(resultCModel, resultFModel, new int[]{rows, columns});
    }

    private NDMatrix elementWiseMultiply(final NDMatrix another) {
        final var resultCModel = new double[cModel.length];
        final var resultFModel = new double[fModel.length];
        for (int i = 0; i < resultCModel.length; i++) {
            resultCModel[i] = cModel[i] * another.cModel[i];
            resultFModel[i] = fModel[i] * another.fModel[i];
        }
        return new NDMatrix(resultCModel, resultFModel, this.shape);
    }

    public NDMatrix add(final NDMatrix another) {
        if (shapesAreCoolForElementWiseOperation(another)) {
            final var resultCModel = cModel();
            final var resultFModel = fModel();
            for (int i = 0; i < resultCModel.length; i++) {
                resultCModel[i] = this.cModel()[i] + another.cModel()[i];
                resultFModel[i] = this.fModel()[i] + another.fModel()[i];
            }
            return new NDMatrix(resultCModel, resultFModel, this.shape);
        }
        return throwExceptionNotTheSameSize(another, "add");
    }

    private boolean shapesAreCoolForElementWiseOperation(final NDMatrix another) {
        return this.shape[0] != 0 && this.shape[0] == another.shape[0] && this.shape[1] == another.shape[1];
    }

    public NDMatrix subtract(final NDMatrix another) {
        if (shapesAreCoolForElementWiseOperation(another)) {
            final var resultCModel = cModel();
            final var resultFModel = fModel();
            for (int i = 0; i < resultCModel.length; i++) {
                resultCModel[i] = this.cModel()[i] - another.cModel()[i];
                resultFModel[i] = this.fModel()[i] - another.fModel()[i];
            }
            return new NDMatrix(resultCModel, resultFModel, this.shape);
        }
        return throwExceptionNotTheSameSize(another, "subtract");
    }

    private NDMatrix throwExceptionNotTheSameSize(final NDMatrix another, final String operation) {
        throw new ArithmeticException("Can't " + operation + " matrix's with different shapes: " +
                this.shape[0] + "x" + this.shape[1] + " with " +
                another.shape[0] + "x" + another.shape[1]
        );
    }

    public NDMatrix transpose() {
        final var newShape = new int[]{this.shape[1], this.shape[0]};
        return new NDMatrix(this.fModel(), this.cModel(), newShape);
    }

    public NDMatrix forEach(final Func func) {
        final var resultCModel = cModel();
        final var resultFModel = fModel();
        for (int i = 0; i < resultCModel.length; i++) {
            resultCModel[i] = func.apply(cModel()[i]);
            resultFModel[i] = func.apply(fModel()[i]);
        }
        return new NDMatrix(resultCModel, resultFModel, this.shape);
    }

    public int numberOfRows() {
        return this.shape[0];
    }

    double[] cModel() {
        return Arrays.copyOf(this.cModel, this.cModel.length);
    }

    double[] fModel() {
        return Arrays.copyOf(this.fModel, this.fModel.length);
    }

    @Override
    public String toString() {
        return Arrays.deepToString(this.rawData()) + "\tshape: " + Arrays.toString(this.shape);
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        final NDMatrix ndMatrix = (NDMatrix) o;
        return Arrays.equals(cModel, ndMatrix.cModel) &&
                Arrays.equals(fModel, ndMatrix.fModel) &&
                Arrays.equals(shape, ndMatrix.shape);
    }

    @Override
    public int hashCode() {
        int result = Arrays.hashCode(cModel);
        result = 31 * result + Arrays.hashCode(fModel);
        result = 31 * result + Arrays.hashCode(shape);
        return result;
    }
}
