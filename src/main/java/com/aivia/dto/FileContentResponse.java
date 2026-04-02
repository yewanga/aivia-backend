package com.aivia.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileContentResponse {
    private String fileId;
    private String fileName;
    private String content;
    private List<String> headers;
    private Integer sheetCount;
    private String fileType;
}
