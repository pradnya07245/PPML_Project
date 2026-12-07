
package com.ppml.ppml_system.ml;

import ml.dmlc.xgboost4j.java.DMatrix;

public class XGBoostLibraryTest {

    public static void main(String[] args) {

        try {
            float[] data = {
                    1.0f, 2.0f,
                    3.0f, 4.0f
            };

            DMatrix matrix = new DMatrix(
                    data,
                    2,
                    2,
                    Float.NaN
            );

            System.out.println("XGBoost4J loaded successfully!");
            System.out.println("DMatrix created successfully.");
            System.out.println("Rows: 2");
            System.out.println("Columns: 2");

        } catch (Exception e) {
            System.err.println("XGBoost test failed!");
            e.printStackTrace();
        }
    }
}
