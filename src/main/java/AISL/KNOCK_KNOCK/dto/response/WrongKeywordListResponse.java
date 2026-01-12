package AISL.KNOCK_KNOCK.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.util.List;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class WrongKeywordListResponse {
    // JSON 응답에서 "keywords": [...] 형태를 만들어주는 역할을 합니다.
    private List<WrongKeywordResponse> keywords;

    public static WrongKeywordListResponse of(List<WrongKeywordResponse> keywords) {
        return new WrongKeywordListResponse(keywords);
    }
}