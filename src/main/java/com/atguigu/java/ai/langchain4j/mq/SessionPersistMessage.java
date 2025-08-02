package com.atguigu.java.ai.langchain4j.mq;

import com.atguigu.java.ai.langchain4j.dto.ChatMessageDTO;

import java.io.Serializable;
import java.util.List;

public class SessionPersistMessage implements Serializable {

    private Long userId;
    private String sessionUuid;
    private List<ChatMessageDTO> messages;

    public SessionPersistMessage() {}

    public SessionPersistMessage(Long userId, String sessionUuid, List<ChatMessageDTO> messages) {
        this.userId = userId;
        this.sessionUuid = sessionUuid;
        this.messages = messages;
    }

    // getter & setter
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getSessionUuid() { return sessionUuid; }
    public void setSessionUuid(String sessionUuid) { this.sessionUuid = sessionUuid; }

    public List<ChatMessageDTO> getMessages() { return messages; }
    public void setMessages(List<ChatMessageDTO> messages) { this.messages = messages; }
}
