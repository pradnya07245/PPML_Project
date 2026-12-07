
package com.ppml.ppml_system.prediction;

import com.ppml.ppml_system.entity.HeartDiseasePredictionHistory;
import com.ppml.ppml_system.repository.HeartDiseasePredictionHistoryRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/prediction")
@CrossOrigin(origins = "*")
public class HeartDiseasePredictionController {

    private final HeartDiseasePredictionService predictionService;
    private final HeartDiseasePredictionHistoryRepository historyRepository;

    public HeartDiseasePredictionController(
            HeartDiseasePredictionService predictionService,
            HeartDiseasePredictionHistoryRepository historyRepository) {

        this.predictionService = predictionService;
        this.historyRepository = historyRepository;
    }

    // Heart Disease Prediction API
    @PostMapping("/heart-disease")
    public ResponseEntity<HeartDiseaseResponse> predict(
            @RequestBody HeartDiseaseRequest request) throws Exception {

        HeartDiseaseResponse response =
                predictionService.predict(request.getFeatures());

        return ResponseEntity.ok(response);
    }

    // Get Prediction History API
    @GetMapping("/history")
    public ResponseEntity<List<HeartDiseasePredictionHistory>> getPredictionHistory() {

        List<HeartDiseasePredictionHistory> history =
                historyRepository.findAllByOrderByCreatedAtDesc();

        return ResponseEntity.ok(history);
    }

    // Dashboard Statistics API
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getDashboardStatistics() {

        List<HeartDiseasePredictionHistory> history =
                historyRepository.findAllByOrderByCreatedAtDesc();

        long totalPredictions = history.size();

        long diseasePredicted = history.stream()
                .filter(record -> record.getPrediction() == 1)
                .count();

        long noDiseasePredicted = history.stream()
                .filter(record -> record.getPrediction() == 0)
                .count();

        Map<String, Object> statistics = new LinkedHashMap<>();

        statistics.put("totalPredictions", totalPredictions);
        statistics.put("diseasePredicted", diseasePredicted);
        statistics.put("noDiseasePredicted", noDiseasePredicted);

        if (!history.isEmpty()) {
            HeartDiseasePredictionHistory latest = history.get(0);

            Map<String, Object> latestPrediction = new LinkedHashMap<>();
            latestPrediction.put("id", latest.getId());
            latestPrediction.put("prediction", latest.getPrediction());
            latestPrediction.put("probability", latest.getProbability());
            latestPrediction.put("result", latest.getResult());
            latestPrediction.put("createdAt", latest.getCreatedAt());

            statistics.put("latestPrediction", latestPrediction);
        } else {
            statistics.put("latestPrediction", null);
        }

        return ResponseEntity.ok(statistics);
    }

}
