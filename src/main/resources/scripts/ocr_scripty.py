# ocr_script.py
import sys
import json
from paddleocr import PaddleOCR

def main():
    if len(sys.argv) < 2:
        print(json.dumps({"error": "请提供文件路径"}))
        return

    file_path = sys.argv[1]

    # 初始化 PaddleOCR
    ocr = PaddleOCR(use_angle_cls=True, lang='ch')

    # 执行 OCR
    result = ocr.ocr(file_path, cls=True)

    # 拼接文本
    texts = []
    for line in result:
        for word_info in line:
            text = word_info[1][0]
            texts.append(text)

    # 简单结构化（可替换为正则或 NER 分析）
    text_full = ' '.join(texts)
    structured = {
        "姓名": extract_field(text_full, ["姓名", "患者"], 3),
        "性别": extract_field(text_full, ["性别", "男", "女"], 1),
        "年龄": extract_field(text_full, ["年龄"], 2),
        "诊断": extract_field(text_full, ["诊断", "诊断结果"], 20),
        "主诉": extract_field(text_full, ["主诉", "症状"], 20),
    }

    print(json.dumps(structured, ensure_ascii=False))

def extract_field(text, keywords, max_len=10):
    for kw in keywords:
        idx = text.find(kw)
        if idx != -1:
            return text[idx + len(kw): idx + len(kw) + max_len].strip()
    return ""

if __name__ == '__main__':
    main()
