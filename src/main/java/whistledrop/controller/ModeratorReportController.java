package whistledrop.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import whistledrop.dto.ModeratorReportView;
import whistledrop.dto.PageResponse;
import whistledrop.dto.ReportSummary;
import whistledrop.dto.StatusChangeRequest;
import whistledrop.dto.UpdateRequest;
import whistledrop.model.Category;
import whistledrop.model.Status;
import whistledrop.service.ModeratorReportService;

import java.util.UUID;

@RestController
@RequestMapping("/api/moderator/reports")
@RequiredArgsConstructor
public class ModeratorReportController {

    private final ModeratorReportService service;

    @GetMapping
    public PageResponse<ReportSummary> list(
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return service.list(category, status, search, page, size);
    }

    @GetMapping("/{id}")
    public ModeratorReportView get(@PathVariable UUID id) {
        return service.get(id);
    }

    @PatchMapping("/{id}/status")
    public ModeratorReportView changeStatus(@PathVariable UUID id,
                                            @Valid @RequestBody StatusChangeRequest req) {
        return service.changeStatus(id, req.status(), req.message());
    }

    @PostMapping("/{id}/updates")
    public ModeratorReportView addUpdate(@PathVariable UUID id,
                                         @Valid @RequestBody UpdateRequest req) {
        return service.addUpdate(id, req.message());
    }
}