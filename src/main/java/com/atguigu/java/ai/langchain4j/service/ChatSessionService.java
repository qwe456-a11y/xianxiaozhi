package com.atguigu.java.ai.langchain4j.service;

import com.atguigu.java.ai.langchain4j.entity.ChatSession;

import java.util.List;

public interface ChatSessionService {
    List<ChatSession> getUserSessions(Long userId);
}
