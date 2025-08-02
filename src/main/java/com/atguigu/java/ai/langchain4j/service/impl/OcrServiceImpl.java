package com.atguigu.java.ai.langchain4j.service.impl;

import com.atguigu.java.ai.langchain4j.service.OcrService;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

@Service
public class OcrServiceImpl implements OcrService {

    private static final Logger log = LoggerFactory.getLogger(OcrServiceImpl.class);

    @Override
    public String parse(MultipartFile file) {
        File tempFile = null;

        try {
            tempFile = File.createTempFile("upload-", file.getOriginalFilename());
//            log.info(file.getOriginalFilename());
            try (FileOutputStream fos = new FileOutputStream(tempFile)) {
                fos.write(file.getBytes());
            }

            String text;
            String fileName = file.getOriginalFilename().toLowerCase();

            if (fileName.endsWith(".pdf")) {
                // 使用扫描版 PDF 的 OCR 提取
                text = extractTextFromPdfAsImages(tempFile);
            } else {
                // 普通图片 OCR
                text = extractTextFromImage(tempFile);
            }

//            log.info("提取的文本内容:\n{}", text);
            text = "病例原始文本：" + text;
//            log.info(text);
            return text;

        } catch (Exception e) {
            e.printStackTrace();
            log.error("解析失败: {}", e.getMessage());
            return "解析失败：" + e.getMessage();
        } finally {
            if (tempFile != null && tempFile.exists()) {
                boolean deleted = tempFile.delete();
                if (!deleted) {
                    log.warn("临时文件删除失败：{}", tempFile.getAbsolutePath());
                }
            }
        }
    }


    private String extractTextFromPdfAsImages(File pdfFile) throws IOException, TesseractException {
        try (PDDocument document = PDDocument.load(pdfFile)) {
            PDFRenderer renderer = new PDFRenderer(document);

            Tesseract tesseract = new Tesseract();
            tesseract.setDatapath("D:\\java\\app\\tesseract\\tessdata"); // TODO: 设置你的tessdata路径
            tesseract.setLanguage("chi_sim"); // 简体中文模型

            StringBuilder fullText = new StringBuilder();

            for (int i = 0; i < document.getNumberOfPages(); i++) {
                BufferedImage image = renderer.renderImageWithDPI(i, 300); // 300dpi渲染
                String pageText = tesseract.doOCR(image);
                fullText.append(pageText).append("\n");
            }

            return fullText.toString();
        }
    }

    private String extractTextFromImage(File imageFile) throws TesseractException {
        Tesseract tesseract = new Tesseract();
        tesseract.setDatapath("D:\\java\\app\\tesseract\\tessdata"); // TODO: 设置你的tessdata路径
        tesseract.setLanguage("chi_sim"); // 简体中文模型
        return tesseract.doOCR(imageFile);
    }

    // 简单提取结构化数据的示例方法
//    private Map<String, Object> extractStructuredData(String text) {
//        Map<String, Object> result = new HashMap<>();
//
//        result.put("原始文本", text);
//
//        if (text.contains("姓名")) {
//            result.put("姓名", extractAfterKeyword(text, "姓名"));
//        }
//        if (text.contains("性别")) {
//            result.put("性别", extractAfterKeyword(text, "性别"));
//        }
//        if (text.contains("年龄")) {
//            result.put("年龄", extractAfterKeyword(text, "年龄"));
//        }
//        if (text.contains("诊断")) {
//            result.put("诊断", extractAfterKeyword(text, "诊断"));
//        }
//        if (text.contains("检查")) {
//            result.put("检查", extractAfterKeyword(text, "检查"));
//        }
//        return result;
//    }

    private String extractAfterKeyword(String text, String keyword) {
        int index = text.indexOf(keyword);
        if (index == -1) return "";

        String substring = text.substring(index + keyword.length());
        String[] parts = substring.split("[:：\\s\\n]");
        if (parts.length < 2) return "";
        return parts[1].trim();
    }
}
