package AISL.KNOCK_KNOCK.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class NoteCreateRequest {
    //@NotNull: null만 막음
    //@NotEmpty: null + 빈값("") 또는 빈 리스트([]) 막음
    //@NotBlank: null + "" + 공백문자(" ") 까지 완벽하게 막음 (문자열 전용)
    @NotNull(message = "title 필드가 누락되었거나 null 입니다.")
    @Size(min = 1, message = "제목은 비어 있을 수 없습니다.")
    private String title;      // 필수

    private Long categoryId;   // 선택 (없으면 미분류)
}
