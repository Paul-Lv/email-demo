package repository;

import entity.EmailAudit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EmailAuditRepository extends JpaRepository<EmailAudit, UUID> {
    List<EmailAudit> findByStatusAndAttemptCountLessThan(String status, int maxAttempts);
}