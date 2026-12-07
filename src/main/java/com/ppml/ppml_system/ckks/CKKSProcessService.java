
package com.ppml.ppml_system.ckks;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Service
public class CKKSProcessService {

    private static final String WSL_DISTRIBUTION = "Ubuntu-24.04";

    private static final String CKKS_EXECUTABLE =
            "/home/pradnya/openfhe-project/ppml-ckks-engine/build/ckks_engine";

    public double evaluateAge(double age) {

        if (!Double.isFinite(age) || age < 0 || age > 120) {
            throw new IllegalArgumentException(
                    "Age must be between 0 and 120."
            );
        }

        try {
            ProcessBuilder processBuilder = new ProcessBuilder(
                    "wsl.exe",
                    "-d",
                    WSL_DISTRIBUTION,
                    "--exec",
                    CKKS_EXECUTABLE,
                    String.valueOf(age)
            );

            processBuilder.redirectErrorStream(true);

            Process process = processBuilder.start();

            boolean completed = process.waitFor(
                    30,
                    TimeUnit.SECONDS
            );

            if (!completed) {
                process.destroyForcibly();
                throw new RuntimeException(
                        "CKKS engine execution timed out."
                );
            }

            String output = new String(
                    process.getInputStream().readAllBytes(),
                    StandardCharsets.UTF_8
            );

            if (process.exitValue() != 0) {
                throw new RuntimeException(
                        "CKKS engine failed: " + output
                );
            }

            for (String line : output.split("\\R")) {

                if (line.startsWith("RESULT=")) {

                    String result = line.substring(
                            "RESULT=".length()
                    ).trim();

                    return Double.parseDouble(result);
                }
            }

            throw new RuntimeException(
                    "RESULT was not found in CKKS output: " + output
            );

        } catch (IOException e) {

            throw new RuntimeException(
                    "Could not start CKKS engine.",
                    e
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new RuntimeException(
                    "CKKS execution was interrupted.",
                    e
            );
        }
    }
}
