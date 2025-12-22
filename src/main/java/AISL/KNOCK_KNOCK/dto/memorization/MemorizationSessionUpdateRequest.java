package AISL.KNOCK_KNOCK.dto.memorization;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class MemorizationSessionUpdateRequest {

    private Integer progressLine;
    private String lastTypedText;

    public boolean hasNoUpdateField() {
        return progressLine == null && lastTypedText == null;
    }
}
