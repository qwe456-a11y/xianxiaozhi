package com.atguigu.java.ai.langchain4j.service.impl;

import com.atguigu.java.ai.langchain4j.dto.ChatMessageDTO;
import com.atguigu.java.ai.langchain4j.entity.ChatMessage;
import com.atguigu.java.ai.langchain4j.entity.ChatSession;
import com.atguigu.java.ai.langchain4j.mapper.ChatMessageMapper;
import com.atguigu.java.ai.langchain4j.mapper.ChatSessionMapper;
import com.atguigu.java.ai.langchain4j.service.ChatMessagePersistService;
import com.atguigu.java.ai.langchain4j.service.ChatRedisService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
public class ChatMessagePersistServiceImpl implements ChatMessagePersistService {

    @Resource
    private ChatMessageMapper chatMessageMapper;
    @Resource
    private ChatSessionMapper chatSessionMapper;
    @Resource
    private ChatRedisService chatRedisService;

    @Transactional
    @Override
    public void persistSessionToMySQL(Long userId, String sessionUuid, List<ChatMessageDTO> messages) {
        log.info("🚀 开始持久化会话: userId={}, sessionUuid={}", userId, sessionUuid);

        if (messages == null || messages.isEmpty()) {
            log.warn("⚠️ 消息为空，跳过持久化");
            return;
        }

        // 取第一个消息的 agentType 作为会话类型
        String agentType = messages.get(0).getAgentType();

        // 计算标题
        String title;
        List<ChatMessageDTO> userMessages = messages.stream()
                .filter(ChatMessageDTO::isUser)
                .toList();

        if (userMessages.size() >= 2) {
            String secondMsg = userMessages.get(1).getContent();
            title = secondMsg.length() > 6 ? secondMsg.substring(0, 6) : secondMsg;
        } else {
            String firstMsg = userMessages.get(0).getContent();
            title = firstMsg.length() > 6 ? firstMsg.substring(0, 6) : firstMsg;
        }

        // 使用 MyBatis-Plus 查询 session
        QueryWrapper<ChatSession> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("session_uuid", sessionUuid);
        ChatSession existingSession = chatSessionMapper.selectOne(queryWrapper);

        if (existingSession == null) {
            // 不存在，则插入
            ChatSession session = new ChatSession();
            session.setUserId(userId);
            session.setSessionUuid(sessionUuid);
            session.setAgentType(agentType);
            session.setTitle(title);
            session.setCreateTime(LocalDateTime.now());
            session.setUpdateTime(LocalDateTime.now());
            chatSessionMapper.insert(session);
            log.info("✅ ChatSession 新建成功");
        } else {
            // 已存在，更新部分字段，比如标题、更新时间等
            existingSession.setTitle(title);
            existingSession.setAgentType(agentType);
            existingSession.setUpdateTime(LocalDateTime.now());
            chatSessionMapper.updateById(existingSession);
            log.info("✅ ChatSession 更新成功");
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        for (ChatMessageDTO dto : messages) {
            ChatMessage msg = new ChatMessage();
            msg.setSessionUuid(sessionUuid);
            msg.setIsUser(dto.isUser());
            msg.setContent(dto.getContent());

            try {
                if (dto.getTimestamp() != null) {
                    msg.setCreateTime(LocalDateTime.parse(dto.getTimestamp(), formatter));
                } else {
                    msg.setCreateTime(LocalDateTime.now());
                }
            } catch (Exception e) {
                log.warn("⚠️ 时间格式解析失败: {} ，将使用当前时间", dto.getTimestamp());
                msg.setCreateTime(LocalDateTime.now());
            }

            chatMessageMapper.insert(msg);
        }
        log.info("✅ ChatMessage 保存完成: {} 条记录", messages.size());

        // 写库成功后，删除 Redis 缓存
        chatRedisService.deleteSessionFromRedis(userId, sessionUuid);
        log.info("🗑️ Redis 中会话数据已删除: userId={}, sessionUuid={}", userId, sessionUuid);
    }
}
