package AISL.KNOCK_KNOCK.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
@Entity
@Table(name = "note_file")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor

public class NoteFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "note_id", nullable = false)
    private Note note;

    @Column(nullable = false)
    private String originalName;

    // DB에는 S3 key 저장: notes/{noteId}/{uuid}.png
    @Column(nullable = false)
    private String storedPath;

    @Column
    private Long fileSize;

    @Column(nullable = false,
            columnDefinition = "DATETIME DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}

