package com.atguigu.java.ai.langchain4j.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageDTO {
    private boolean isUser;            // 是否是用户的消息
    private String content;            // 消息内容
    private String timestamp;          // 时间戳（可改为 Date 类型）
    private String agentType;          // 可选：用于标识当前对话的 agent 类型（如 'user', 'gov', 'doctor'）
}

