
package com.ppml.ppml_system.prediction;

public class HeartDiseaseResponse {

    private int prediction;
    private float probability;
    private String result;

    public HeartDiseaseResponse(
            int prediction,
            float probability,
            String result) {

        this.prediction = prediction;
        this.probability = probability;
        this.result = result;
    }

    public int getPrediction() {
        return prediction;
    }

    public float getProbability() {
        return probability;
    }

    public String getResult() {
        return result;
    }
}
