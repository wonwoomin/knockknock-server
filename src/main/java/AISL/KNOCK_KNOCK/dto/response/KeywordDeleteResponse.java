package AISL.KNOCK_KNOCK.dto.response;

public record KeywordDeleteResponse(
        String message,
        Long keywordId
) {
    public static KeywordDeleteResponse of(Long keywordId) {
        return new KeywordDeleteResponse(
                "키워드가 삭제되었습니다.",
                keywordId
        );
    }
}
