package com.aivia.service;

import com.aivia.dto.FileContentResponse;
import com.aivia.util.ExcelParser;
import com.aivia.util.WordParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileParseService {

    private final ExcelParser excelParser;
    private final WordParser wordParser;

    public FileContentResponse parseFile(MultipartFile file) throws IOException {
        String fileName = file.getOriginalFilename();
        if (fileName == null) {
            throw new IllegalArgumentException("File name is null");
        }

        String lowerName = fileName.toLowerCase();

        if (lowerName.endsWith(".xlsx") || lowerName.endsWith(".xls")) {
            log.info("Parsing Excel file: {}", fileName);
            return excelParser.parseExcel(file);
        } else if (lowerName.endsWith(".docx") || lowerName.endsWith(".doc")) {
            log.info("Parsing Word file: {}", fileName);
            return wordParser.parseWord(file);
        } else {
            throw new IllegalArgumentException("Unsupported file type: " + fileName);
        }
    }
}
