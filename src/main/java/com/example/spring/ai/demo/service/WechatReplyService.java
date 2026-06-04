package com.example.spring.ai.demo.service;

import com.example.spring.ai.demo.logging.AgentExecutionTraceLogger;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpKefuService;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.kefu.WxMpKefuMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class WechatReplyService {

    private static final Logger logger = LoggerFactory.getLogger(WechatReplyService.class);
    private static final int MAX_CONTENT_LENGTH = 1800;

    private final WxMpService wxMpService;
    private final RagChatService ragChatService;
    private final AgentExecutionTraceLogger traceLogger;

    public WechatReplyService(WxMpService wxMpService,
                              RagChatService ragChatService,
                              AgentExecutionTraceLogger traceLogger) {
        this.wxMpService = wxMpService;
        this.ragChatService = ragChatService;
        this.traceLogger = traceLogger;
    }

    @Async("wechatReplyExecutor")
    public void replyAsync(String openId, String userMessage, String threadId) {
        logger.info("WeChat async reply started. openId={}, message={}", openId, userMessage);
        try {
            RagChatService.ChatResult result = ragChatService.chat(userMessage, threadId);
            String replyContent = buildReplyContent(result);
            sendKefuMessage(openId, replyContent);
            logger.info("WeChat async reply sent. openId={}", openId);
        } catch (Exception e) {
            logger.error("WeChat async reply failed. openId={}", openId, e);
            sendKefuMessage(openId, "抱歉，处理你的消息时出现异常，请稍后再试。");
        }
    }

    private String buildReplyContent(RagChatService.ChatResult result) {
        if (!result.success()) {
            return "抱歉，暂时无法处理你的消息，请稍后再试。";
        }
        String response = result.response();
        if (!StringUtils.hasText(response)) {
            return "我暂时没有生成回复。";
        }
        return limitLength(response);
    }

    private String limitLength(String content) {
        if (content.length() <= MAX_CONTENT_LENGTH) {
            return content;
        }
        return content.substring(0, MAX_CONTENT_LENGTH) + "\n\n回复较长，已截断。";
    }

    private void sendKefuMessage(String openId, String content) {
        try {
            WxMpKefuMessage message = WxMpKefuMessage.TEXT()
                    .toUser(openId)
                    .content(content)
                    .build();
            wxMpService.getKefuService().sendKefuMessage(message);
        } catch (WxErrorException e) {
            logger.error("Failed to send kefu message to {}. errorCode={}, errorMsg={}",
                    openId, e.getError().getErrorCode(), e.getError().getErrorMsg(), e);
        }
    }
}
