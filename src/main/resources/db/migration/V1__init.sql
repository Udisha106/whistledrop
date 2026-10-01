CREATE TABLE reports (
                         id              UUID PRIMARY KEY,
                         case_code_hash  VARCHAR(64)   NOT NULL UNIQUE,
                         category        VARCHAR(20)   NOT NULL,
                         description     VARCHAR(5000) NOT NULL,
                         evidence_url    VARCHAR(2048),
                         status          VARCHAR(20)   NOT NULL,
                         created_at      TIMESTAMPTZ   NOT NULL,
                         updated_at      TIMESTAMPTZ   NOT NULL
);

CREATE INDEX idx_reports_status   ON reports(status);
CREATE INDEX idx_reports_category ON reports(category);

CREATE TABLE status_updates (
                                id          UUID PRIMARY KEY,
                                report_id   UUID         NOT NULL REFERENCES reports(id) ON DELETE CASCADE,
                                status      VARCHAR(20)  NOT NULL,
                                message     VARCHAR(500) NOT NULL,
                                created_at  TIMESTAMPTZ  NOT NULL
);

CREATE INDEX idx_updates_report ON status_updates(report_id);

CREATE TABLE moderators (
                            id             UUID PRIMARY KEY,
                            email          VARCHAR(255) NOT NULL UNIQUE,
                            password_hash  VARCHAR(100) NOT NULL,
                            role           VARCHAR(20)  NOT NULL
);