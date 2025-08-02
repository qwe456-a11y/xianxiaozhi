package com.atguigu.java.ai.langchain4j.service;

import com.atguigu.java.ai.langchain4j.dto.ChatMessageDTO;

import java.util.List;

public interface ChatMessagePersistService {
    void persistSessionToMySQL(Long userId, String sessionUuid, List<ChatMessageDTO> messages);
}
