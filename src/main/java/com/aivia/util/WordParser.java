package com.aivia.util;

import com.aivia.dto.FileContentResponse;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@Component
public class WordParser {

    public FileContentResponse parseWord(MultipartFile file) throws IOException {
        String fileName = file.getOriginalFilename();
        String fileType = getFileType(fileName);
        String content;

        try (InputStream inputStream = file.getInputStream()) {
            if ("docx".equals(fileType)) {
                content = parseDocx(inputStream);
            } else if ("doc".equals(fileType)) {
                content = parseDoc(inputStream);
            } else {
                throw new IllegalArgumentException("Unsupported Word format: " + fileType);
            }
        }

        FileContentResponse response = new FileContentResponse();
        response.setFileId(generateFileId());
        response.setFileName(fileName);
        response.setContent(content);
        response.setFileType(fileType);

        return response;
    }

    private String parseDocx(InputStream inputStream) throws IOException {
        StringBuilder content = new StringBuilder();

        try (XWPFDocument document = new XWPFDocument(inputStream)) {
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                content.append(paragraph.getText()).append("\n");
            }
        }

        return content.toString();
    }

    private String parseDoc(InputStream inputStream) throws IOException {
        try (HWPFDocument document = new HWPFDocument(inputStream)) {
            WordExtractor extractor = new WordExtractor(document);
            return extractor.getText();
        }
    }

    private String getFileType(String fileName) {
        if (fileName == null) {
            return "";
        }
        String lowerName = fileName.toLowerCase();
        if (lowerName.endsWith(".docx")) {
            return "docx";
        } else if (lowerName.endsWith(".doc")) {
            return "doc";
        }
        return "";
    }

    private String generateFileId() {
        return java.util.UUID.randomUUID().toString();
    }
}
