package AISL.KNOCK_KNOCK.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor // JSON 파싱을 위해 기본 생성자가 반드시 필요합니다.
public class KeywordCreateRequest {

    @NotBlank(message = "keywordText를 입력하세요.") // 필드가 null이거나 빈 문자열("") 또는 공백(" ")일 경우 차단
    private String keywordText;

    @NotNull(message = "startOffset/endOffset을 입력하세요.") // 필드가 null인 경우 차단
    private Integer startOffset;

    @NotNull(message = "startOffset/endOffset을 입력하세요.")
    private Integer endOffset;

    // 이 클래스에 userId 필드를 넣지 않는 이유는 명세서 상 Body(JSON)에 포함되지 않으며,
    // 컨트롤러에서 @RequestHeader를 통해 별도로 받기 때문입니다.
}