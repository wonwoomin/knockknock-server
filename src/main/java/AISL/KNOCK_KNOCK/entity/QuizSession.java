package AISL.KNOCK_KNOCK.entity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "quiz_session")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QuizSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "note_id", nullable = false)
    private Note note;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false)
    private String mode;

    @Column(nullable = false)
    @Builder.Default
    private Integer retryLevel = 1;

    @Column(nullable = false)
    private Integer totalQuestions;

    @Column(nullable = false)
    private Integer correctCount;

    @Column(nullable = false)
    private Double accuracy;

    @Column(nullable = false,
            columnDefinition = "DATETIME DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime startedAt;

    @Column
    private LocalDateTime finishedAt;

    // 퀴즈 세션 삭제 시 퀴즈 문항 전체 삭제
    @OneToMany(mappedBy = "quizSession",
            cascade = CascadeType.REMOVE,
            orphanRemoval = true)
    private List<QuizQuestion> questions = new ArrayList<>();
}


