
package com.ppml.ppml_system.ml;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ml.dmlc.xgboost4j.java.Booster;
import ml.dmlc.xgboost4j.java.DMatrix;
import ml.dmlc.xgboost4j.java.XGBoost;
import java.io.File;

public class XGBoostTreeTraversal {

    private static final String MODEL_PATH =
            "data/models/heart_disease_xgboost.json";

    private static final String[] FEATURES = {
            "age", "sex", "cp", "trestbps", "chol",
            "fbs", "restecg", "thalach", "exang",
            "oldpeak", "slope", "ca", "thal"
    };

    public static void main(String[] args) throws Exception {

        // Example patient input: 13 features
        float[] input = {
                63, 1, 3, 145, 233, 1, 0,
                150, 0, 2.3f, 0, 0, 6
        };

        if (input.length != FEATURES.length) {
            throw new IllegalArgumentException(
                    "Expected exactly 13 input features."
            );
        }

        ObjectMapper mapper = new ObjectMapper();

        JsonNode root = mapper.readTree(new File(MODEL_PATH));

        System.out.println("\n===== SAME-PROCESS XGBOOST4J CHECK =====");

        Booster booster = XGBoost.loadModel(MODEL_PATH);

        DMatrix matrix = new DMatrix(
                input,
                1,
                input.length,
                Float.NaN
        );

        float[][] xgboostLeaves = booster.predictLeaf(matrix, 0);

        System.out.println("XGBoost4J Tree 0 Leaf: "
                + xgboostLeaves[0][0]);

        System.out.println("Input features: "
                + java.util.Arrays.toString(input));

        matrix.dispose();
        booster.dispose();

        JsonNode learner = root.path("learner");

        String baseScore = learner
                .path("learner_model_param")
                .path("base_score")
                .asText();

        String objective = learner
                .path("objective")
                .path("name")
                .asText();

        System.out.println("\n===== MODEL METADATA =====");
        System.out.println("Base score: " + baseScore);
        System.out.println("Objective: " + objective);

        JsonNode trees = root
                .path("learner")
                .path("gradient_booster")
                .path("model")
                .path("trees");

        if (!trees.isArray() || trees.isEmpty()) {
            throw new IllegalStateException(
                    "No trees found in the XGBoost model."
            );
        }

        double totalContribution = 0.0;
        int totalTrees = trees.size();

        System.out.println("\n===== XGBOOST ALL-TREE TRAVERSAL =====");
        System.out.println("Total trees: " + totalTrees);

        for (int treeIndex = 0;
             treeIndex < totalTrees;
             treeIndex++) {

            JsonNode tree = trees.get(treeIndex);

            JsonNode leftChildren = tree.path("left_children");
            JsonNode rightChildren = tree.path("right_children");
            JsonNode splitIndices = tree.path("split_indices");
            JsonNode splitConditions = tree.path("split_conditions");

            int nodeId = 0;

            if (treeIndex == 0) {
                System.out.println("\n===== TREE 0 NODE DETAILS =====");

                for (int n = 0; n < leftChildren.size(); n++) {
                    int left = leftChildren.get(n).asInt();
                    int right = rightChildren.get(n).asInt();

                    if (left != -1 || right != -1) {
                        int featureIndex = splitIndices.get(n).asInt();
                        double threshold = splitConditions.get(n).asDouble();

                        System.out.printf(
                                "Node %d | Feature %d (%s) | Threshold %.6f | Left %d | Right %d | Input %.6f%n",
                                n,
                                featureIndex,
                                FEATURES[featureIndex],
                                threshold,
                                left,
                                right,
                                input[featureIndex]
                        );
                    }
                }
            }

            while (true) {

                int left = leftChildren.get(nodeId).asInt();
                int right = rightChildren.get(nodeId).asInt();

                // Check whether the current node is a leaf.
                if (left == -1 && right == -1) {

                    double leafValue =
                            splitConditions.get(nodeId).asDouble();

                    totalContribution += leafValue;

                    if (treeIndex < 5) {
                        System.out.printf(
                                "Tree %d -> Leaf %d -> Contribution: %.10f%n",
                                treeIndex, nodeId, leafValue
                        );
                    }

                    break;
                }

                // Read the decision node information.
                int featureIndex =
                        splitIndices.get(nodeId).asInt();

                if (featureIndex < 0 ||
                        featureIndex >= input.length) {
                    throw new IllegalStateException(
                            "Invalid feature index in tree " + treeIndex
                    );
                }

                double threshold =
                        splitConditions.get(nodeId).asDouble();

                double featureValue = input[featureIndex];

                // XGBoost uses <= for the left branch.
                if (featureValue < threshold) {
                    nodeId = left;
                } else {
                    nodeId = right;
                }
            }
        }

        System.out.println("\n===== TRAVERSAL SUMMARY =====");
        System.out.println("Trees traversed: " + totalTrees);

        System.out.printf(
                "Sum of leaf contributions: %.10f%n",
                totalContribution
        );

        System.out.println("\nAll-tree traversal completed!");
    }
}
