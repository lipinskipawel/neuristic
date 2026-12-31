package com.github.lipinskipawel.neuristic;

import com.github.lipinskipawel.neuristic.activation.ActivationFunction;
import com.github.lipinskipawel.neuristic.lossfunction.LossFunction;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

final class NetworkDetails {

    private final List<LayerInternal> layers;

    NetworkDetails(List<Layer> layers) {
        var architecture = layers
                .stream()
                .mapToInt(Layer::getNumberOfNodes)
                .toArray();
        var activationFunctions = layers
                .stream()
                .map(Layer::getActivationFunction)
                .collect(Collectors.toList());
        this.layers = new ArrayList<>(architecture.length);
        for (int i = 0; i < architecture.length; i++) {
            if (i == 0) {
                this.layers.add(new LayerInternal(
                        Matrix.of(architecture[i], architecture[i]),
                        Matrix.of(architecture[i], 1),
                        activationFunctions.get(i)));
            } else {
                this.layers.add(new LayerInternal(
                        Matrix.of(architecture[i], architecture[i - 1]),
                        Matrix.of(architecture[i], 1),
                        activationFunctions.get(i)));
            }
        }
        randomize();
    }

    NetworkDetails(List<Matrix> weights, List<Matrix> biases, List<ActivationFunction> activations) {
        this.layers = new ArrayList<>();
        if (weights.size() == biases.size() && weights.size() == activations.size()) {
            for (var index = 0; index < weights.size(); index++) {
                this.layers.add(new LayerInternal(weights.get(index), biases.get(index), activations.get(index)));
            }
        }
    }

    NetworkDetails(final NetworkDetails networkDetails) {
        this.layers = networkDetails.layers;
    }

    /**
     * @param inputData shape of matrix nx1
     * @return
     */
    List<Matrix> feedForward(final Matrix inputData) {
        if (wrongShape(inputData))
            throw new RuntimeException("Wrong shape of input data");

        final var outputOnEachLayer = new ArrayDeque<Matrix>();
        outputOnEachLayer.add(inputData);
        layers.forEach(layer -> outputOnEachLayer.add(layer.forward(outputOnEachLayer.getLast())));
        outputOnEachLayer.removeFirst();
        return new ArrayList<>(outputOnEachLayer);
    }

    void backpropagation(final Matrix inputData,
                         final Matrix labels,
                         final LossFunction lossFunction,
                         final double lr) {
        final var outputOnLayers = feedForward(inputData);
        var error = lossFunction.compute(labels, outputOnLayers.get(outputOnLayers.size() - 1));
        for (var index = layers.size() - 1; index >= 0; index--) {
            final var layer = layers.get(index);
            final var layerInput = index == 0 ? inputData : outputOnLayers.get(index - 1);

            final var gradient = layer.gradient(outputOnLayers.get(index), error);
            if (index > 0) {
                error = layer.error(gradient);
            }

            final var step = gradient.forEach(x -> x * lr);
            layer.updateWeight(layer.delta(step, layerInput.transpose()));
            layer.updateBias(step);
        }
    }

    void randomize() {
        for (var layer : layers) {
            Func func = x -> Math.random() - .5;
            layer.randomize(func);
        }
    }

    List<LayerDTO> layers() {
        return this.layers
                .stream()
                .map(LayerInternal::toDTO)
                .collect(Collectors.toList());
    }

    private boolean wrongShape(final Matrix inputData) {
        return inputData.rawData()[0].length != 1;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        final NetworkDetails that = (NetworkDetails) o;
        return Objects.equals(layers, that.layers);
    }

    @Override
    public int hashCode() {
        return Objects.hash(layers);
    }
}
