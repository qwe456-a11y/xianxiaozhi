package com.atguigu.java.ai.langchain4j.mq;

import com.atguigu.java.ai.langchain4j.service.ChatMessagePersistService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import static com.atguigu.java.ai.langchain4j.config.RabbitConfig.*;

@Component
@Slf4j
public class ChatMessageConsumer {

    private final ChatMessagePersistService chatMessagePersistService;

    public ChatMessageConsumer(ChatMessagePersistService chatMessagePersistService) {
        this.chatMessagePersistService = chatMessagePersistService;
    }

    @RabbitListener(queues = QUEUE_NAME)
    public void handleSessionPersist(SessionPersistMessage msg) {
        log.info("📥 收到持久化消息: userId={}, sessionUuid={}, messages.size={}",
            msg.getUserId(), msg.getSessionUuid(),
            msg.getMessages() != null ? msg.getMessages().size() : 0);

        chatMessagePersistService.persistSessionToMySQL(msg.getUserId(), msg.getSessionUuid(), msg.getMessages());
    }
}
