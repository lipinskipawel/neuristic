package com.github.lipinskipawel.neuristic;

import com.github.lipinskipawel.neuristic.activation.ActivationFunction;
import com.github.lipinskipawel.neuristic.activation.Linear;
import com.github.lipinskipawel.neuristic.activation.Relu;
import com.github.lipinskipawel.neuristic.activation.Sigmoid;
import com.github.lipinskipawel.neuristic.activation.Softmax;
import com.github.lipinskipawel.neuristic.activation.Tanh;
import com.github.lipinskipawel.neuristic.lossfunction.MSE;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.assertj.core.api.Assertions.offset;

@DisplayName("Internal -- Backpropagation")
class BackpropagationTest {

    private static final int[] ARCHITECTURE = {3, 3, 4, 2};
    private static final Matrix INPUT = Matrix.of(new double[]{0.7, -0.4, 0.3});
    private static final Matrix TARGET = Matrix.of(new double[]{0.9, 0.2});
    private static final double LEARNING_RATE = 0.1;
    private static final double STEP = 1e-5;

    @Test
    @DisplayName("linear layers")
    void linear() {
        assertGradients(new Linear(), new Linear(), new Linear());
    }

    @Test
    @DisplayName("tanh layers")
    void tanh() {
        assertGradients(new Tanh(), new Tanh(), new Tanh());
    }

    @Test
    @DisplayName("sigmoid layers")
    void sigmoid() {
        assertGradients(new Sigmoid(), new Sigmoid(), new Sigmoid());
    }

    @Test
    @DisplayName("relu hidden layers")
    void relu() {
        assertGradients(new Relu(), new Relu(), new Sigmoid());
    }

    @Test
    @DisplayName("softmax output layer")
    void softmaxOutput() {
        assertGradients(new Tanh(), new Tanh(), new Softmax());
    }

    @Test
    @DisplayName("softmax hidden layer")
    void softmaxHidden() {
        assertGradients(new Tanh(), new Softmax(), new Linear());
    }

    private static void assertGradients(final ActivationFunction... activations) {
        final var random = new Random(7);
        final var weights = new ArrayList<double[][]>();
        final var biases = new ArrayList<double[][]>();
        for (int layer = 1; layer < ARCHITECTURE.length; layer++) {
            weights.add(randomArray(random, ARCHITECTURE[layer], ARCHITECTURE[layer - 1]));
            biases.add(randomArray(random, ARCHITECTURE[layer], 1));
        }

        final var trained = network(weights, biases, activations);
        trained.backpropagation(INPUT, TARGET, new MSE(), LEARNING_RATE);

        for (int layer = 0; layer < activations.length; layer++) {
            final var dto = trained.layers().get(layer);
            assertUpdates("weight, layer " + layer, weights.get(layer), dto.getWeight(), weights, biases, activations);
            assertUpdates("bias, layer " + layer, biases.get(layer), dto.getBiases(), weights, biases, activations);
        }
    }

    private static void assertUpdates(final String description,
                                      final double[][] parameters,
                                      final Matrix updated,
                                      final List<double[][]> weights,
                                      final List<double[][]> biases,
                                      final ActivationFunction[] activations) {
        final var updatedParameters = updated.rawData();
        for (int row = 0; row < parameters.length; row++) {
            for (int column = 0; column < parameters[row].length; column++) {
                final var original = parameters[row][column];
                parameters[row][column] = original + STEP;
                final var lossAbove = loss(network(weights, biases, activations));
                parameters[row][column] = original - STEP;
                final var lossBelow = loss(network(weights, biases, activations));
                parameters[row][column] = original;

                final var expected = (lossAbove - lossBelow) / (2 * STEP);
                final var actual = (original - updatedParameters[row][column]) / LEARNING_RATE;
                Assertions.assertThat(actual)
                        .as("%s [%d][%d]", description, row, column)
                        .isCloseTo(expected, offset(1e-7));
            }
        }
    }

    private static double loss(final NetworkDetails network) {
        final var outputs = network.feedForward(INPUT);
        final var difference = TARGET.subtract(outputs.get(outputs.size() - 1)).rawData();
        var sum = 0.0;
        for (final double[] row : difference) {
            sum += 0.5 * row[0] * row[0];
        }
        return sum;
    }

    private static NetworkDetails network(final List<double[][]> weights,
                                          final List<double[][]> biases,
                                          final ActivationFunction[] activations) {
        final var weightMatrices = new ArrayList<Matrix>();
        final var biasMatrices = new ArrayList<Matrix>();
        weights.forEach(weight -> weightMatrices.add(Matrix.of(weight)));
        biases.forEach(bias -> biasMatrices.add(Matrix.of(bias)));
        return new NetworkDetails(weightMatrices, biasMatrices, List.of(activations));
    }

    private static double[][] randomArray(final Random random, final int rows, final int columns) {
        final var result = new double[rows][columns];
        for (final double[] row : result) {
            for (int column = 0; column < columns; column++) {
                row[column] = random.nextDouble() * 2 - 1;
            }
        }
        return result;
    }
}
