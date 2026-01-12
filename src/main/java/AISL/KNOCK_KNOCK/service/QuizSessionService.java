package AISL.KNOCK_KNOCK.service;

import AISL.KNOCK_KNOCK.dto.request.QuizSessionCreateRequest;
import AISL.KNOCK_KNOCK.dto.response.QuizQuestionResponse;
import AISL.KNOCK_KNOCK.dto.response.QuizSessionCreateResponse;
import AISL.KNOCK_KNOCK.dto.response.QuizSessionDetailResponse;
import AISL.KNOCK_KNOCK.entity.Note;
import AISL.KNOCK_KNOCK.entity.NoteKeyword;
import AISL.KNOCK_KNOCK.entity.QuizQuestion;
import AISL.KNOCK_KNOCK.entity.QuizSession;
import AISL.KNOCK_KNOCK.repository.NoteKeywordRepository;
import AISL.KNOCK_KNOCK.repository.NoteRepository;
import AISL.KNOCK_KNOCK.repository.QuizQuestionRepository;
import AISL.KNOCK_KNOCK.repository.QuizSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import AISL.KNOCK_KNOCK.dto.request.QuizGradeRequest;
import AISL.KNOCK_KNOCK.dto.response.QuizGradeResponse;
import AISL.KNOCK_KNOCK.entity.FrequentlyWrongKeyword;
import AISL.KNOCK_KNOCK.entity.User;
import AISL.KNOCK_KNOCK.repository.FrequentlyWrongKeywordRepository;


import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class QuizSessionService {

    private final QuizSessionRepository quizSessionRepository;
    private final QuizQuestionRepository quizQuestionRepository;
    private final NoteRepository noteRepository;
    private final NoteKeywordRepository noteKeywordRepository;
    private final FrequentlyWrongKeywordRepository frequentlyWrongKeywordRepository;
    // -----------------------------
    // 1) 퀴즈 세션 생성
    // -----------------------------
    @Transactional
    public QuizSessionCreateResponse createSession(Long userId, QuizSessionCreateRequest req) {


        Note note = noteRepository.findById(req.getNoteId())
                .orElseThrow(() -> new RuntimeException("노트를 찾을 수 없습니다."));

        if (!note.getUser().getId().equals(userId)) {
            throw new RuntimeException("다른 사용자의 노트로 퀴즈를 생성할 수 없습니다.");
        }

        List<NoteKeyword> keywords = noteKeywordRepository.findAllByNote_Id(note.getId());
        if (keywords.isEmpty()) {
            throw new RuntimeException("키워드가 없어 퀴즈를 생성할 수 없습니다.");
        }

        QuizSession session = QuizSession.builder()
                .user(note.getUser())
                .note(note)
                .category(note.getCategory())
                .mode(req.getMode())
                .retryLevel(1)
                .totalQuestions(keywords.size())
                .correctCount(0)
                .accuracy(0.0)
                .startedAt(LocalDateTime.now())
                .build();

        quizSessionRepository.save(session);

        // 문제 생성
        AtomicInteger order = new AtomicInteger(1);
        List<QuizQuestion> questions = keywords.stream().map(k ->
                QuizQuestion.builder()
                        .quizSession(session)
                        .keyword(k)
                        .questionOrder(order.getAndIncrement())
                        .questionText(makeBlankQuestion(note.getContentHtml(), k))
                        .answerText(k.getKeywordText())
                        .isCorrect(false)
                        .createdAt(LocalDateTime.now())
                        .build()
        ).toList();

        quizQuestionRepository.saveAll(questions);

        List<QuizSessionCreateResponse.QuestionDto> questionDtos =
                questions.stream()
                        .map(q -> QuizSessionCreateResponse.QuestionDto.builder()
                                .questionId(q.getId())
                                .keywordId(q.getKeyword().getId())
                                .keywordText(q.getKeyword().getKeywordText())
                                .startOffset(q.getKeyword().getStartOffset())
                                .endOffset(q.getKeyword().getEndOffset())
                                .build()
                        ).toList();

        return QuizSessionCreateResponse.builder()
                .sessionId(session.getId())
                .noteId(note.getId())
                .mode(session.getMode())
                .questions(questionDtos)
                .build();
    }

    // plain text → 빈칸 변환
    private String makeBlankQuestion(String content, NoteKeyword k) {
        String plain = content.replaceAll("<[^>]*>", "");
        return plain.substring(0, k.getStartOffset())
                + "____"
                + plain.substring(k.getEndOffset());
    }

    // -----------------------------
    // 2) 세션 상세조회
    // -----------------------------
    @Transactional(readOnly = true)
    public QuizSessionDetailResponse getSessionDetail(Long userId, Long sessionId) {

        QuizSession session = quizSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("세션을 찾을 수 없습니다."));

        // 권한 체크 (세션 소유자와 로그인 사용자 일치)
        if (!session.getUser().getId().equals(userId)) {
            throw new RuntimeException("다른 사용자의 퀴즈 세션은 조회할 수 없습니다.");
        }

        String status = (session.getFinishedAt() == null)
                ? "IN_PROGRESS"
                : "GRADED";

        List<QuizQuestionResponse> questionDtos =
                session.getQuestions().stream()
                        .map(q -> QuizQuestionResponse.builder()
                                .id(q.getId())
                                .keywordId(q.getKeyword() != null ? q.getKeyword().getId() : null)
                                .questionText(q.getQuestionText())
                                .answerText(q.getAnswerText())
                                .userAnswer(q.getUserAnswer())
                                .isCorrect(q.getIsCorrect())
                                .build()
                        ).toList();

        return QuizSessionDetailResponse.builder()
                .sessionId(session.getId())
                .noteId(session.getNote().getId())
                .mode(session.getMode())
                .status(status)
                .questions(questionDtos)
                .build();
    }
    /**
     * 일괄 채점 (grade 버튼)
     * POST /quiz-sessions/{sessionId}/grade
     */
    @Transactional
    public QuizGradeResponse gradeSession(Long userId, Long sessionId, QuizGradeRequest request) {

        // 1) 세션 조회
        QuizSession session = quizSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("퀴즈 세션을 찾을 수 없습니다."));

        // 권한 체크 (세션 소유자와 로그인 사용자 일치)
        if (!session.getUser().getId().equals(userId)) {
            throw new RuntimeException("다른 사용자의 퀴즈 세션은 채점할 수 없습니다.");
        }

        // 2) 이미 finished_at 있으면 채점 불가
        if (session.getFinishedAt() != null) {
            throw new RuntimeException("이미 채점이 완료된 세션입니다.");
        }

        // 3) answers 유효성 검사
        if (request == null || request.getAnswers() == null || request.getAnswers().isEmpty()) {
            throw new RuntimeException("answers 배열은 비어 있을 수 없습니다.");
        }

        // 세션에 속한 모든 문제를 미리 가져오기
        List<QuizQuestion> questions = quizQuestionRepository.findByQuizSessionId(sessionId);
        if (questions.isEmpty()) {
            throw new RuntimeException("해당 세션에 등록된 문제가 없습니다.");
        }

        // questionId -> QuizQuestion 매핑
        Map<Long, QuizQuestion> questionMap = new HashMap<>();
        for (QuizQuestion q : questions) {
            questionMap.put(q.getId(), q);
        }

        int correctCount = 0;

        // 4) 각 문제에 대해 채점
        for (QuizGradeRequest.AnswerDto answerDto : request.getAnswers()) {

            if (answerDto.getQuestionId() == null) {
                throw new RuntimeException("questionId는 필수입니다.");
            }

            QuizQuestion question = questionMap.get(answerDto.getQuestionId());
            if (question == null) {
                throw new RuntimeException("해당 세션에 속하지 않는 문제 ID입니다. questionId=" + answerDto.getQuestionId());
            }

            String userAnswer = answerDto.getUserAnswer();
            question.setUserAnswer(userAnswer);

            boolean isCorrect = isCorrectAnswer(question.getAnswerText(), userAnswer);
            question.setIsCorrect(isCorrect);

            // 정답/오답에 따라 frequently_wrong_keyword 업데이트
            NoteKeyword keyword = question.getKeyword();  // null일 수도 있음
            if (keyword != null) {
                updateFrequentlyWrongKeyword(session.getUser(), keyword, isCorrect);
            }

            if (isCorrect) {
                correctCount++;
            }
        }

        // 전체 문제 수 (세션에 등록된 기준)
        int totalQuestions = questions.size();
        int incorrectCount = totalQuestions - correctCount;
        double accuracy = totalQuestions > 0
                ? (correctCount * 100.0) / totalQuestions
                : 0.0;

        // 5) 세션 요약 정보 업데이트
        LocalDateTime now = LocalDateTime.now();
        session.setCorrectCount(correctCount);
        session.setTotalQuestions(totalQuestions);
        session.setAccuracy(accuracy);
        session.setFinishedAt(now);

        // 6) 응답 생성
        return QuizGradeResponse.builder()
                .sessionId(session.getId())
                .noteId(session.getNote().getId())
                .correctCount(correctCount)
                .incorrectCount(incorrectCount)
                .accuracy(accuracy)
                .status("GRADED")
                .finishedAt(session.getFinishedAt())
                .build();
    }

    /**
     * 정답 판단 로직
     * - 앞뒤 공백 제거 후 비교
     * - 대소문자 구분 안 함
     */
    private boolean isCorrectAnswer(String answerText, String userAnswer) {
        if (answerText == null) return false;
        if (userAnswer == null) return false;

        String expected = answerText.trim();
        String actual = userAnswer.trim();

        return expected.equalsIgnoreCase(actual);
    }

    /**
     * frequent_wrong_keyword 업데이트 로직
     *
     * - 정답인 경우:
     *      consecutive_correct += 1
     *      if is_active == 1 AND consecutive_correct >= 2 -> is_active = 0
     * - 오답인 경우:
     *      wrong_count += 1
     *      consecutive_correct = 0
     *      if wrong_count >= 3 -> is_active = 1
     */
    private void updateFrequentlyWrongKeyword(User user, NoteKeyword keyword, boolean isCorrect) {

        FrequentlyWrongKeyword record =
                frequentlyWrongKeywordRepository
                        .findByUserIdAndKeywordId(user.getId(), keyword.getId())
                        .orElseGet(() -> {
                            FrequentlyWrongKeyword r = new FrequentlyWrongKeyword();
                            r.setUser(user);
                            r.setKeyword(keyword);
                            r.setWrongCount(0);
                            r.setConsecutiveCorrect(0);
                            r.setIsActive(false);
                            // ★ 새로 만들 때 updatedAt 기본값 세팅
                            r.setUpdatedAt(LocalDateTime.now());
                            return r;
                        });

        // ★ 기존 레코드여도 이번 채점 시각으로 갱신
        record.setUpdatedAt(LocalDateTime.now());

        if (isCorrect) {
            // 정답
            record.setConsecutiveCorrect(record.getConsecutiveCorrect() + 1);

            if (Boolean.TRUE.equals(record.getIsActive())
                    && record.getConsecutiveCorrect() >= 2) {
                // 약점 자동 해제
                record.setIsActive(false);
            }
        } else {
            // 오답
            record.setWrongCount(record.getWrongCount() + 1);
            record.setConsecutiveCorrect(0);

            if (record.getWrongCount() >= 3) {
                // 약점 등록
                record.setIsActive(true);
            }
        }

        frequentlyWrongKeywordRepository.save(record);
    }
}