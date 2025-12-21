package AISL.KNOCK_KNOCK.service;

import AISL.KNOCK_KNOCK.dto.request.VerificationCodeSendRequest;
import AISL.KNOCK_KNOCK.dto.request.VerificationCodeVerifyRequest;
import AISL.KNOCK_KNOCK.dto.response.VerificationCodeVerifyResponse;
import AISL.KNOCK_KNOCK.entity.EmailVerification;
import AISL.KNOCK_KNOCK.exception.ApiException;
import AISL.KNOCK_KNOCK.repository.EmailVerificationRepository;
import AISL.KNOCK_KNOCK.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@Transactional
public class EmailVerificationService {

    private final EmailVerificationRepository emailVerificationRepository;
    private final MailService mailService;
    private final UserRepository userRepository;

    // POST /emails/verification-code/send
    public void sendVerificationCode(VerificationCodeSendRequest request) {
        String email = request.getEmail();
        String purpose = request.getPurpose(); // "SIGNUP" / "RESET_PASSWORD"

        // 0) purpose에 따른 추가 검증 (여기에 넣기!)
        if ("RESET_PASSWORD".equals(purpose)) {
            // 비밀번호 재설정이면, 반드시 가입된 이메일이어야 함
            if (!userRepository.existsByEmail(email)) {
                throw new ApiException(HttpStatus.NOT_FOUND, "등록되지 않은 이메일입니다.");
            }
        }

        if ("SIGNUP".equals(purpose)) {
            // 회원가입이면, 이미 가입된 이메일이면 안 됨
            if (userRepository.existsByEmail(email)) {
                throw new ApiException(HttpStatus.CONFLICT, "이미 가입된 이메일입니다.");
            }
        }
        // 1) 6자리 코드 생성
        String code = String.format("%06d",
                ThreadLocalRandom.current().nextInt(0, 1_000_000));

        // 2) 기존 레코드 있으면 가져오고, 없으면 새로 생성
        EmailVerification ev = emailVerificationRepository
                .findByEmailAndPurpose(email,purpose)
                .orElseGet(() -> EmailVerification.builder()
                        .email(email)
                        .purpose(purpose)
                        .build()
                );

        // 3) 코드 + 시간 갱신 (덮어쓰기 핵심)
        ev.setCode(code);
        ev.setCreatedAt(LocalDateTime.now());

        try {
            // 4) 저장 (기존 row면 update, 없던 거면 insert)
            emailVerificationRepository.save(ev);

            // 5) 메일 전송
            mailService.sendVerificationCode(email, code, purpose);

        } catch (Exception e) {
            // 메일 전송 실패 시 트랜잭션 롤백 → DB에 코드 안 남게
            throw new ApiException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "메일 전송에 실패했습니다. 잠시 후 다시 시도해주세요."
            );
        }
    }

    // POST /emails/verification-code/verify
    public VerificationCodeVerifyResponse verifyCode(VerificationCodeVerifyRequest request) {
        EmailVerification ev = emailVerificationRepository
                .findByEmailAndPurpose(
                        request.getEmail(),
                        request.getPurpose()
                )
                .orElseThrow(() ->
                        new ApiException(HttpStatus.BAD_REQUEST, "해당 이메일로 발송된 인증번호가 없습니다. 이메일을 다시 확인해주세요.")
                );

        if (!ev.getCode().equals(request.getCode())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "인증번호가 올바르지 않습니다.");
        }

        LocalDateTime limit = LocalDateTime.now().minusMinutes(10);
        if (ev.getCreatedAt().isBefore(limit)) {
            throw new ApiException(HttpStatus.GONE, "인증번호가 만료되었습니다.");
        }

        // 여기서는 DELETE 하지 않음
        return new VerificationCodeVerifyResponse(true);
    }

    // 회원가입 / 비밀번호 재설정에서 사용하는 최종 검증
    public EmailVerification validateAndConsumeCode(String email, String purpose, String code) {
        EmailVerification ev = emailVerificationRepository
                .findByEmailAndPurpose(email, purpose)
                .orElseThrow(() ->
                        new ApiException(HttpStatus.BAD_REQUEST, "해당 이메일로 발송된 인증번호가 없습니다. 이메일을 다시 확인해주세요.")
                );

        if (!ev.getCode().equals(code)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "인증번호가 올바르지 않습니다.");
        }

        LocalDateTime limit = LocalDateTime.now().minusMinutes(10);
        if (ev.getCreatedAt().isBefore(limit)) {
            throw new ApiException(HttpStatus.GONE, "인증번호가 만료되었습니다.");
        }
        

        return ev;
    }
}

