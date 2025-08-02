package com.atguigu.java.ai.langchain4j.controller;

import com.atguigu.java.ai.langchain4j.entity.ChatMessage;
import com.atguigu.java.ai.langchain4j.mapper.ChatMessageMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/chat")
public class ChatMessageController {

    @Resource
    private ChatMessageMapper chatMessageMapper;

    /**
     * 获取某个会话的所有消息
     */
    @GetMapping("/messages/{sessionUuid}")
    public List<ChatMessage> getSessionMessages(@PathVariable String sessionUuid) {
        return chatMessageMapper.selectList(
            new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getSessionUuid, sessionUuid)
                .orderByAsc(ChatMessage::getCreateTime)
        );
    }
}
