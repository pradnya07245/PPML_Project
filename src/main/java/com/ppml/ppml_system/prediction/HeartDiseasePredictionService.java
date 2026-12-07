
package com.ppml.ppml_system.prediction;

import jakarta.annotation.PostConstruct;
import ml.dmlc.xgboost4j.java.Booster;
import ml.dmlc.xgboost4j.java.DMatrix;
import ml.dmlc.xgboost4j.java.XGBoost;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ppml.ppml_system.entity.HeartDiseasePredictionHistory;
import com.ppml.ppml_system.repository.HeartDiseasePredictionHistoryRepository;
import java.util.Arrays;
import java.io.File;
@Service
public class HeartDiseasePredictionService {

    private Booster booster;

    private final HeartDiseasePredictionHistoryRepository historyRepository;

    public HeartDiseasePredictionService(
            HeartDiseasePredictionHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }
    private static final String MODEL_FILE =
            "data/models/heart_disease_xgboost.json";

    @PostConstruct
    public void loadModel() throws Exception {

        booster = XGBoost.loadModel(MODEL_FILE);

        System.out.println(
                "XGBoost model loaded successfully for REST API!");
    }

    public HeartDiseaseResponse predict(float[] features)
            throws Exception {

        if (features == null || features.length != 13) {
            throw new IllegalArgumentException(
                    "Exactly 13 features are required.");
        }

        for (float feature : features) {
            if (!Float.isFinite(feature)) {
                throw new IllegalArgumentException(
                        "Features must contain finite numeric values.");
            }
        }

        DMatrix matrix = new DMatrix(
                features,
                1,
                13,
                Float.NaN
        );

        try {
            float probability =
                    booster.predict(matrix)[0][0];

// Get raw prediction margin from XGBoost
            float rawMargin =
                    booster.predict(matrix, true)[0][0];

            System.out.println("===== XGBOOST VERIFICATION =====");
            System.out.println("XGBoost probability: " + probability);
            System.out.println("XGBoost raw margin : " + rawMargin);

            // Get the leaf node selected by each XGBoost tree
            float[][] leafIndices = booster.predictLeaf(matrix, 0);

            System.out.println("===== XGBOOST LEAF INDICES =====");
            System.out.println("Number of tree leaves: " + leafIndices[0].length);

            for (int i = 0; i < leafIndices[0].length; i++) {
                System.out.println(
                        "Tree " + i + " -> Leaf " + leafIndices[0][i]
                );
            }


// Verify leaf contributions using XGBoost4J leaf IDs
            JsonNode modelRoot =
                    new ObjectMapper().readTree(new File(MODEL_FILE));

            JsonNode trees = modelRoot
                    .path("learner")
                    .path("gradient_booster")
                    .path("model")
                    .path("trees");

            double xgboostLeafSum = 0.0;

            for (int i = 0; i < leafIndices[0].length; i++) {

                int leafId = (int) leafIndices[0][i];

                double contribution = trees
                        .get(i)
                        .path("split_conditions")
                        .get(leafId)
                        .asDouble();

                xgboostLeafSum += contribution;
            }

            String baseScoreText = modelRoot
                    .path("learner")
                    .path("learner_model_param")
                    .path("base_score")
                    .asText()
                    .replace("[", "")
                    .replace("]", "");

            double baseScore = Double.parseDouble(baseScoreText);

            double baseMargin = Math.log(
                    baseScore / (1.0 - baseScore)
            );

            double calculatedMargin = baseMargin + xgboostLeafSum;

            System.out.println("\n===== LEAF CONTRIBUTION VERIFICATION =====");
            System.out.println("XGBoost leaf contribution sum: " + xgboostLeafSum);
            System.out.println("Base margin: " + baseMargin);
            System.out.println("Calculated raw margin: " + calculatedMargin);
            System.out.println("Actual XGBoost raw margin: " + rawMargin);

            int prediction = probability >= 0.5f ? 1 : 0;

            String result = prediction == 1
                    ? "Disease predicted"
                    : "No disease predicted";

            // Create prediction response
            HeartDiseaseResponse response = new HeartDiseaseResponse(
                    prediction,
                    probability,
                    result
            );

// Save prediction history in PostgreSQL
            HeartDiseasePredictionHistory history =
                    new HeartDiseasePredictionHistory();

            history.setFeatures(Arrays.toString(features));
            history.setPrediction(prediction);
            history.setProbability(probability);
            history.setResult(result);

            historyRepository.save(history);

            System.out.println("Prediction history saved successfully!");

            return response;

        } finally {
            matrix.dispose();
        }
    }
}
