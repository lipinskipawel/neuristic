package com.github.lipinskipawel.neuristic;

import com.github.lipinskipawel.neuristic.activation.ActivationFunction;

import java.util.Objects;

final class LayerInternal {

    private Matrix weight;
    private Matrix bias;
    private final ActivationFunction activation;

    LayerInternal(final Matrix weight, final Matrix bias, final ActivationFunction activation) {
        this.weight = weight;
        this.bias = bias;
        this.activation = activation;
    }

    Matrix forward(final Matrix data) {
        return this.activation
                .compute(weight
                        .multiply(data)
                        .add(bias)
                );
    }

    Matrix gradient(final Matrix output, final Matrix error) {
        return this.activation
                .derivative(output)
                .multiply(error);
    }

    Matrix delta(final Matrix gradient,
                 final Matrix deltaValue) {
        return gradient.multiply(deltaValue);
    }

    Matrix error(final Matrix gradient) {
        return this.weight
                .transpose()
                .multiply(gradient);
    }

    void updateWeight(final Matrix delta) {
        this.weight = this.weight.add(delta);
    }

    void updateBias(final Matrix gradient) {
        this.bias = this.bias.add(gradient);
    }

    void randomize(final Func fun) {
        this.weight = this.weight.forEach(fun);
        this.bias = this.bias.forEach(fun);
    }

    LayerDTO toDTO() {
        return new LayerDTO(this.weight, this.bias, this.activation);
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        final LayerInternal that = (LayerInternal) o;
        return weight.equals(that.weight) &&
                bias.equals(that.bias);
    }

    @Override
    public int hashCode() {
        return Objects.hash(weight, bias);
    }
}
