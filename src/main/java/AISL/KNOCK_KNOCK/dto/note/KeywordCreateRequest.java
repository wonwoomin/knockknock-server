package AISL.KNOCK_KNOCK.dto.note;

import lombok.Getter;

@Getter
public class KeywordCreateRequest {
    private String keywordText;
    private Integer startOffset;
    private Integer endOffset;
}
