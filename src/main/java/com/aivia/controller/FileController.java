package com.aivia.controller;

import com.aivia.dto.FileContentResponse;
import com.aivia.service.FileParseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/file")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin
public class FileController {

    private final FileParseService fileParseService;

    @PostMapping("/upload")
    public ResponseEntity<FileContentResponse> uploadFile(@RequestParam("file") MultipartFile file) {
        log.info("Received file upload: fileName={}, size={}",
                file.getOriginalFilename(),
                file.getSize());

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        try {
            FileContentResponse response = fileParseService.parseFile(file);
            log.info("File parsed successfully: fileId={}, fileType={}",
                    response.getFileId(),
                    response.getFileType());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Unsupported file type: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (IOException e) {
            log.error("Error parsing file: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
}
