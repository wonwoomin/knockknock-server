package AISL.KNOCK_KNOCK.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class NoteMoveRequest {

    // 이동시킬 노트 ID 목록 (필수)
    @NotEmpty(message = "noteIds는 필수입니다.")
    private List<Long> noteIds;

    // 이동할 카테고리 ID (null이면 "미분류"로 이동)
    private Long categoryId;
}
