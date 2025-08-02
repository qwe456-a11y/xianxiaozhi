package com.atguigu.java.ai.langchain4j.service;

import org.springframework.web.multipart.MultipartFile;

public interface OcrService {
    String parse(MultipartFile file);
}
