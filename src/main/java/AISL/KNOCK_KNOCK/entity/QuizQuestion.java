package AISL.KNOCK_KNOCK.entity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "quiz_question")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QuizQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_session_id", nullable = false)
    private QuizSession quizSession;

    @ManyToOne(optional = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "keyword_id")
    private NoteKeyword keyword;

    @Column(nullable = false)
    private Integer questionOrder;

    @Column(nullable = false, columnDefinition = "TEXT") //문자열 길이가 제한되지 않아야 함 → 그래서 일반 VARCHAR 대신 TEXT 타입 사용
    private String questionText;

    @Column(nullable = false)
    private String answerText;

    @Column
    private String userAnswer;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isCorrect = false;

    @Column(nullable = false,
            columnDefinition = "DATETIME DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;
}


