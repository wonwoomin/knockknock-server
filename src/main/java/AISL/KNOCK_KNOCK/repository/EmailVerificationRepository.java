package AISL.KNOCK_KNOCK.repository;

import AISL.KNOCK_KNOCK.entity.EmailVerification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmailVerificationRepository extends JpaRepository<EmailVerification, Long> {

    // email + purpose 기준 최신 1건
//    Optional<EmailVerification> findTopByEmailAndPurposeOrderByCreatedAtDesc(String email, String purpose);
    Optional<EmailVerification> findByEmailAndPurpose(String email, String purpose);
}
