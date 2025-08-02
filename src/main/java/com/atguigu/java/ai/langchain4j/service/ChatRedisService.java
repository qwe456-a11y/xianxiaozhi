package com.atguigu.java.ai.langchain4j.service;

import com.atguigu.java.ai.langchain4j.dto.ChatMessageDTO;
import java.util.List;

public interface ChatRedisService {

    /**
     * 保存单条消息到 Redis（并记录 session_uuid 到该用户的会话列表）
     */
    void saveMessageToRedis(Long userId, String sessionUuid, ChatMessageDTO message);

    /**
     * 从 Redis 获取某个会话的所有消息
     */
    List<ChatMessageDTO> getMessagesFromRedis(String sessionUuid);

    /**
     * 获取某个用户的所有会话 UUID
     */
    List<String> getUserSessionsFromRedis(Long userId);

    /**
     * 删除 Redis 中的会话记录
     */
    void deleteSessionFromRedis(Long userId, String sessionUuid);
}