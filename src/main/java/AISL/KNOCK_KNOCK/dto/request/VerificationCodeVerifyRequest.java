package AISL.KNOCK_KNOCK.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VerificationCodeVerifyRequest {
    @NotBlank(message = "이메일을 입력해주세요.")
    @Email(message = "이메일 형식이 올바르지 않습니다.")
    private String email;

    @NotBlank(message = "purpose는 필수입니다.")
    @Pattern(regexp = "SIGNUP|RESET_PASSWORD", message = "purpose 값이 올바르지 않습니다.")
    private String purpose;

    @NotBlank(message = "인증번호를 입력해주세요.")
    private String code;
}

