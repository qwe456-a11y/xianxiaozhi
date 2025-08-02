package com.atguigu.java.ai.langchain4j.mq;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import static com.atguigu.java.ai.langchain4j.config.RabbitConfig.*;

@Component
@Slf4j
public class ChatMessageProducer {

    private final RabbitTemplate rabbitTemplate;

    public ChatMessageProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendSessionPersistMessage(Long userId, String sessionUuid, java.util.List<com.atguigu.java.ai.langchain4j.dto.ChatMessageDTO> messages) {
        SessionPersistMessage msg = new SessionPersistMessage(userId, sessionUuid, messages);
        rabbitTemplate.convertAndSend(EXCHANGE_NAME, ROUTING_KEY, msg);
        log.info("✅ 已发送到 RabbitMQ: sessionUuid={}", sessionUuid);
    }
}
