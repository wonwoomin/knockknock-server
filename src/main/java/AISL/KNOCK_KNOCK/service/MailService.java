package AISL.KNOCK_KNOCK.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MailService {

    private final JavaMailSender mailSender;

    public void sendVerificationCode(String to, String code, String purpose) {
        String subject = "[Knock_Knock] 이메일 인증번호 안내";

        String purposeText;
        if ("SIGNUP".equalsIgnoreCase(purpose)) {
            purposeText = "회원가입";
        } else if ("RESET_PASSWORD".equalsIgnoreCase(purpose)) {
            purposeText = "비밀번호 재설정";
        } else {
            purposeText = "인증";
        }

        String text = new StringBuilder()
                .append("Knock_Knock[").append(purposeText).append("]을 위한 인증번호입니다.\n\n")
                .append("인증번호: ").append(code).append("\n")
                .toString();

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);

        mailSender.send(message);
    }
}

