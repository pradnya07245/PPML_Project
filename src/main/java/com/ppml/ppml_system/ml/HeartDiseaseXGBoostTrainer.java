
package com.ppml.ppml_system.ml;

import ml.dmlc.xgboost4j.java.Booster;
import ml.dmlc.xgboost4j.java.DMatrix;
import ml.dmlc.xgboost4j.java.XGBoost;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HeartDiseaseXGBoostTrainer {

    private static final int FEATURE_COUNT = 13;

    private static final Path TRAIN_FILE =
            Path.of("data", "processed", "heart_disease_train.csv");

    private static final Path VALIDATION_FILE =
            Path.of("data", "processed", "heart_disease_validation.csv");

    private static final Path MODEL_FILE =
            Path.of("data", "models", "heart_disease_xgboost.json");

    public static void main(String[] args) {

        try {
            trainModel();
        } catch (Exception e) {
            System.err.println("Model training failed!");
            e.printStackTrace();
        }
    }

    public static void trainModel() throws Exception {

        System.out.println("Loading datasets...");

        Dataset trainData = loadDataset(TRAIN_FILE);
        Dataset validationData = loadDataset(VALIDATION_FILE);

        DMatrix trainMatrix = createMatrix(trainData);
        DMatrix validationMatrix = createMatrix(validationData);

        System.out.println("Training records: " + trainData.labels.length);
        System.out.println("Validation records: " + validationData.labels.length);

        Map<String, Object> parameters = new HashMap<>();

        parameters.put("objective", "binary:logistic");
        parameters.put("eval_metric", "logloss");
        parameters.put("max_depth", 3);
        parameters.put("eta", 0.1);
        parameters.put("subsample", 0.8);
        parameters.put("colsample_bytree", 0.8);
        parameters.put("seed", 42);
        parameters.put("nthread", 2);
        parameters.put("tree_method", "hist");

        Map<String, DMatrix> evaluationSets = new HashMap<>();
        evaluationSets.put("train", trainMatrix);
        evaluationSets.put("validation", validationMatrix);

        int boostingRounds = 100;

        System.out.println("\nStarting XGBoost training...");

        Booster booster = XGBoost.train(
                trainMatrix,
                parameters,
                boostingRounds,
                evaluationSets,
                null,
                null
        );

        Files.createDirectories(MODEL_FILE.getParent());

        booster.saveModel(MODEL_FILE.toString());

        System.out.println("\nModel saved successfully!");
        System.out.println("Model location: " + MODEL_FILE.toAbsolutePath());

        System.out.println("\nEvaluating validation dataset...");

        float[][] predictions = booster.predict(validationMatrix);

        evaluate(validationData.labels, predictions);

        System.out.println("\nXGBoost training completed!");

        trainMatrix.dispose();
        validationMatrix.dispose();
    }

    private static Dataset loadDataset(Path file) throws IOException {

        if (!Files.exists(file)) {
            throw new IOException("Dataset not found: " + file.toAbsolutePath());
        }

        List<String> lines = Files.readAllLines(file);

        if (lines.size() <= 1) {
            throw new IOException("Dataset is empty: " + file);
        }

        List<Float> features = new ArrayList<>();
        List<Float> labels = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {

            String line = lines.get(i).trim();

            if (line.isEmpty()) {
                continue;
            }

            String[] values = line.split(",", -1);

            if (values.length != 14) {
                throw new IOException("Invalid row at line " + (i + 1));
            }

            for (int j = 0; j < FEATURE_COUNT; j++) {
                features.add(Float.parseFloat(values[j].trim()));
            }

            float target = Float.parseFloat(values[13].trim());

            if (target != 0.0f && target != 1.0f) {
                throw new IOException("Invalid target at line " + (i + 1));
            }

            labels.add(target);
        }

        float[] featureArray = new float[features.size()];
        float[] labelArray = new float[labels.size()];

        for (int i = 0; i < features.size(); i++) {
            featureArray[i] = features.get(i);
        }

        for (int i = 0; i < labels.size(); i++) {
            labelArray[i] = labels.get(i);
        }

        return new Dataset(featureArray, labelArray);
    }

    private static DMatrix createMatrix(Dataset dataset) throws Exception {

        int rowCount = dataset.labels.length;

        DMatrix matrix = new DMatrix(
                dataset.features,
                rowCount,
                FEATURE_COUNT,
                Float.NaN
        );

        matrix.setLabel(dataset.labels);

        return matrix;
    }

    private static void evaluate(
            float[] actual,
            float[][] predictions) {

        int truePositive = 0;
        int trueNegative = 0;
        int falsePositive = 0;
        int falseNegative = 0;

        for (int i = 0; i < actual.length; i++) {

            int actualClass = (int) actual[i];

            int predictedClass =
                    predictions[i][0] >= 0.5f ? 1 : 0;

            if (actualClass == 1 && predictedClass == 1) {
                truePositive++;
            } else if (actualClass == 0 && predictedClass == 0) {
                trueNegative++;
            } else if (actualClass == 0 && predictedClass == 1) {
                falsePositive++;
            } else {
                falseNegative++;
            }
        }

        double accuracy =
                (double) (truePositive + trueNegative) / actual.length;

        double precision = truePositive + falsePositive == 0
                ? 0
                : (double) truePositive / (truePositive + falsePositive);

        double recall = truePositive + falseNegative == 0
                ? 0
                : (double) truePositive / (truePositive + falseNegative);

        double f1 = precision + recall == 0
                ? 0
                : 2 * precision * recall / (precision + recall);

        System.out.println("\n===== VALIDATION RESULTS =====");

        System.out.println("Confusion Matrix:");
        System.out.println("True Positive  : " + truePositive);
        System.out.println("True Negative  : " + trueNegative);
        System.out.println("False Positive : " + falsePositive);
        System.out.println("False Negative : " + falseNegative);

        System.out.printf("Accuracy  : %.2f%%%n", accuracy * 100);
        System.out.printf("Precision : %.4f%n", precision);
        System.out.printf("Recall    : %.4f%n", recall);
        System.out.printf("F1 Score  : %.4f%n", f1);
    }

    private static class Dataset {

        private final float[] features;
        private final float[] labels;

        private Dataset(float[] features, float[] labels) {
            this.features = features;
            this.labels = labels;
        }
    }
}
