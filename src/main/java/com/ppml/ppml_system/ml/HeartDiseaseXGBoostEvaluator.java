
package com.ppml.ppml_system.ml;

import ml.dmlc.xgboost4j.java.Booster;
import ml.dmlc.xgboost4j.java.DMatrix;
import ml.dmlc.xgboost4j.java.XGBoost;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class HeartDiseaseXGBoostEvaluator {

    private static final String TEST_FILE =
            "data/processed/heart_disease_test.csv";

    private static final String MODEL_FILE =
            "data/models/heart_disease_xgboost.json";

    public static void main(String[] args) throws Exception {

        System.out.println("Loading test dataset...");

        List<float[]> features = new ArrayList<>();
        List<Float> labels = new ArrayList<>();

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(TEST_FILE))) {

            String line;

            // Skip CSV header
            reader.readLine();


            while ((line = reader.readLine()) != null) {

                String[] values = line.split(",");

                if (values.length != 14) {
                    throw new IllegalArgumentException(
                            "Invalid test row: " + line);
                }

                float[] row = new float[13];

                for (int i = 0; i < 13; i++) {
                    row[i] = Float.parseFloat(values[i]);
                }

                features.add(row);
                labels.add(Float.parseFloat(values[13]));
            }
        }

        int rows = features.size();
        int columns = 13;

        float[] data = new float[rows * columns];
        float[] actualLabels = new float[rows];

        for (int i = 0; i < rows; i++) {
            System.arraycopy(
                    features.get(i), 0,
                    data, i * columns, columns);

            actualLabels[i] = labels.get(i);
        }

        DMatrix testMatrix =
                new DMatrix(data, rows, columns, Float.NaN);

        System.out.println("Test records: " + rows);

        System.out.println("\nLoading trained model...");

        Booster booster = XGBoost.loadModel(MODEL_FILE);

        System.out.println("Model loaded successfully!");

        System.out.println("\nPredicting test records...");

        float[][] predictions = booster.predict(testMatrix);

        int tp = 0, tn = 0, fp = 0, fn = 0;

        for (int i = 0; i < rows; i++) {

            int actual = (int) actualLabels[i];

            int predicted = predictions[i][0] >= 0.5f ? 1 : 0;

            if (actual == 1 && predicted == 1) {
                tp++;
            } else if (actual == 0 && predicted == 0) {
                tn++;
            } else if (actual == 0 && predicted == 1) {
                fp++;
            } else {
                fn++;
            }
        }

        double accuracy = (double) (tp + tn) / rows;

        double precision = tp + fp == 0
                ? 0 : (double) tp / (tp + fp);

        double recall = tp + fn == 0
                ? 0 : (double) tp / (tp + fn);

        double f1 = precision + recall == 0
                ? 0 : 2 * precision * recall /
                      (precision + recall);

        System.out.println("\n===== TEST RESULTS =====");

        System.out.println("Test records: " + rows);

        System.out.println("\nConfusion Matrix:");
        System.out.println("True Positive  : " + tp);
        System.out.println("True Negative  : " + tn);
        System.out.println("False Positive : " + fp);
        System.out.println("False Negative : " + fn);

        System.out.printf("\nAccuracy  : %.2f%%%n", accuracy * 100);
        System.out.printf("Precision : %.4f%n", precision);
        System.out.printf("Recall    : %.4f%n", recall);
        System.out.printf("F1 Score  : %.4f%n", f1);

        testMatrix.dispose();
        booster.dispose();

        System.out.println("\nTest evaluation completed!");
    }
}
