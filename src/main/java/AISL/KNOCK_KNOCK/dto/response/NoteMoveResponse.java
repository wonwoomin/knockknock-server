package AISL.KNOCK_KNOCK.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class NoteMoveResponse {

    private int movedCount;   // 실제로 이동 처리된 노트 개수
    private Long categoryId;  // 최종 카테고리 ID (미분류면 null)
}
