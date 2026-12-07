
package com.ppml.ppml_system.ml;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

public class XGBoostModelInspector {

    private static final String MODEL_PATH =
            "data/models/heart_disease_xgboost.json";

    private static final String[] FEATURES = {
            "age", "sex", "cp", "trestbps", "chol",
            "fbs", "restecg", "thalach", "exang",
            "oldpeak", "slope", "ca", "thal"
    };

    public static void main(String[] args) throws Exception {

        ObjectMapper mapper = new ObjectMapper();

        JsonNode root = mapper.readTree(new File(MODEL_PATH));

        JsonNode trees = root
                .path("learner")
                .path("gradient_booster")
                .path("model")
                .path("trees");

        if (!trees.isArray() || trees.isEmpty()) {
            throw new IllegalStateException(
                    "Could not find trees in the XGBoost model JSON."
            );
        }

        int totalNodes = 0;
        int decisionNodes = 0;
        int leafNodes = 0;

        Map<Integer, TreeSet<Double>> thresholds = new TreeMap<>();

        for (JsonNode tree : trees) {

            JsonNode leftChildren = tree.path("left_children");
            JsonNode rightChildren = tree.path("right_children");
            JsonNode splitIndices = tree.path("split_indices");
            JsonNode splitConditions = tree.path("split_conditions");

            totalNodes += leftChildren.size();

            for (int i = 0; i < leftChildren.size(); i++) {

                int left = leftChildren.get(i).asInt();
                int right = rightChildren.get(i).asInt();

                if (left == -1 && right == -1) {
                    leafNodes++;
                    continue;
                }

                decisionNodes++;

                int featureIndex = splitIndices.get(i).asInt();
                double threshold = splitConditions.get(i).asDouble();

                thresholds
                        .computeIfAbsent(
                                featureIndex,
                                key -> new TreeSet<>()
                        )
                        .add(threshold);
            }
        }

        System.out.println("\n===== XGBOOST MODEL SUMMARY =====");
        System.out.println("Total trees       : " + trees.size());
        System.out.println("Total nodes       : " + totalNodes);
        System.out.println("Decision nodes    : " + decisionNodes);
        System.out.println("Leaf nodes        : " + leafNodes);

        System.out.println("\n===== FIRST TREE STRUCTURE =====");

        JsonNode firstTree = trees.get(0);

        JsonNode leftChildren = firstTree.path("left_children");
        JsonNode rightChildren = firstTree.path("right_children");
        JsonNode splitIndices = firstTree.path("split_indices");
        JsonNode splitConditions = firstTree.path("split_conditions");

        for (int i = 0; i < leftChildren.size(); i++) {

            int left = leftChildren.get(i).asInt();
            int right = rightChildren.get(i).asInt();

            System.out.println("\nNode ID: " + i);

            if (left == -1 && right == -1) {

                double leafValue = splitConditions.get(i).asDouble();

                System.out.println("Node type : LEAF");
                System.out.println("Leaf value: " + leafValue);

            } else {

                int featureIndex = splitIndices.get(i).asInt();
                double threshold = splitConditions.get(i).asDouble();

                String featureName =
                        featureIndex >= 0 && featureIndex < FEATURES.length
                                ? FEATURES[featureIndex]
                                : "Unknown";

                System.out.println("Node type       : DECISION");
                System.out.println("Feature index   : " + featureIndex);
                System.out.println("Feature name    : " + featureName);
                System.out.println("Split condition : "
                        + featureName + " <= " + threshold);
                System.out.println("Left child      : " + left);
                System.out.println("Right child     : " + right);
            }
        }

        System.out.println("\n===== FEATURE SPLIT ANALYSIS =====");

        for (Map.Entry<Integer, TreeSet<Double>> entry
                : thresholds.entrySet()) {

            int index = entry.getKey();

            String featureName =
                    index >= 0 && index < FEATURES.length
                            ? FEATURES[index]
                            : "Unknown";

            System.out.println("\nFeature index    : " + index);
            System.out.println("Feature name     : " + featureName);
            System.out.println("Unique thresholds: "
                    + entry.getValue().size());
            System.out.println("Threshold values : "
                    + entry.getValue());
        }

        System.out.println("\nModel inspection completed!");
    }
}
