package aidailynews.backend.api;

import aidailynews.backend.digest.DailyDigestService;
import aidailynews.backend.digest.DigestRunResult;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/digest")
public class DigestController {

    private final DailyDigestService dailyDigestService;

    public DigestController(DailyDigestService dailyDigestService) {
        this.dailyDigestService = dailyDigestService;
    }

    @PostMapping("/run")
    public ResponseEntity<DigestRunResult> run() {
        return ResponseEntity.ok(dailyDigestService.run());
    }
}
