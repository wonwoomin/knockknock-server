package AISL.KNOCK_KNOCK.service;

import AISL.KNOCK_KNOCK.config.S3Properties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.UUID;
import java.util.List;
@Service
@RequiredArgsConstructor
public class S3StorageService {

    private final S3Client s3Client;
    private final S3Properties props;

    public UploadResult uploadNoteImage(Long userId, Long noteId, MultipartFile file) throws IOException {
        String ext = resolveExt(file);
        String membersName = props.getMembersName().trim();
        String key = "members/" + membersName + "/users/" + userId + "/notes/" + noteId + "/" + UUID.randomUUID() + ext;

        PutObjectRequest putReq = PutObjectRequest.builder()
                .bucket(props.getBucket())
                .key(key)
                .contentType(file.getContentType())
                .build();

        s3Client.putObject(
                putReq,
                RequestBody.fromInputStream(file.getInputStream(), file.getSize())
        );

        return new UploadResult(key, toUrl(key));
    }

    public void deleteByKey(String key) {
        if (key == null || key.isBlank()) return;

        s3Client.deleteObject(DeleteObjectRequest.builder()
                .bucket(props.getBucket())
                .key(key)
                .build());
    }
    public void deleteAllByKeys(List<String> keys) {
        if (keys == null || keys.isEmpty()) return;

        for (String key : keys) {
            deleteByKey(key);
        }
    }
    public String toUrl(String key) {
        if (key == null) return null;
        return props.getPublicBaseUrl() + "/" + key;
    }

    private String resolveExt(MultipartFile file) {
        String ct = file.getContentType();
        if ("image/png".equals(ct)) return ".png";
        if ("image/jpeg".equals(ct)) return ".jpg";
        if ("image/webp".equals(ct)) return ".webp";
        if ("image/gif".equals(ct)) return ".gif";

        String name = file.getOriginalFilename();
        if (name != null) {
            String lower = name.toLowerCase();
            if (lower.endsWith(".png")) return ".png";
            if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return ".jpg";
            if (lower.endsWith(".webp")) return ".webp";
            if (lower.endsWith(".gif")) return ".gif";
        }

        throw new IllegalArgumentException("이미지 파일만 업로드 가능합니다.");
    }

    public record UploadResult(String key, String url) {}
}
