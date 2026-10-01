package whistledrop.dto;

import whistledrop.model.Status;

public record CreateReportResponse(
        String caseCode,
        Status status,
        String message
) {}