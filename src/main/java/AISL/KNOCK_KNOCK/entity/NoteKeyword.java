package AISL.KNOCK_KNOCK.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "note_keyword")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NoteKeyword {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "note_id", nullable = false)
    private Note note;

    @Column(nullable = false)
    private String keywordText;

    @Column(nullable = false)
    private Integer startOffset;

    @Column(nullable = false)
    private Integer endOffset;

    @Column(nullable = false,
            columnDefinition = "DATETIME DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;

    // 키워드 삭제 시 해당 키워드를 참조하는 자주 틀린 단어 기록도 삭제
    @OneToMany(mappedBy = "keyword",
            cascade = CascadeType.REMOVE,
            orphanRemoval = true)
    private List<FrequentlyWrongKeyword> wrongKeywords = new ArrayList<>();
}


