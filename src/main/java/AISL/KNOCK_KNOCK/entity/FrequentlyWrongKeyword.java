package AISL.KNOCK_KNOCK.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "frequently_wrong_keyword")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FrequentlyWrongKeyword {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "keyword_id", nullable = false)
    private NoteKeyword keyword;

    @Column(nullable = false)
    @Builder.Default
    private Integer wrongCount = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer consecutiveCorrect = 0;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = false;

    @Column(nullable = false,
            columnDefinition = "DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP")
    private LocalDateTime updatedAt;
}


