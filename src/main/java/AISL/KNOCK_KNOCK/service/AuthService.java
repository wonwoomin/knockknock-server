package AISL.KNOCK_KNOCK.service;

import AISL.KNOCK_KNOCK.dto.request.LoginRequest;
import AISL.KNOCK_KNOCK.dto.request.PasswordResetRequest;
import AISL.KNOCK_KNOCK.dto.request.SignupRequest;
import AISL.KNOCK_KNOCK.dto.response.LoginResponse;
import AISL.KNOCK_KNOCK.dto.response.MessageResponse;
import AISL.KNOCK_KNOCK.dto.response.SignupResponse;
import AISL.KNOCK_KNOCK.entity.User;
import AISL.KNOCK_KNOCK.exception.ApiException;
import AISL.KNOCK_KNOCK.repository.NoteFileRepository;
import AISL.KNOCK_KNOCK.repository.UserRepository;
import AISL.KNOCK_KNOCK.security.CustomUserDetails;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final EmailVerificationService emailVerificationService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final NoteFileRepository noteFileRepository;
    private final S3StorageService s3StorageService;
    // POST /auth/signup
    public SignupResponse signup(SignupRequest request) {

        // 1) 인증번호 최종 검증
        emailVerificationService.validateAndConsumeCode(
                request.getEmail(),
                "SIGNUP",
                request.getCode()
        );

        // 2) 이메일 중복 체크
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ApiException(HttpStatus.CONFLICT, "이미 가입된 이메일입니다.");
        }

        String encoded = passwordEncoder.encode(request.getPassword());

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(encoded)
                .build();

        User saved = userRepository.save(user);

        return new SignupResponse(saved.getId(), saved.getName(), saved.getEmail());
    }

    public LoginResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        try {
            // 1) AuthenticationManager로 이메일 + 비밀번호 검증
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            // 2) SecurityContext & 세션에 인증 정보 저장
            SecurityContextHolder.getContext().setAuthentication(authentication);

            HttpSession session = httpRequest.getSession(true);
            session.setAttribute(
                    HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                    SecurityContextHolder.getContext()
            );

            // 3) 응답 DTO 생성
            CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();

            LoginResponse.UserDto userDto = new LoginResponse.UserDto(
                    principal.getId(),
                    principal.getName(),
                    principal.getEmail()
            );

            return new LoginResponse(userDto);

        } catch (BadCredentialsException ex) {
            // 이메일이 없거나, 비밀번호가 틀렸거나 둘 다 여기로 옴
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "이메일 또는 비밀번호가 올바르지 않습니다."
            );
        }
    }

    // POST /auth/password/reset
    public MessageResponse resetPassword(PasswordResetRequest request) {

        emailVerificationService.validateAndConsumeCode(
                request.getEmail(),
                "RESET_PASSWORD",
                request.getCode()
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new ApiException(HttpStatus.NOT_FOUND, "등록되지 않은 이메일입니다.")
                );

        String encoded = passwordEncoder.encode(request.getNewPassword());
        user.setPassword(encoded);

        return new MessageResponse("비밀번호가 변경되었습니다.");
    }

    // DELETE /auth/user
    public MessageResponse deleteCurrentUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ApiException(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다.")
                );

        // ✅ 1) User 삭제 전에 S3 key 먼저 확보
        List<String> keys = noteFileRepository.findAllStoredPathsByUserId(userId);

        // ✅ 2) S3 실제 파일 삭제
        s3StorageService.deleteAllByKeys(keys);

        // ✅ 3) DB 삭제 (엔티티 cascade로 연관 데이터 삭제)
        userRepository.delete(user);

        return new MessageResponse("회원 탈퇴가 완료되었습니다.");
    }
}

