package com.example.spring.ai.demo.config;

import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.impl.WxMpServiceImpl;
import me.chanjar.weixin.mp.config.impl.WxMpDefaultConfigImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

@Configuration
public class WechatConfig {

    @Bean
    public WxMpService wxMpService(WxMpProperties wxMpProperties) {
        if (CollectionUtils.isEmpty(wxMpProperties.getConfigs())) {
            throw new IllegalStateException("wx.mp.configs must contain at least one WeChat MP config.");
        }

        WxMpProperties.MpConfig mpConfig = wxMpProperties.getConfigs().getFirst();

        WxMpDefaultConfigImpl config = new WxMpDefaultConfigImpl();
        config.setAppId(mpConfig.getAppId());
        config.setSecret(mpConfig.getSecret());
        config.setToken(mpConfig.getToken());
        if (StringUtils.hasText(mpConfig.getAesKey())) {
            config.setAesKey(mpConfig.getAesKey());
        }

        WxMpService service = new WxMpServiceImpl();
        service.setWxMpConfigStorage(config);
        return service;
    }
}
