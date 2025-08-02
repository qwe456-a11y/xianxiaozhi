package com.atguigu.java.ai.langchain4j.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 存储到 Redis 的聊天消息对象
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatMessageDTO {
    private boolean isUser;     // 是否用户消息
    private String content;     // 消息内容
    private String agentType;   // agent 类型（user/gov 等）
    private String timestamp;   // 时间戳
}
