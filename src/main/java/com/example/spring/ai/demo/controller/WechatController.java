package com.example.spring.ai.demo.controller;

import com.example.spring.ai.demo.service.RagChatService;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import me.chanjar.weixin.mp.bean.message.WxMpXmlOutMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/wechat")
public class WechatController {

    private static final Logger logger = LoggerFactory.getLogger(WechatController.class);
    private static final int MAX_REPLY_LENGTH = 1800;

    private final WxMpService wxMpService;
    private final RagChatService ragChatService;

    @GetMapping(produces = "text/plain;charset=utf-8")
    public String authGet(@RequestParam(name = "signature", required = false) String signature,
                          @RequestParam(name = "timestamp", required = false) String timestamp,
                          @RequestParam(name = "nonce", required = false) String nonce,
                          @RequestParam(name = "echostr", required = false) String echostr) {
        if (hasBlank(signature, timestamp, nonce, echostr)) {
            return "请求参数缺失";
        }

        if (wxMpService.checkSignature(timestamp, nonce, signature)) {
            return echostr;
        }

        return "非法请求";
    }

    @PostMapping(produces = MediaType.APPLICATION_XML_VALUE + ";charset=UTF-8")
    public String post(@RequestBody String requestBody,
                       @RequestParam(name = "signature", required = false) String signature,
                       @RequestParam(name = "timestamp", required = false) String timestamp,
                       @RequestParam(name = "nonce", required = false) String nonce,
                       @RequestParam(name = "encrypt_type", required = false) String encType,
                       @RequestParam(name = "msg_signature", required = false) String msgSignature) {
        if (hasBlank(signature, timestamp, nonce)) {
            return "请求参数缺失";
        }

        if (!wxMpService.checkSignature(timestamp, nonce, signature)) {
            logger.warn("Illegal WeChat request signature. timestamp={}, nonce={}", timestamp, nonce);
            return "非法请求";
        }

        boolean encrypted = "aes".equalsIgnoreCase(encType);

        try {
            WxMpXmlMessage inMessage = parseMessage(requestBody, timestamp, nonce, msgSignature, encrypted);
            String replyContent = buildReplyContent(inMessage);

            if (!StringUtils.hasText(replyContent)) {
                return "success";
            }

            WxMpXmlOutMessage outMessage = WxMpXmlOutMessage.TEXT()
                    .content(limitReplyLength(replyContent))
                    .fromUser(inMessage.getToUser())
                    .toUser(inMessage.getFromUser())
                    .build();

            return encrypted ? outMessage.toEncryptedXml(wxMpService.getWxMpConfigStorage()) : outMessage.toXml();
        }
        catch (Exception e) {
            logger.error("Failed to handle WeChat callback.", e);
            return "success";
        }
    }

    private WxMpXmlMessage parseMessage(String requestBody, String timestamp, String nonce,
                                        String msgSignature, boolean encrypted) {
        if (encrypted) {
            if (!StringUtils.hasText(msgSignature)) {
                throw new IllegalArgumentException("Missing msg_signature for encrypted message.");
            }
            return WxMpXmlMessage.fromEncryptedXml(
                    requestBody, wxMpService.getWxMpConfigStorage(), timestamp, nonce, msgSignature);
        }

        return WxMpXmlMessage.fromXml(requestBody);
    }

    private String buildReplyContent(WxMpXmlMessage inMessage) {
        if (inMessage == null) {
            return null;
        }

        if (WxConsts.XmlMsgType.TEXT.equals(inMessage.getMsgType())) {
            return chatWithRag(inMessage);
        }

        if (WxConsts.XmlMsgType.EVENT.equals(inMessage.getMsgType())) {
            return buildEventReply(inMessage);
        }

        return "目前仅支持文本消息，请直接发送文字内容。";
    }

    private String chatWithRag(WxMpXmlMessage inMessage) {
        String userMessage = inMessage.getContent();
        if (!StringUtils.hasText(userMessage)) {
            return "请发送文本内容。";
        }

        String threadId = StringUtils.hasText(inMessage.getFromUser()) ? inMessage.getFromUser() : null;
        RagChatService.ChatResult result = ragChatService.chat(userMessage.trim(), threadId);
        if (!result.success()) {
            logger.warn("RAG chat failed for WeChat user. openId={}, threadId={}",
                    inMessage.getFromUser(), result.threadId());
            return "抱歉，暂时无法处理你的消息，请稍后再试。";
        }

        return StringUtils.hasText(result.response()) ? result.response() : "我暂时没有生成回复。";
    }

    private String buildEventReply(WxMpXmlMessage inMessage) {
        if (WxConsts.EventType.SUBSCRIBE.equals(inMessage.getEvent())) {
            return "感谢关注，直接发送文字就可以开始对话。";
        }

        return null;
    }

    private String limitReplyLength(String replyContent) {
        if (replyContent.length() <= MAX_REPLY_LENGTH) {
            return replyContent;
        }

        return replyContent.substring(0, MAX_REPLY_LENGTH) + "\n\n回复较长，已截断。";
    }

    private boolean hasBlank(String... values) {
        for (String value : values) {
            if (!StringUtils.hasText(value)) {
                return true;
            }
        }

        return false;
    }
}
