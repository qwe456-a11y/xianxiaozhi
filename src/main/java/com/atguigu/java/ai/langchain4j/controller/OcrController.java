package com.atguigu.java.ai.langchain4j.controller;

import com.atguigu.java.ai.langchain4j.assistant.XiaozhiAgent;
import com.atguigu.java.ai.langchain4j.assistant.YibaoGovAgent;
import com.atguigu.java.ai.langchain4j.service.OcrService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import java.io.BufferedWriter;
import java.io.IOException;

@Tag(name = "病历OCR识别")
@RestController
@RequestMapping("/ocr")
@CrossOrigin
@Slf4j
public class OcrController {

    @Autowired
    private OcrService ocrService;

    @Autowired
    private XiaozhiAgent xiaozhiAgent;

    @PostMapping(value = "/userupload", produces = "text/stream;charset=utf-8")
    public Flux<String> userupload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("memoryId") String memoryId) {

        String ocrText = ocrService.parse(file);

        if (ocrText == null || ocrText.trim().isEmpty()) {
            return Flux.just("无法识别到有效文本内容，请重新上传清晰的病历图片。");
        }

        int maxLength = 8192;

        // 分段处理
        if (ocrText.length() <= maxLength) {
            return xiaozhiAgent.chat(memoryId, ocrText);
        } else {
            // 多段拼接成一个Flux
            return splitText(ocrText, maxLength)
                    .flatMap(chunk -> {
                        return xiaozhiAgent.chat(memoryId, chunk);
                    });
        }
    }

    @Autowired
    private YibaoGovAgent yibaoGovAgent;

    @PostMapping(value = "/govupload", produces = "text/stream;charset=utf-8")
    public Flux<String> govupload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("memoryId") String memoryId) {

        String ocrText = ocrService.parse(file);

        if (ocrText == null || ocrText.trim().isEmpty()) {
            return Flux.just("无法识别到有效文本内容，请重新上传清晰的病历图片。");
        }

        int maxLength = 8192;

        // 分段处理
        if (ocrText.length() <= maxLength) {
            return yibaoGovAgent.chat(memoryId, ocrText);
        } else {
            // 多段拼接成一个Flux
            return splitText(ocrText, maxLength)
                    .flatMap(chunk -> {
                        return yibaoGovAgent.chat(memoryId, chunk);
                    });
        }
    }

    private Flux<String> splitText(String text, int maxLen) {
        int length = text.length();
        return Flux.range(0, (length + maxLen - 1) / maxLen)
                .map(i -> {
                    int start = i * maxLen;
                    int end = Math.min(start + maxLen, length);
                    return text.substring(start, end);
                });
    }

}

