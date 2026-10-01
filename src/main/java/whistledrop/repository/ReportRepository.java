package whistledrop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import whistledrop.model.Report;

import java.util.Optional;
import java.util.UUID;

public interface ReportRepository extends JpaRepository<Report, UUID>,
        JpaSpecificationExecutor<Report> {

    Optional<Report> findByCaseCodeHash(String caseCodeHash);
}