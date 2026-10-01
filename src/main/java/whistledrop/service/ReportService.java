package whistledrop.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import whistledrop.dto.CreateReportRequest;
import whistledrop.dto.CreateReportResponse;
import whistledrop.dto.TrackResponse;
import whistledrop.dto.UpdateView;
import whistledrop.exception.ReportNotFoundException;
import whistledrop.model.Report;
import whistledrop.model.Status;
import whistledrop.repository.ReportRepository;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reports;
    private final CaseCodeService codes;

    @Transactional
    public CreateReportResponse submit(CreateReportRequest req) {
        String caseCode = codes.generate();

        Report report = new Report();
        report.setCaseCodeHash(codes.hash(codes.normalize(caseCode)));
        report.setCategory(req.category());
        report.setDescription(req.description().trim());
        report.setEvidenceUrl(req.evidenceUrl());
        report.setStatus(Status.SUBMITTED);
        reports.save(report);

        return new CreateReportResponse(
                caseCode,
                Status.SUBMITTED,
                "Save this case code now. It cannot be recovered or shown again.");
    }

    @Transactional(readOnly = true)
    public TrackResponse track(String rawCode) {
        String normalized = codes.normalize(rawCode);
        if (!codes.isWellFormed(normalized)) {
            throw new ReportNotFoundException();
        }

        Report report = reports.findByCaseCodeHash(codes.hash(normalized))
                .orElseThrow(ReportNotFoundException::new);

        return new TrackResponse(
                report.getCategory(),
                report.getStatus(),
                report.getCreatedAt(),
                report.getUpdatedAt(),
                report.getUpdates().stream()
                        .map(u -> new UpdateView(u.getStatus(), u.getMessage(), u.getCreatedAt()))
                        .toList());
    }
}