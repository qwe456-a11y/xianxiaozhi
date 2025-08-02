package com.atguigu.java.ai.langchain4j.service.impl;

import com.atguigu.java.ai.langchain4j.dto.ChatMessageDTO;
import com.atguigu.java.ai.langchain4j.service.ChatRedisService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ChatRedisServiceImpl implements ChatRedisService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private ObjectMapper mapper;


    @Override
    public void saveMessageToRedis(Long userId, String sessionUuid, ChatMessageDTO message) {
        try {
            // 1. 保存消息到 chat:session:{session_uuid}:messages
            String msgKey = "chat:session:" + sessionUuid + ":messages";
            String json = mapper.writeValueAsString(message);
            stringRedisTemplate.opsForList().rightPush(msgKey, json);

            // 2. 把 sessionUuid 保存到该用户的会话列表 chat:user:sessions:{user_id}
            String sessionsKey = "chat:user:sessions:" + userId;
            if (!Boolean.TRUE.equals(stringRedisTemplate.opsForList().range(sessionsKey, 0, -1).contains(sessionUuid))) {
                stringRedisTemplate.opsForList().rightPush(sessionsKey, sessionUuid);
            }

        } catch (Exception e) {
            throw new RuntimeException("保存消息到Redis失败", e);
        }
    }

    @Override
    public List<ChatMessageDTO> getMessagesFromRedis(String sessionUuid) {
        String key = "chat:session:" + sessionUuid + ":messages";
        List<String> jsonList = stringRedisTemplate.opsForList().range(key, 0, -1);
        List<ChatMessageDTO> result = new ArrayList<>();
        if (jsonList != null) {
            for (String json : jsonList) {
                try {
                    result.add(mapper.readValue(json, ChatMessageDTO.class));
                } catch (Exception ignore) {
                }
            }
        }
        return result;
    }

    @Override
    public List<String> getUserSessionsFromRedis(Long userId) {
        String key = "chat:user:sessions:" + userId;
        return stringRedisTemplate.opsForList().range(key, 0, -1);
    }

    @Override
    public void deleteSessionFromRedis(Long userId, String sessionUuid) {
        // 1. 删除会话的消息列表
        String msgKey = "chat:session:" + sessionUuid + ":messages";
        stringRedisTemplate.delete(msgKey);

        // 2. 从该用户的会话列表中移除
        String sessionsKey = "chat:user:sessions:" + userId;
        stringRedisTemplate.opsForList().remove(sessionsKey, 0, sessionUuid);
    }
}
