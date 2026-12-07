
package com.ppml.ppml_system.ckks;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Service
public class CKKSThalComparisonService {

    private static final String WSL_DISTRIBUTION = "Ubuntu-24.04";

    private static final String CKKS_EXECUTABLE =
            "/home/pradnya/openfhe-project/ppml-ckks-engine/build/ckks_compare";

    public ThalResult compare(double thal) {

        if (!Double.isFinite(thal) ||
                (thal != 3.0 && thal != 6.0 && thal != 7.0)) {
            throw new IllegalArgumentException(
                    "For this experiment, thal must be 3, 6, or 7."
            );
        }

        try {
            ProcessBuilder builder = new ProcessBuilder(
                    "wsl.exe",
                    "-d", WSL_DISTRIBUTION,
                    "--exec", CKKS_EXECUTABLE,
                    String.valueOf(thal)
            );

            builder.redirectErrorStream(true);

            Process process = builder.start();

            boolean completed = process.waitFor(30, TimeUnit.SECONDS);

            if (!completed) {
                process.destroyForcibly();
                throw new RuntimeException("CKKS execution timed out.");
            }

            String output = new String(
                    process.getInputStream().readAllBytes(),
                    StandardCharsets.UTF_8
            );

            if (process.exitValue() != 0) {
                throw new RuntimeException("CKKS failed: " + output);
            }

            double score = Double.NaN;

            for (String line : output.split("\\R")) {
                if (line.startsWith("Encrypted result")) {
                    score = Double.parseDouble(
                            line.substring(line.indexOf(':') + 1).trim()
                    );
                }
            }

            if (!Double.isFinite(score)) {
                throw new RuntimeException(
                        "Could not read comparison result: " + output
                );
            }

            String branch = score > 0.5
                    ? "LEFT (thal < 6)"
                    : "RIGHT (thal >= 6)";

            return new ThalResult(thal, score, branch);

        } catch (IOException e) {
            throw new RuntimeException(
                    "Could not start CKKS engine.", e
            );
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(
                    "CKKS execution interrupted.", e
            );
        }
    }

    public record ThalResult(
            double thal,
            double approximationScore,
            String selectedBranch
    ) {}
}
