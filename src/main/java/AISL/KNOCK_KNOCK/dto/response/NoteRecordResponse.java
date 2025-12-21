package AISL.KNOCK_KNOCK.dto.response.record;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class NoteRecordResponse {

    @JsonProperty("note_info")
    private NoteInfo noteInfo;

    private Summary summary;

    private List<TrendItem> trend;

    @JsonProperty("recent_sessions")
    private List<RecentSessionItem> recentSessions;

    @JsonProperty("top_sessions")
    private List<TopSessionItem> topSessions;

    @JsonProperty("low_accuracy_sessions")
    private List<LowAccuracySessionItem> lowAccuracySessions;

    @JsonProperty("oldest_sessions")
    private List<OldestSessionItem> oldestSessions;

    // --------------------
    // nested DTOs
    // --------------------
    @Getter
    @Builder
    @AllArgsConstructor
    public static class NoteInfo {
        @JsonProperty("note_id")
        private Long noteId;

        @JsonProperty("note_title")
        private String noteTitle;

        @JsonProperty("category_id")
        private Long categoryId;      // null 가능

        @JsonProperty("category_name")
        private String categoryName;  // null 가능
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class Summary {
        @JsonProperty("total_sessions")
        private int totalSessions;

        @JsonProperty("total_questions")
        private int totalQuestions;

        @JsonProperty("correct_questions")
        private int correctQuestions;

        @JsonProperty("overall_accuracy")
        private double overallAccuracy;
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class TrendItem {
        @JsonProperty("session_id")
        private Long sessionId;

        @JsonProperty("finished_at")
        private LocalDateTime finishedAt;

        private double accuracy;

        @JsonProperty("wrong_rate")
        private double wrongRate;
    }

    public enum ScoreLevel {
        GREEN, YELLOW, RED
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class RecentSessionItem {
        @JsonProperty("session_id")
        private Long sessionId;

        @JsonProperty("finished_at")
        private LocalDateTime finishedAt;

        private double accuracy;

        @JsonProperty("correct_count")
        private int correctCount;

        @JsonProperty("total_questions")
        private int totalQuestions;

        @JsonProperty("score_level")
        private ScoreLevel scoreLevel;
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class TopSessionItem {
        @JsonProperty("session_id")
        private Long sessionId;

        @JsonProperty("finished_at")
        private LocalDateTime finishedAt;

        @JsonProperty("correct_count")
        private int correctCount;

        @JsonProperty("total_questions")
        private int totalQuestions;

        private double accuracy;
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class LowAccuracySessionItem {
        @JsonProperty("session_id")
        private Long sessionId;

        @JsonProperty("finished_at")
        private LocalDateTime finishedAt;

        @JsonProperty("correct_count")
        private int correctCount;

        @JsonProperty("total_questions")
        private int totalQuestions;

        private double accuracy;
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class OldestSessionItem {
        @JsonProperty("session_id")
        private Long sessionId;

        @JsonProperty("finished_at")
        private LocalDateTime finishedAt;

        @JsonProperty("correct_count")
        private int correctCount;

        @JsonProperty("total_questions")
        private int totalQuestions;

        private double accuracy;
    }
}
