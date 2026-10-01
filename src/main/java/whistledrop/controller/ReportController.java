package whistledrop.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import whistledrop.dto.CreateReportRequest;
import whistledrop.dto.CreateReportResponse;
import whistledrop.dto.TrackRequest;
import whistledrop.dto.TrackResponse;
import whistledrop.service.ReportService;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService service;

    @PostMapping
    public ResponseEntity<CreateReportResponse> submit(@Valid @RequestBody CreateReportRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.submit(req));
    }

    @PostMapping("/track")
    public TrackResponse track(@Valid @RequestBody TrackRequest req) {
        return service.track(req.caseCode());
    }
}