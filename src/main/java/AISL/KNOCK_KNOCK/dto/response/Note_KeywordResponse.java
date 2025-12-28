package AISL.KNOCK_KNOCK.dto.response;
//응답 DTO 만들기(GET)
//키워드 조회**GET /notes/{noteId}/keywords**
import AISL.KNOCK_KNOCK.entity.NoteKeyword;

public record Note_KeywordResponse(
        Long id,
        String keywordText,
        int startOffset,
        int endOffset
) {
    public static Note_KeywordResponse from(NoteKeyword keyword) {
        return new Note_KeywordResponse(
                keyword.getId(),
                keyword.getKeywordText(),
                keyword.getStartOffset(),
                keyword.getEndOffset()
        );
    }
}
