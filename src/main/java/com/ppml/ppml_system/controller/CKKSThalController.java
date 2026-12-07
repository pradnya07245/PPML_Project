
package com.ppml.ppml_system.controller;

import com.ppml.ppml_system.ckks.CKKSThalComparisonService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ckks")
public class CKKSThalController {

    private final CKKSThalComparisonService comparisonService;

    public CKKSThalController(
            CKKSThalComparisonService comparisonService) {
        this.comparisonService = comparisonService;
    }

    @PostMapping("/compare-thal")
    public ResponseEntity<?> compareThal(
            @RequestBody ThalRequest request) {

        try {
            return ResponseEntity.ok(
                    comparisonService.compare(request.thal())
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    new ErrorResponse(e.getMessage())
            );

        } catch (RuntimeException e) {
            return ResponseEntity.internalServerError().body(
                    new ErrorResponse(e.getMessage())
            );
        }
    }

    public record ThalRequest(double thal) {}

    public record ErrorResponse(String error) {}
}
