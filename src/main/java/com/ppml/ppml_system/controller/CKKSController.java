
package com.ppml.ppml_system.controller;

import com.ppml.ppml_system.ckks.CKKSProcessService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ckks")
public class CKKSController {

    private final CKKSProcessService ckksProcessService;

    public CKKSController(CKKSProcessService ckksProcessService) {
        this.ckksProcessService = ckksProcessService;
    }

    @PostMapping("/evaluate-age")
    public ResponseEntity<?> evaluateAge(@RequestBody AgeRequest request) {

        try {
            double score = ckksProcessService.evaluateAge(request.age());

            return ResponseEntity.ok(
                    new AgeResponse(
                            request.age(),
                            score,
                            "CKKS evaluation completed successfully"
                    )
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(
                    new ErrorResponse(e.getMessage())
            );

        } catch (RuntimeException e) {

            return ResponseEntity.internalServerError().body(
                    new ErrorResponse("CKKS engine execution failed: " + e.getMessage())
            );
        }
    }

    public record AgeRequest(double age) {}

    public record AgeResponse(
            double age,
            double score,
            String message
    ) {}

    public record ErrorResponse(String error) {}
}
