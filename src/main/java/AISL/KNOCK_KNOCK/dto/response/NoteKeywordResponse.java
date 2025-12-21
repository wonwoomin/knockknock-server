package AISL.KNOCK_KNOCK.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class NoteKeywordResponse {

    private Long id;           // 키워드 ID
    private String text;       // 하이라이트 텍스트 (keywordText)
    private Integer startOffset; // plain text 기준 시작 offset
    private Integer endOffset;   // plain text 기준 끝 offset
}
