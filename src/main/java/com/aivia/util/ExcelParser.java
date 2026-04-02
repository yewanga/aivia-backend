package com.aivia.util;

import com.aivia.dto.FileContentResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Component
public class ExcelParser {

    public FileContentResponse parseExcel(MultipartFile file) throws IOException {
        String fileName = file.getOriginalFilename();
        String fileType = getFileType(fileName);

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = getWorkbook(inputStream, fileType)) {

            List<String> headers = new ArrayList<>();
            StringBuilder content = new StringBuilder();

            Sheet sheet = workbook.getSheetAt(0);

            // 读取表头（第一行）
            Row headerRow = sheet.getRow(0);
            if (headerRow != null) {
                for (Cell cell : headerRow) {
                    String cellValue = getCellValueAsString(cell);
                    headers.add(cellValue);
                    content.append(cellValue).append("\t");
                }
                content.append("\n");
            }

            // 读取数据行（前100行用于预览）
            int rowCount = Math.min(100, sheet.getPhysicalNumberOfRows());
            for (int i = 1; i < rowCount; i++) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    for (Cell cell : row) {
                        String cellValue = getCellValueAsString(cell);
                        content.append(cellValue).append("\t");
                    }
                    content.append("\n");
                }
            }

            FileContentResponse response = new FileContentResponse();
            response.setFileId(generateFileId());
            response.setFileName(fileName);
            response.setContent(content.toString());
            response.setHeaders(headers);
            response.setSheetCount(workbook.getNumberOfSheets());
            response.setFileType(fileType);

            return response;
        }
    }

    private Workbook getWorkbook(InputStream inputStream, String fileType) throws IOException {
        if ("xlsx".equals(fileType)) {
            return new XSSFWorkbook(inputStream);
        } else if ("xls".equals(fileType)) {
            return new HSSFWorkbook(inputStream);
        }
        throw new IllegalArgumentException("Unsupported Excel format: " + fileType);
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf(cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            case BLANK:
                return "";
            default:
                return "";
        }
    }

    private String getFileType(String fileName) {
        if (fileName == null) {
            return "";
        }
        String lowerName = fileName.toLowerCase();
        if (lowerName.endsWith(".xlsx")) {
            return "xlsx";
        } else if (lowerName.endsWith(".xls")) {
            return "xls";
        }
        return "";
    }

    private String generateFileId() {
        return java.util.UUID.randomUUID().toString();
    }
}
