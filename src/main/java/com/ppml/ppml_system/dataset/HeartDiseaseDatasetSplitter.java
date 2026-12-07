
package com.ppml.ppml_system.dataset;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class HeartDiseaseDatasetSplitter {

    private static final Path INPUT_FILE =
            Path.of("data", "processed", "heart_disease_clean.csv");

    private static final Path OUTPUT_DIR =
            Path.of("data", "processed");

    private static final int RANDOM_SEED = 42;

    public static void main(String[] args) {
        try {
            splitDataset();
        } catch (IOException e) {
            System.err.println("Dataset splitting failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void splitDataset() throws IOException {

        List<String> lines = Files.readAllLines(INPUT_FILE);

        if (lines.size() <= 1) {
            throw new IOException("Cleaned dataset is empty.");
        }

        String header = lines.get(0);

        List<String> class0 = new ArrayList<>();
        List<String> class1 = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {
            String row = lines.get(i).trim();

            if (row.isEmpty()) continue;

            String[] values = row.split(",", -1);

            if (values.length != 14) {
                throw new IOException("Invalid row at CSV line " + (i + 1));
            }

            String target = values[13].trim();

            if (target.equals("0")) {
                class0.add(row);
            } else if (target.equals("1")) {
                class1.add(row);
            } else {
                throw new IOException("Unexpected target value: " + target);
            }
        }

        List<String> train = new ArrayList<>();
        List<String> validation = new ArrayList<>();
        List<String> test = new ArrayList<>();

        splitClass(class0, train, validation, test);
        splitClass(class1, train, validation, test);

        Collections.shuffle(train, new Random(RANDOM_SEED));
        Collections.shuffle(validation, new Random(RANDOM_SEED));
        Collections.shuffle(test, new Random(RANDOM_SEED));

        saveFile("heart_disease_train.csv", header, train);
        saveFile("heart_disease_validation.csv", header, validation);
        saveFile("heart_disease_test.csv", header, test);

        System.out.println("\n===== DATASET SPLIT REPORT =====");
        System.out.println("Total records     : " +
                (train.size() + validation.size() + test.size()));
        System.out.println("Training records  : " + train.size());
        System.out.println("Validation records: " + validation.size());
        System.out.println("Testing records   : " + test.size());
        System.out.println("--------------------------------");
        System.out.println("Class 0 total     : " + class0.size());
        System.out.println("Class 1 total     : " + class1.size());
        System.out.println("Random seed       : " + RANDOM_SEED);
        System.out.println("Dataset splitting completed!");
    }

    private static void splitClass(
            List<String> records,
            List<String> train,
            List<String> validation,
            List<String> test) {

        Collections.shuffle(records, new Random(RANDOM_SEED));

        int total = records.size();

        int trainCount = (int) Math.round(total * 0.70);
        int validationCount = (int) Math.round(total * 0.15);

        train.addAll(records.subList(0, trainCount));

        validation.addAll(records.subList(
                trainCount, trainCount + validationCount));

        test.addAll(records.subList(
                trainCount + validationCount, total));
    }

    private static void saveFile(
            String fileName,
            String header,
            List<String> records) throws IOException {

        List<String> output = new ArrayList<>();
        output.add(header);
        output.addAll(records);

        Files.write(OUTPUT_DIR.resolve(fileName), output);
    }
}
