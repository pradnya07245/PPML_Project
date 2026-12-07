package com.ppml.ppml_system.preprocessing;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class HeartDiseasePreprocessor {

    // Dataset file locations (relative to project root)
    private static final Path INPUT_FILE =
            Path.of("data", "raw", "processed.cleveland.data");

    private static final Path OUTPUT_FILE =
            Path.of("data", "processed", "heart_disease_clean.csv");

    // 13 input features + 1 target column
    private static final String[] HEADERS = {
            "age", "sex", "cp", "trestbps", "chol",
            "fbs", "restecg", "thalach", "exang",
            "oldpeak", "slope", "ca", "thal", "target"
    };

    public static void main(String[] args) {

        try {
            preprocessDataset();
        } catch (IOException e) {
            System.err.println("Preprocessing failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void preprocessDataset() throws IOException {

        if (!Files.exists(INPUT_FILE)) {
            throw new IOException(
                    "Dataset not found: " + INPUT_FILE.toAbsolutePath()
            );
        }

        // Create output directory if it does not exist
        Files.createDirectories(OUTPUT_FILE.getParent());

        int totalRows = 0;
        int validRows = 0;
        int missingRows = 0;
        int invalidRows = 0;

        try (
                BufferedReader reader = Files.newBufferedReader(
                        INPUT_FILE, StandardCharsets.UTF_8
                );

                BufferedWriter writer = Files.newBufferedWriter(
                        OUTPUT_FILE, StandardCharsets.UTF_8
                )
        ) {

            // Write CSV header
            writer.write(String.join(",", HEADERS));
            writer.newLine();

            String line;

            while ((line = reader.readLine()) != null) {

                line = line.trim();

                if (line.isEmpty()) {
                    continue;
                }

                totalRows++;

                String[] values = line.split(",", -1);

                // Check whether the row contains exactly 14 columns
                if (values.length != 14) {
                    invalidRows++;
                    continue;
                }

                // Remove extra spaces
                for (int i = 0; i < values.length; i++) {
                    values[i] = values[i].trim();
                }

                // Check for missing values represented by ?
                boolean hasMissingValue = false;

                for (String value : values) {
                    if (value.equals("?") || value.isEmpty()) {
                        hasMissingValue = true;
                        break;
                    }
                }

                if (hasMissingValue) {
                    missingRows++;
                    continue;
                }

                try {

                    // Validate the 13 feature values
                    for (int i = 0; i < 13; i++) {
                        Double.parseDouble(values[i]);
                    }

                    // Original target values: 0, 1, 2, 3, 4
                    int originalTarget = Integer.parseInt(values[13]);

                    if (originalTarget < 0 || originalTarget > 4) {
                        invalidRows++;
                        continue;
                    }

                    // Binary classification:
                    // 0 = No heart disease
                    // 1 = Heart disease
                    int binaryTarget =
                            (originalTarget == 0) ? 0 : 1;

                    // Replace original target with binary target
                    values[13] = String.valueOf(binaryTarget);

                    // Write cleaned row
                    writer.write(String.join(",", values));
                    writer.newLine();

                    validRows++;

                } catch (NumberFormatException e) {
                    invalidRows++;
                }
            }
        }

        // Display preprocessing report
        System.out.println("\n======================================");
        System.out.println(" HEART DISEASE PREPROCESSING REPORT");
        System.out.println("======================================");

        System.out.println("Total rows       : " + totalRows);
        System.out.println("Valid rows       : " + validRows);
        System.out.println("Missing rows     : " + missingRows);
        System.out.println("Invalid rows     : " + invalidRows);

        System.out.println("--------------------------------------");
        System.out.println("Original features: 13");
        System.out.println("Target classes   : 2");

        System.out.println("Target 0 = No Heart Disease");
        System.out.println("Target 1 = Heart Disease");

        System.out.println("--------------------------------------");
        System.out.println("Cleaned dataset saved successfully!");
        System.out.println("Output: " + OUTPUT_FILE.toAbsolutePath());

        System.out.println("======================================");
    }
}