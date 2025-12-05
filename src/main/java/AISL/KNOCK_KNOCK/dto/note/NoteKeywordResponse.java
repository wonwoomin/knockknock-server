package AISL.KNOCK_KNOCK.dto.note;
//응답 DTO 만들기(GET)
//키워드 조회**GET /notes/{noteId}/keywords**
import AISL.KNOCK_KNOCK.entity.NoteKeyword;

public record NoteKeywordResponse(
        Long id,
        String keywordText,
        int startOffset,
        int endOffset
) {
    public static NoteKeywordResponse from(NoteKeyword keyword) {
        return new NoteKeywordResponse(
                keyword.getId(),
                keyword.getKeywordText(),
                keyword.getStartOffset(),
                keyword.getEndOffset()
        );
    }
}
