package AISL.KNOCK_KNOCK.dto.response;

public record WrongKeywordResponse(
        Long id,
        String text,
        int wrongCount,
        boolean isActive
) {

    public static WrongKeywordResponse of(
            Long id,
            String text,
            int wrongCount,
            boolean isActive
    ) {
        return new WrongKeywordResponse(id, text, wrongCount, isActive);
    }
}
