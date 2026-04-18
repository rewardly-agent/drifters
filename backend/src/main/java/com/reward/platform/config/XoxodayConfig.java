package com.reward.platform.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "xoxoday.api")
@Data
public class XoxodayConfig {
    private String baseUrl;
    private String oauthUrl;
    private String clientId;
    private String secret;
    private String accessToken;
}
