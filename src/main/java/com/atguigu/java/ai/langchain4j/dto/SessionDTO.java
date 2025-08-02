package com.atguigu.java.ai.langchain4j.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionDTO {
    private String sessionId;                  // 会话 UUID
    private Long userId;                       // 归属用户 ID
    private String agentType;                  // 当前会话的 agent 类型（如 'user', 'gov', 'doctor'）
    private List<MessageDTO> messages;         // 当前会话的所有消息（可选，用于一次性加载）
}

