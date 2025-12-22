package AISL.KNOCK_KNOCK.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class NoteUpdateRequest {

    // 둘 다 선택 필드 (null 허용)
    private String title;        // 제목 변경 시 사용
    private String contentHtml;  // 본문 변경 시 사용
}