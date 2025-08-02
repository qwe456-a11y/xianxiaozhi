package com.atguigu.java.ai.langchain4j.controller;

import com.atguigu.java.ai.langchain4j.assistant.XiaozhiAgent;
import com.atguigu.java.ai.langchain4j.assistant.YibaoGovAgent;
import com.atguigu.java.ai.langchain4j.bean.ChatForm;
import com.atguigu.java.ai.langchain4j.dto.ChatMessageDTO;
import com.atguigu.java.ai.langchain4j.service.ChatRedisService;
import com.atguigu.java.ai.langchain4j.service.IUserService;
import com.atguigu.java.ai.langchain4j.utils.UserHolder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;

@Tag(name = "硅谷小智")
@RestController
@RequestMapping("/xiaozhi")
public class XiaozhiController {

    @Autowired
    private XiaozhiAgent xiaozhiAgent;

    @Resource
    private ChatRedisService chatRedisService;

    @Operation(summary = "个人诊疗助手")
    @PostMapping(value = "/userchat", produces = "text/stream;charset=utf-8")
    public Flux<String> userchat(@RequestBody ChatForm chatForm) {
        String sessionUuid = String.valueOf(chatForm.getMemoryId());
        Long userId = UserHolder.getUser().getId();

        // 1. 保存用户消息到 Redis
        ChatMessageDTO userMsg = new ChatMessageDTO(
            true,
            chatForm.getMessage(),
            "user",
            LocalDateTime.now().toString()
        );
        chatRedisService.saveMessageToRedis(userId, sessionUuid, userMsg);

        // 2. 创建 StringBuilder 用来拼接完整回复
        StringBuilder aiReplyBuffer = new StringBuilder();

        // 3. 流式响应
        return xiaozhiAgent.chat(chatForm.getMemoryId(), chatForm.getMessage())
            .doOnNext(chunk -> {
                // 确保 chunk 是 UTF-8 的纯文本
                aiReplyBuffer.append(chunk);
            })
            .doOnComplete(() -> {
                // 完整 AI 回复
                String fullReply = aiReplyBuffer.toString();

                ChatMessageDTO aiMsg = new ChatMessageDTO(
                    false,
                    fullReply, // 直接是中文
                    "user",
                    LocalDateTime.now().toString()
                );
                chatRedisService.saveMessageToRedis(userId, sessionUuid, aiMsg);
            });
    }

    @Autowired
    private YibaoGovAgent yibaoGovAgent;

    @Operation(summary = "医保监管助手")
    @PostMapping(value = "/govchat", produces = "text/stream;charset=utf-8")
    public Flux<String> govchat(@RequestBody ChatForm chatForm) {
            String sessionUuid = String.valueOf(chatForm.getMemoryId());
    Long userId = UserHolder.getUser().getId();

    // 1. 保存用户消息到 Redis
    ChatMessageDTO userMsg = new ChatMessageDTO(
        true,
        chatForm.getMessage(),
        "gov",
        LocalDateTime.now().toString()
    );
    chatRedisService.saveMessageToRedis(userId, sessionUuid, userMsg);

     StringBuilder aiReplyBuffer = new StringBuilder();

    return yibaoGovAgent.chat(chatForm.getMemoryId(), chatForm.getMessage())
        .doOnNext(chunk -> {
            // 确保 chunk 是 UTF-8 的纯文本
            aiReplyBuffer.append(chunk);
        })
        .doOnComplete(() -> {
            // 完整 AI 回复
            String fullReply = aiReplyBuffer.toString();

            ChatMessageDTO aiMsg = new ChatMessageDTO(
                false,
                fullReply, // 直接是中文
                "user",
                LocalDateTime.now().toString()
            );
            chatRedisService.saveMessageToRedis(userId, sessionUuid, aiMsg);
        });
    }
}
