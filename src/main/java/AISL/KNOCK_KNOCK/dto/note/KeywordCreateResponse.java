package AISL.KNOCK_KNOCK.dto.note;

import AISL.KNOCK_KNOCK.entity.NoteKeyword;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class KeywordCreateResponse {
    private Long id;
    private String keywordText;
    private Integer startOffset;
    private Integer endOffset;

    public static KeywordCreateResponse from(NoteKeyword keyword) {
        return KeywordCreateResponse.builder()
                .id(keyword.getId())
                .keywordText(keyword.getKeywordText())
                .startOffset(keyword.getStartOffset())
                .endOffset(keyword.getEndOffset())
                .build();
    }
}
