package AISL.KNOCK_KNOCK.service;

import AISL.KNOCK_KNOCK.dto.response.record.NoteRecordResponse;
import AISL.KNOCK_KNOCK.entity.Category;
import AISL.KNOCK_KNOCK.entity.Note;
import AISL.KNOCK_KNOCK.entity.QuizSession;
import AISL.KNOCK_KNOCK.exception.ApiException;
import AISL.KNOCK_KNOCK.repository.NoteRepository;
import AISL.KNOCK_KNOCK.repository.QuizSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import AISL.KNOCK_KNOCK.dto.response.RecentSessionsResponse;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RecordService {

    private final NoteRepository noteRepository;
    private final QuizSessionRepository quizSessionRepository;

    public NoteRecordResponse getNoteRecord(Long noteId, Long userId) {

        // 1) 노트 존재 확인
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "노트를 찾을 수 없습니다."));

        // 2) 소유자 검증
        if (note.getUser() == null || !note.getUser().getId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "해당 노트에 접근할 권한이 없습니다.");
        }

        Category category = note.getCategory(); // null 가능

        // 3) 완료된 퀴즈 세션 조회 (finishedAt != null)
        List<QuizSession> sessions =
                quizSessionRepository.findByUserIdAndNoteIdAndFinishedAtIsNotNullOrderByFinishedAtAsc(userId, noteId);

        // 4) summary 계산 (전체 합)
        int totalSessions = sessions.size();
        int totalQuestions = sessions.stream().mapToInt(QuizSession::getTotalQuestions).sum();
        int correctQuestions = sessions.stream().mapToInt(QuizSession::getCorrectCount).sum();
        double overallAccuracy = calcAccuracy(correctQuestions, totalQuestions);

        // 5) trend (오래된 -> 최신)
        List<NoteRecordResponse.TrendItem> trend = sessions.stream()
                .sorted(Comparator.comparing(QuizSession::getFinishedAt))
                .map(s -> NoteRecordResponse.TrendItem.builder()
                        .sessionId(s.getId())
                        .finishedAt(s.getFinishedAt())
                        .accuracy(round2(s.getAccuracy()))
                        .wrongRate(round2(100.0 - s.getAccuracy()))
                        .build()
                )
                .toList();

        // 6) recent_sessions (최신 2개)
        List<NoteRecordResponse.RecentSessionItem> recentSessions = sessions.stream()
                .sorted(Comparator.comparing(QuizSession::getFinishedAt).reversed())
                .limit(2)
                .map(s -> NoteRecordResponse.RecentSessionItem.builder()
                        .sessionId(s.getId())
                        .finishedAt(s.getFinishedAt())
                        .accuracy(round2(s.getAccuracy()))
                        .correctCount(s.getCorrectCount())
                        .totalQuestions(s.getTotalQuestions())
                        .scoreLevel(scoreLevel(s.getAccuracy()))
                        .build()
                )
                .toList();

        // 7) top_sessions (정확도 높은 순 3개)
        List<NoteRecordResponse.TopSessionItem> topSessions = sessions.stream()
                .sorted(Comparator.comparing(QuizSession::getAccuracy).reversed()
                        .thenComparing(QuizSession::getFinishedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(3)
                .map(s -> NoteRecordResponse.TopSessionItem.builder()
                        .sessionId(s.getId())
                        .finishedAt(s.getFinishedAt())
                        .correctCount(s.getCorrectCount())
                        .totalQuestions(s.getTotalQuestions())
                        .accuracy(round2(s.getAccuracy()))
                        .build()
                )
                .toList();

        // 8) low_accuracy_sessions (정확도 낮은 순 3개)
        List<NoteRecordResponse.LowAccuracySessionItem> lowAccuracySessions = sessions.stream()
                .sorted(Comparator.comparing(QuizSession::getAccuracy)
                        .thenComparing(QuizSession::getFinishedAt, Comparator.nullsLast(Comparator.naturalOrder())))
                .limit(3)
                .map(s -> NoteRecordResponse.LowAccuracySessionItem.builder()
                        .sessionId(s.getId())
                        .finishedAt(s.getFinishedAt())
                        .correctCount(s.getCorrectCount())
                        .totalQuestions(s.getTotalQuestions())
                        .accuracy(round2(s.getAccuracy()))
                        .build()
                )
                .toList();

        // 9) oldest_sessions (오래된 순 3개)
        List<NoteRecordResponse.OldestSessionItem> oldestSessions = sessions.stream()
                .sorted(Comparator.comparing(QuizSession::getFinishedAt))
                .limit(3)
                .map(s -> NoteRecordResponse.OldestSessionItem.builder()
                        .sessionId(s.getId())
                        .finishedAt(s.getFinishedAt())
                        .correctCount(s.getCorrectCount())
                        .totalQuestions(s.getTotalQuestions())
                        .accuracy(round2(s.getAccuracy()))
                        .build()
                )
                .toList();

        // 10) 응답 조립
        return NoteRecordResponse.builder()
                .noteInfo(NoteRecordResponse.NoteInfo.builder()
                        .noteId(note.getId())
                        .noteTitle(note.getTitle())
                        .categoryId(category != null ? category.getId() : null)
                        .categoryName(category != null ? category.getName() : null) // Category 필드가 name이면 그대로
                        .build())
                .summary(NoteRecordResponse.Summary.builder()
                        .totalSessions(totalSessions)
                        .totalQuestions(totalQuestions)
                        .correctQuestions(correctQuestions)
                        .overallAccuracy(round2(overallAccuracy))
                        .build())
                .trend(trend)
                .recentSessions(recentSessions)
                .topSessions(topSessions)
                .lowAccuracySessions(lowAccuracySessions)
                .oldestSessions(oldestSessions)
                .build();
    }

    private static double calcAccuracy(int correct, int total) {
        if (total <= 0) return 0.0;
        return (correct * 100.0) / total;
    }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    // 등급 기준(원하면 변경 가능)
    private static NoteRecordResponse.ScoreLevel scoreLevel(double accuracy) {
        if (accuracy >= 70.0) return NoteRecordResponse.ScoreLevel.GREEN;
        if (accuracy >= 50.0) return NoteRecordResponse.ScoreLevel.YELLOW;
        return NoteRecordResponse.ScoreLevel.RED;
    }
    public RecentSessionsResponse getRecentSessions(Long userId, int limit) {

        int safeLimit = Math.max(1, Math.min(limit, 50)); // 1~50 제한

        List<QuizSession> sessions =
                quizSessionRepository.findByUserIdAndFinishedAtIsNotNullOrderByFinishedAtDesc(userId);

        List<RecentSessionsResponse.RecentSessionItem> items = sessions.stream()
                .limit(safeLimit)
                .map(qs -> {
                    Note note = qs.getNote();         // LAZY일 수 있음 (선택지 1의 특징)
                    Category category = qs.getCategory(); // LAZY일 수 있음

                    return RecentSessionsResponse.RecentSessionItem.builder()
                            .sessionId(qs.getId())
                            .noteId(note != null ? note.getId() : null)
                            .noteTitle(note != null ? note.getTitle() : null)
                            .categoryId(category != null ? category.getId() : null)
                            .categoryName(category != null ? category.getName() : null)
                            .correctCount(qs.getCorrectCount())
                            .totalQuestions(qs.getTotalQuestions())
                            .accuracy(round2(qs.getAccuracy()))
                            .finishedAt(qs.getFinishedAt())
                            .build();
                })
                .toList();

        return RecentSessionsResponse.builder()
                .recentSessions(items)
                .build();
    }

    private static double round2(Double v) {
        if (v == null) return 0.0;
        return Math.round(v * 100.0) / 100.0;
    }

}
