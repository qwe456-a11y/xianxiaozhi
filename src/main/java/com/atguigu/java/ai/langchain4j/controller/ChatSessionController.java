package com.atguigu.java.ai.langchain4j.controller;

import com.atguigu.java.ai.langchain4j.dto.ChatMessageDTO;
import com.atguigu.java.ai.langchain4j.mq.ChatMessageProducer;
import com.atguigu.java.ai.langchain4j.service.ChatRedisService;
import com.atguigu.java.ai.langchain4j.service.ChatSessionService;
import com.atguigu.java.ai.langchain4j.utils.UserHolder;
import com.atguigu.java.ai.langchain4j.entity.ChatSession;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/chat")
public class ChatSessionController {

    @Resource
    private ChatMessageProducer chatMessageProducer;

    @Resource
    private ChatRedisService chatRedisService;

    @DeleteMapping("/session/{sessionUuid}")
    public String deleteSession(@PathVariable("sessionUuid") String sessionUuid) {
        Long userId = UserHolder.getUser().getId();

        // 从 Redis 读取完整消息列表
        List<ChatMessageDTO> messages = chatRedisService.getMessagesFromRedis(sessionUuid);

        // 异步发送完整消息到 RabbitMQ
        chatMessageProducer.sendSessionPersistMessage(userId, sessionUuid, messages);

        // 不直接删除 Redis，等待异步持久化完成后删除
        return "会话已提交到异步持久化队列，Redis数据将在持久化后删除";
    }

    @Resource
    private ChatSessionService chatSessionService;

    /**
     * 获取历史会话列表
     */
    @GetMapping("/sessions")
    public List<ChatSession> getUserSessions() {
        Long userId = UserHolder.getUser().getId();
        return chatSessionService.getUserSessions(userId);
    }

}
