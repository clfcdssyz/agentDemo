package com.example.spring.ai.demo.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 微信公众号配置属性，对应 yaml 中的 wx.mp 配置。
 */
@Data
@Component
@ConfigurationProperties(prefix = "wx.mp")
public class WxMpProperties {

    /**
     * 公众号配置列表，当前只使用第一个配置。
     */
    private List<MpConfig> configs;

    /**
     * 单个公众号配置。
     */
    @Data
    public static class MpConfig {

        /**
         * 公众号 AppID。
         */
        private String appId;

        /**
         * 公众号 AppSecret。
         */
        private String secret;

        /**
         * 服务器配置 Token。
         */
        private String token;

        /**
         * 消息加解密密钥 EncodingAESKey。
         */
        private String aesKey;
    }
}
