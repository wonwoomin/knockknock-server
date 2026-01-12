package AISL.KNOCK_KNOCK.dto.response;

import AISL.KNOCK_KNOCK.entity.NoteKeyword;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
public class KeywordCreateResponse {
    private Long id;
    private Long noteId;           // 명세서 요구 필드
    private String keywordText;
    private Integer startOffset;
    private Integer endOffset;
    private LocalDateTime createdAt; // 명세서 요구 필드

    /**
     * Entity를 Response DTO로 변환하는 정적 메서드
     */
    public static KeywordCreateResponse from(NoteKeyword entity) {
        return KeywordCreateResponse.builder()
                .id(entity.getId())
                .noteId(entity.getNote().getId())
                .keywordText(entity.getKeywordText())
                .startOffset(entity.getStartOffset())
                .endOffset(entity.getEndOffset())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}