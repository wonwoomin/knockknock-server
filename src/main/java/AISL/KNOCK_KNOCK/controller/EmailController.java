package AISL.KNOCK_KNOCK.controller;

import AISL.KNOCK_KNOCK.dto.request.VerificationCodeSendRequest;
import AISL.KNOCK_KNOCK.dto.request.VerificationCodeVerifyRequest;
import AISL.KNOCK_KNOCK.dto.response.MessageResponse;
import AISL.KNOCK_KNOCK.dto.response.VerificationCodeVerifyResponse;
import AISL.KNOCK_KNOCK.service.EmailVerificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class EmailController {

    private final EmailVerificationService emailVerificationService;

    @PostMapping("/emails/verification-code/send")
    public ResponseEntity<MessageResponse> sendVerificationCode(
            @Valid @RequestBody VerificationCodeSendRequest request
    ) {
        emailVerificationService.sendVerificationCode(request);
        return ResponseEntity.ok(new MessageResponse("인증번호가 발송되었습니다."));
    }

    @PostMapping("/emails/verification-code/verify")
    public ResponseEntity<VerificationCodeVerifyResponse> verifyCode(
            @Valid @RequestBody VerificationCodeVerifyRequest request
    ) {
        VerificationCodeVerifyResponse response = emailVerificationService.verifyCode(request);
        return ResponseEntity.ok(response);
    }
}

