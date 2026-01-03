package AISL.KNOCK_KNOCK.service;

import AISL.KNOCK_KNOCK.dto.response.NoteFileDeleteResponse;
import AISL.KNOCK_KNOCK.dto.response.NoteFileUploadResponse;
import AISL.KNOCK_KNOCK.entity.Note;
import AISL.KNOCK_KNOCK.entity.NoteFile;
import AISL.KNOCK_KNOCK.exception.ApiException;
import AISL.KNOCK_KNOCK.repository.NoteFileRepository;
import AISL.KNOCK_KNOCK.repository.NoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class NoteFileService {

    private final NoteRepository noteRepository;
    private final NoteFileRepository noteFileRepository;
    private final S3StorageService s3StorageService;

    private static final long MAX_SIZE = 10 * 1024 * 1024; // 10MB

    public NoteFileUploadResponse upload(Long userId, Long noteId, MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "파일을 업로드하세요.");
        }

        if (file.getSize() > MAX_SIZE) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "최대 10MB까지 업로드 가능합니다.");
        }

        String ct = file.getContentType();
        boolean ok = "image/png".equals(ct) || "image/jpeg".equals(ct) || "image/webp".equals(ct) || "image/gif".equals(ct);
        if (!ok) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "이미지 파일만 업로드 가능합니다.");
        }

        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "노트를 찾을 수 없습니다."));

        if (note.getUser() == null || !note.getUser().getId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "업로드 권한이 없습니다.");
        }

        try {
            S3StorageService.UploadResult result = s3StorageService.uploadNoteImage(userId, noteId, file);

            // DB에는 key 저장
            NoteFile saved = noteFileRepository.save(NoteFile.builder()
                    .note(note)
                    .originalName(file.getOriginalFilename())
                    .storedPath(result.key())
                    .fileSize(file.getSize())
                    .build());
            note.setUpdatedAt(LocalDateTime.now());

            // 응답에서는 URL 반환
            return NoteFileUploadResponse.builder()
                    .id(saved.getId())
                    .noteId(noteId)
                    .originalName(saved.getOriginalName())
                    .storedPath(result.url())
                    .fileSize(saved.getFileSize())
                    .createdAt(saved.getCreatedAt())
                    .build();

        } catch (Exception e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "파일 업로드에 실패했습니다.");
        }
    }

    public NoteFileDeleteResponse delete(Long userId, Long noteId, Long fileId) {

        NoteFile nf = noteFileRepository.findById(fileId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "파일을 찾을 수 없습니다."));

        if (nf.getNote() == null || !nf.getNote().getId().equals(noteId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "파일을 찾을 수 없습니다.");
        }

        if (nf.getNote().getUser() == null || !nf.getNote().getUser().getId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "삭제 권한이 없습니다.");
        }

        String key = nf.getStoredPath();
        // 혹시 예전 URL 데이터가 섞여있으면 보호
        if (key != null && !(key.startsWith("http://") || key.startsWith("https://"))) {
            s3StorageService.deleteByKey(key);
        }

        noteFileRepository.delete(nf);
        nf.getNote().setUpdatedAt(LocalDateTime.now());

        return NoteFileDeleteResponse.builder()
                .message("파일이 삭제되었습니다.")
                .fileId(fileId)
                .build();
    }
}
