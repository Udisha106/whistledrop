package whistledrop.service;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import whistledrop.dto.ModeratorReportView;
import whistledrop.dto.PageResponse;
import whistledrop.dto.ReportSummary;
import whistledrop.dto.UpdateView;
import whistledrop.exception.InvalidStatusTransitionException;
import whistledrop.exception.ReportNotFoundException;
import whistledrop.model.Category;
import whistledrop.model.Report;
import whistledrop.model.Status;
import whistledrop.model.StatusUpdate;
import whistledrop.repository.ReportRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ModeratorReportService {

    private static final int MAX_PAGE_SIZE = 100;

    private final ReportRepository reports;

    @Transactional(readOnly = true)
    public PageResponse<ReportSummary> list(Category category, Status status, String search,
                                            int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);

        Specification<Report> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (category != null) {
                predicates.add(cb.equal(root.get("category"), category));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("description")), pattern));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Report> result = reports.findAll(spec,
                PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt")));

        List<ReportSummary> items = result.getContent().stream()
                .map(r -> new ReportSummary(r.getId(), r.getCategory(), r.getStatus(),
                        preview(r.getDescription()), r.getCreatedAt(), r.getUpdatedAt()))
                .toList();

        return new PageResponse<>(items, result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public ModeratorReportView get(UUID id) {
        return toView(find(id));
    }

    @Transactional
    public ModeratorReportView changeStatus(UUID id, Status newStatus, String message) {
        Report report = find(id);
        Status current = report.getStatus();
        if (!current.canTransitionTo(newStatus)) {
            throw new InvalidStatusTransitionException(
                    "Cannot change status from " + current + " to " + newStatus);
        }
        report.setStatus(newStatus);
        addUpdate(report, newStatus, message);
        return toView(reports.saveAndFlush(report));    }

    @Transactional
    public ModeratorReportView addUpdate(UUID id, String message) {
        Report report = find(id);
        if (report.getStatus() == Status.RESOLVED || report.getStatus() == Status.DISMISSED) {
            throw new InvalidStatusTransitionException(
                    "Report is " + report.getStatus() + " and is closed to further updates");
        }
        addUpdate(report, report.getStatus(), message);
        return toView(reports.saveAndFlush(report));    }

    private void addUpdate(Report report, Status status, String message) {
        StatusUpdate u = new StatusUpdate();
        u.setReport(report);
        u.setStatus(status);
        u.setMessage(message.trim());
        report.getUpdates().add(u);
        report.setUpdatedAt(java.time.Instant.now());
    }

    private Report find(UUID id) {
        return reports.findById(id).orElseThrow(ReportNotFoundException::new);
    }

    private String preview(String description) {
        return description.length() <= 120 ? description : description.substring(0, 120) + "...";
    }

    private ModeratorReportView toView(Report r) {
        return new ModeratorReportView(r.getId(), r.getCategory(), r.getDescription(),
                r.getEvidenceUrl(), r.getStatus(), r.getCreatedAt(), r.getUpdatedAt(),
                r.getUpdates().stream()
                        .map(u -> new UpdateView(u.getStatus(), u.getMessage(), u.getCreatedAt()))
                        .toList());
    }
}