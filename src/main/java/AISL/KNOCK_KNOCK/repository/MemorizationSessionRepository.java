package AISL.KNOCK_KNOCK.repository;

import AISL.KNOCK_KNOCK.entity.MemorizationSession;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemorizationSessionRepository
        extends JpaRepository<MemorizationSession, Long> {
}
