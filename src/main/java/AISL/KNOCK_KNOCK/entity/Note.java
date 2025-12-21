package AISL.KNOCK_KNOCK.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "note")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Note {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)  // 아직 유저 코드가 없어서 테스트용으로 임시적으로 nullable = true로 설정
    private User user;

    @ManyToOne(optional = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "MEDIUMTEXT") // HTML은 글자태그이미지 Base64 스타일등이 들어가서 매우 길어질 수 있음.그래서 일반 TEXT보다 더 큰 용량을 가진 MEDIUMTEXT를 사용.
    private String contentHtml;

    @Column(nullable = false)
    @Builder.Default
    private Integer sortOrder = 0;

    @Column(nullable = false,
            columnDefinition = "DATETIME DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;

    @Column(nullable = false,
            columnDefinition = "DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP")
    private LocalDateTime updatedAt;

    // 노트 삭제 시 키워드 전체 삭제
    @OneToMany(mappedBy = "note",
            cascade = CascadeType.REMOVE,
            orphanRemoval = true)
    private List<NoteKeyword> keywords = new ArrayList<>();

    // 노트 삭제 시 첨부 파일 전체 삭제
    @OneToMany(mappedBy = "note",
            cascade = CascadeType.REMOVE,
            orphanRemoval = true)
    private List<NoteFile> files = new ArrayList<>();

    // 노트 삭제 시 암기 세션 전체 삭제
    @OneToMany(mappedBy = "note",
            cascade = CascadeType.REMOVE,
            orphanRemoval = true)
    private List<MemorizationSession> memorizationSessions = new ArrayList<>();

    // 노트 삭제 시 퀴즈 세션 전체 삭제
    @OneToMany(mappedBy = "note",
            cascade = CascadeType.REMOVE,
            orphanRemoval = true)
    private List<QuizSession> quizSessions = new ArrayList<>();

    @Column(nullable = false)
    @Builder.Default
    private Integer sortOrder = 0;
}
