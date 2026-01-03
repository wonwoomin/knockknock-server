package AISL.KNOCK_KNOCK.controller;

import AISL.KNOCK_KNOCK.dto.response.NoteFileDeleteResponse;
import AISL.KNOCK_KNOCK.dto.response.NoteFileUploadResponse;
import AISL.KNOCK_KNOCK.security.CustomUserDetails;
import AISL.KNOCK_KNOCK.service.NoteFileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
public class NoteFileController {

    private final NoteFileService noteFileService;

    @PostMapping("/notes/{noteId}/files")
    @ResponseStatus(HttpStatus.CREATED)
    public NoteFileUploadResponse upload(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long noteId,
            @RequestPart("file") MultipartFile file
    ) {
        return noteFileService.upload(principal.getId(), noteId, file);
    }

    @DeleteMapping("/notes/{noteId}/files/{fileId}")
    public NoteFileDeleteResponse delete(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long noteId,
            @PathVariable Long fileId
    ) {
        return noteFileService.delete(principal.getId(), noteId, fileId);
    }
}
