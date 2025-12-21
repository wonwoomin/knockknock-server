package AISL.KNOCK_KNOCK.controller;

import AISL.KNOCK_KNOCK.dto.request.LoginRequest;
import AISL.KNOCK_KNOCK.dto.request.PasswordResetRequest;
import AISL.KNOCK_KNOCK.dto.request.SignupRequest;
import AISL.KNOCK_KNOCK.dto.response.LoginResponse;
import AISL.KNOCK_KNOCK.dto.response.MessageResponse;
import AISL.KNOCK_KNOCK.dto.response.SignupResponse;
import AISL.KNOCK_KNOCK.entity.User;
import AISL.KNOCK_KNOCK.exception.ApiException;
import AISL.KNOCK_KNOCK.repository.UserRepository;
import AISL.KNOCK_KNOCK.security.CustomUserDetails;
import AISL.KNOCK_KNOCK.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<SignupResponse> signup(
         @Valid @RequestBody SignupRequest request
    ) {
        SignupResponse response = authService.signup(request);
        // 필요하다면 여기서 자동 로그인 처리도 가능
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
         @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest
    ) {
        // 로그인 전체 로직은 AuthService로 위임
        LoginResponse response = authService.login(request, httpRequest);
        return ResponseEntity.ok(response);
    }


    @PostMapping("/password/reset")
    public ResponseEntity<MessageResponse> resetPassword(
           @Valid @RequestBody PasswordResetRequest request
    ) {
        MessageResponse response = authService.resetPassword(request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/user")
    public ResponseEntity<MessageResponse> deleteUser(
            Authentication authentication,
            HttpServletRequest request
    ) {
        // 1) 로그인 여부 + principal 체크
        if (authentication == null ||
                !(authentication.getPrincipal() instanceof CustomUserDetails principal)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");
        }

        // 2) 서비스에 비즈니스 위임 (유저 조회 + 삭제)
        MessageResponse response = authService.deleteCurrentUser(principal.getId());

        // 3) 세션/시큐리티 컨텍스트 정리 (웹 레이어 책임)
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();

        return ResponseEntity.ok(response);
    }
}

