package AISL.KNOCK_KNOCK.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class RecentSessionsResponse {

    @JsonProperty("recent_sessions")
    private List<RecentSessionItem> recentSessions;

    @Getter
    @Builder
    @AllArgsConstructor
    public static class RecentSessionItem {

        @JsonProperty("session_id")
        private Long sessionId;

        @JsonProperty("note_id")
        private Long noteId;

        @JsonProperty("note_title")
        private String noteTitle;

        @JsonProperty("category_id")
        private Long categoryId;

        @JsonProperty("category_name")
        private String categoryName;

        @JsonProperty("correct_count")
        private Integer correctCount;

        @JsonProperty("total_questions")
        private Integer totalQuestions;

        private Double accuracy;

        @JsonProperty("finished_at")
        private LocalDateTime finishedAt;
    }
}
